import { XMLParser } from "fast-xml-parser";

const requiredHosts = ["rss.impresa.pt"];
export const defaultHosts = [
  "feeds.bbci.co.uk",
  "www.theguardian.com",
  "hnrss.org",
  "feeds.arstechnica.com",
  "feeds.feedburner.com",
  "www.nasa.gov",
  ...requiredHosts,
];
export const maxFeedBytes = 1_048_576;

/** Preserve configured restrictions while adding the publisher explicitly supported by this release. */
export function allowedFeedHosts(configured?: string): string[] {
  const hosts = (configured ?? defaultHosts.join(",")).split(",")
    .map((host) => host.trim().toLowerCase()).filter(Boolean);
  return [...new Set([...hosts, ...requiredHosts])];
}

/** Fetches are restricted to explicitly trusted publishers, including every redirect hop. */
export function trustedFeedUrl(value: string, hosts: string[]): URL {
  const url = new URL(value);
  if (
    url.protocol !== "https:" || url.username || url.password ||
    (url.port && url.port !== "443") ||
    !hosts.includes(url.hostname.toLowerCase())
  ) {
    throw new Error("This publisher is not supported yet");
  }
  return url;
}

export async function fetchFeed(
  value: string,
  hosts: string[],
): Promise<string> {
  let url = trustedFeedUrl(value, hosts);
  for (let hop = 0; hop < 4; hop++) {
    const result = await fetch(url, {
      redirect: "manual",
      signal: AbortSignal.timeout(10_000),
      headers: {
        "Accept":
          "application/rss+xml, application/atom+xml, text/xml, application/xml",
        "User-Agent": "Loom/0.1",
      },
    });
    if ([301, 302, 303, 307, 308].includes(result.status)) {
      const location = result.headers.get("location");
      await result.body?.cancel();
      if (!location) throw new Error("The feed redirected without a location");
      url = trustedFeedUrl(new URL(location, url).href, hosts);
      continue;
    }
    if (!result.ok || !result.body) {
      await result.body?.cancel();
      throw new Error("The publisher could not be reached");
    }
    if (Number(result.headers.get("content-length")) > maxFeedBytes) {
      await result.body.cancel();
      throw new Error("The feed is too large");
    }
    const reader = result.body.getReader();
    const chunks: Uint8Array[] = [];
    let length = 0;
    try {
      while (true) {
        const part = await reader.read();
        if (part.done) break;
        length += part.value.byteLength;
        if (length > maxFeedBytes) {
          await reader.cancel();
          throw new Error("The feed is too large");
        }
        chunks.push(part.value);
      }
    } finally {
      reader.releaseLock();
    }
    const bytes = new Uint8Array(length);
    let offset = 0;
    for (const chunk of chunks) {
      bytes.set(chunk, offset);
      offset += chunk.length;
    }
    return new TextDecoder().decode(bytes);
  }
  throw new Error("Too many feed redirects");
}

type XmlRecord = Record<string, unknown>;
function record(value: unknown): XmlRecord {
  return value && typeof value === "object" ? value as XmlRecord : {};
}
function list(value: unknown): unknown[] {
  return value === undefined ? [] : Array.isArray(value) ? value : [value];
}
function text(value: unknown): string {
  if (typeof value === "string" || typeof value === "number") {
    return String(value);
  }
  return String(record(value)["#text"] ?? "");
}

/** The named characters of ISO 8859-1, in the order of their codes from 160 on. */
const latinNames =
  ("nbsp iexcl cent pound curren yen brvbar sect uml copy ordf laquo not shy reg macr deg plusmn sup2 sup3 acute " +
    "micro para middot cedil sup1 ordm raquo frac14 frac12 frac34 iquest Agrave Aacute Acirc Atilde Auml Aring " +
    "AElig Ccedil Egrave Eacute Ecirc Euml Igrave Iacute Icirc Iuml ETH Ntilde Ograve Oacute Ocirc Otilde Ouml " +
    "times Oslash Ugrave Uacute Ucirc Uuml Yacute THORN szlig agrave aacute acirc atilde auml aring aelig ccedil " +
    "egrave eacute ecirc euml igrave iacute icirc iuml eth ntilde ograve oacute ocirc otilde ouml divide oslash " +
    "ugrave uacute ucirc uuml yacute thorn yuml").split(" ");
const namedCharacters = new Map<string, string>([
  ...latinNames.map((name, index): [string, string] => [name, String.fromCharCode(160 + index)]),
  ...Object.entries({
    amp: "&", lt: "<", gt: ">", quot: '"', apos: "'", ndash: "–", mdash: "—", lsquo: "‘", rsquo: "’", sbquo: "‚",
    ldquo: "“", rdquo: "”", bdquo: "„", hellip: "…", bull: "•", euro: "€", trade: "™",
  }),
]);

/**
 * The character for a code. Browsers read 128 to 159 as Windows-1252, so this does too. Control codes
 * below 32 become a space, and codes that are no character, such as half of an emoji, are dropped.
 */
function numberedCharacter(code: number): string {
  if (code >= 128 && code < 160) return new TextDecoder("windows-1252").decode(Uint8Array.of(code));
  if (code < 32) return " ";
  if (code > 0x10ffff || (code >= 0xd800 && code <= 0xdfff)) return "";
  return String.fromCodePoint(code);
}

/** Decodes HTML codes once, so `&amp;lt;` becomes `&lt;`. An unknown name stays as written. */
function decodeCodes(value: string): string {
  return value.replace(
    /&(?:#x([0-9a-f]{1,6})|#(\d{1,7})|([a-z][a-z0-9]{1,7}));/gi,
    (code, hex, decimal, name) => {
      if (name) return namedCharacters.get(name) ?? code;
      return numberedCharacter(hex ? parseInt(hex, 16) : Number(decimal));
    },
  );
}

/** A tag starts with a letter, so "3 < 5" is kept. */
function withoutTags(value: string): string {
  return value.replace(/<(?:\/?[a-z]|!)[^<>]*>/gi, " ");
}

/**
 * Publishers send HTML either as it is or escaped, so the tags and codes are taken out of both:
 * first what is there, then what the codes were hiding.
 */
export function plainText(value: unknown): string {
  const unescaped = decodeCodes(withoutTags(text(value)));
  return decodeCodes(withoutTags(unescaped)).replace(/\s+/g, " ").trim();
}

/** Cut without leaving half of an emoji, which the database refuses. */
function shorten(value: string, length: number): string {
  return value.slice(0, length).replace(/[\ud800-\udbff]$/, "");
}

export interface FeedArticle {
  guid: string;
  title: string;
  summary: string;
  url: string;
  source: string;
  published_at: string;
  image_url: string | null;
}

const maxImageUrlLength = 2048;

/** An absolute https picture address, or null; the parser leaves its codes for us to decode. */
function imageAddress(value: unknown, base: string): string | null {
  const raw = decodeCodes(text(value).trim());
  if (!raw) return null;
  try {
    const url = new URL(raw, base);
    if (url.protocol !== "https:" || url.username || url.password) return null;
    // BBC only lists 240px thumbnails; the same picture is served wider by changing the size.
    if (url.hostname === "ichef.bbci.co.uk") {
      url.pathname = url.pathname.replace(/\/(standard|branded_news)\/240\//, "/$1/800/");
    }
    return url.href.length <= maxImageUrlLength ? url.href : null;
  } catch {
    return null;
  }
}

function isImage(media: XmlRecord): boolean {
  const type = text(media["@_type"]).toLowerCase();
  const medium = text(media["@_medium"]).toLowerCase();
  return medium === "image" || type.startsWith("image/") || (!type && !medium);
}

/**
 * The story's picture, in the order publishers usually offer it: Media RSS content (the widest
 * one), its thumbnail, an image enclosure, and finally the first picture in the story's HTML.
 */
export function articleImage(entry: XmlRecord, base: string): string | null {
  const groups = [entry, ...list(entry["media:group"]).map(record)];
  const contents = groups.flatMap((group) => list(group["media:content"]).map(record))
    .filter(isImage)
    .sort((a, b) => (Number(b["@_width"]) || 0) - (Number(a["@_width"]) || 0));
  const thumbnails = groups.flatMap((group) => list(group["media:thumbnail"]).map(record))
    .sort((a, b) => (Number(b["@_width"]) || 0) - (Number(a["@_width"]) || 0));
  const enclosures = [
    ...list(entry.enclosure).map(record),
    ...list(entry.link).map(record).filter((link) => link["@_rel"] === "enclosure"),
  ].filter((enclosure) => text(enclosure["@_type"]).toLowerCase().startsWith("image/"));
  for (const media of [...contents, ...thumbnails]) {
    const address = imageAddress(media["@_url"], base);
    if (address) return address;
  }
  for (const enclosure of enclosures) {
    const address = imageAddress(enclosure["@_url"] ?? enclosure["@_href"], base);
    if (address) return address;
  }
  for (const html of [entry["content:encoded"], entry.content, entry.description, entry.summary]) {
    const source = /<img\b[^>]*?\bsrc\s*=\s*["']([^"']+)["']/i.exec(text(html))?.[1];
    const address = imageAddress(source, base);
    if (address) return address;
  }
  return null;
}

const storyDays = 90;

/** Stories from before this are neither saved nor kept. */
export function oldestStory(now = new Date()): Date {
  return new Date(now.getTime() - storyDays * 24 * 60 * 60_000);
}

export function recentStories(
  articles: FeedArticle[],
  oldest: Date,
): FeedArticle[] {
  return articles.filter((article) =>
    Date.parse(article.published_at) >= oldest.getTime()
  );
}

export function parseFeed(
  xml: string,
  feedUrl: string,
  now = new Date(),
): FeedArticle[] {
  if (
    new TextEncoder().encode(xml).length > maxFeedBytes ||
    /<!DOCTYPE|<!ENTITY/i.test(xml)
  ) throw new Error("Unsupported feed document");
  // A story is saved once, so one that was cut off would stay that way.
  if (!/<\/(?:rss|feed)\s*>/i.test(xml)) throw new Error("The feed is incomplete");
  const parsed = new XMLParser({
    ignoreAttributes: false,
    processEntities: false,
    ignoreDeclaration: true,
  }).parse(xml);
  const rss = record(record(parsed).rss);
  const channel = record(rss.channel);
  const atom = record(record(parsed).feed);
  const isAtom = Object.keys(atom).length > 0;
  const root = isAtom ? atom : channel;
  if (!Object.keys(root).length) {
    throw new Error("This URL does not contain an RSS or Atom feed");
  }
  const source = shorten(plainText(root.title), 120) ||
    new URL(feedUrl).hostname;
  const result: FeedArticle[] = [];
  const seen = new Set<string>();
  for (const item of list(isAtom ? root.entry : root.item).slice(0, 100)) {
    const entry = record(item);
    const rawLink = isAtom
      ? text(
        record(
          list(entry.link).find((link) =>
            !record(link)["@_rel"] || record(link)["@_rel"] === "alternate"
          ),
        )["@_href"],
      )
      : text(entry.link);
    let url: URL;
    let publishedAddress: string;
    try {
      url = new URL(decodeCodes(rawLink), feedUrl);
      publishedAddress = new URL(rawLink, feedUrl).href;
    } catch {
      continue;
    }
    if (!rawLink || url.protocol !== "https:" || url.username || url.password) {
      continue;
    }
    const title = shorten(plainText(entry.title), 500);
    if (!title) continue;
    // The address as published, so stories saved before its codes were decoded are not added twice.
    const guid = (text(isAtom ? entry.id : entry.guid) || publishedAddress).slice(
      0,
      4096,
    );
    if (seen.has(guid)) continue;
    seen.add(guid);
    const date = new Date(
      text(isAtom ? entry.published ?? entry.updated : entry.pubDate),
    );
    result.push({
      guid,
      title,
      url: url.href,
      source,
      summary: shorten(
        plainText(
          entry.description ?? entry.summary ?? entry.content ??
            entry["content:encoded"],
        ),
        1000,
      ),
      published_at: Number.isFinite(date.getTime())
        ? date.toISOString()
        : now.toISOString(),
      image_url: articleImage(entry, url.href),
    });
  }
  return result;
}
