import { createClient } from "@supabase/supabase-js";
import { refreshFeed } from "./refresh.ts";

function assert(value: unknown, message = "Assertion failed"): asserts value {
  if (!value) throw new Error(message);
}

const subscription = {
  id: "feed",
  household_id: "home",
  url: "https://example.org/rss",
};
const daysAgo = (days: number) =>
  new Date(Date.now() - days * 24 * 60 * 60_000).toUTCString();
const item = (guid: string, date: string) =>
  `<item><guid>${guid}</guid><title>${guid}</title><link>https://example.org/${guid}</link><pubDate>${date}</pubDate></item>`;

/** Refreshes one feed that answers with [feed], and returns what was asked of the database. */
async function requestsFor(
  feed: Response,
  refused = "",
): Promise<{ requests: { path: string; body: unknown }[]; error?: unknown }> {
  const requests: { path: string; body: unknown }[] = [];
  const database = createClient("https://example.test", "test", {
    auth: { persistSession: false, autoRefreshToken: false },
    global: {
      fetch: (input, init) => {
        const path = new URL(String(input)).pathname.replace("/rest/v1/", "");
        requests.push({ path, body: JSON.parse(String(init?.body)) });
        return Promise.resolve(
          path === refused
            ? Response.json({ message: "Refused" }, { status: 400 })
            : new Response(null, { status: 204 }),
        );
      },
    },
  });
  const realFetch = globalThis.fetch;
  globalThis.fetch = () => Promise.resolve(feed);
  try {
    await refreshFeed(database, subscription, ["example.org"]);
    return { requests };
  } catch (error) {
    return { requests, error };
  } finally {
    globalThis.fetch = realFetch;
  }
}

const feed = () =>
  new Response(
    `<rss><channel><title>Feed</title>${item("new", daysAgo(1))}${item("undated", "")}${
      item("old", daysAgo(100))
    }</channel></rss>`,
  );

Deno.test("A refresh saves recent stories and spares every listed one from the clearing", async () => {
  const { requests, error } = await requestsFor(feed());
  assert(!error, String(error));
  assert(
    requests.map((request) => request.path).join() ===
      "feed_articles,feed_subscriptions,rpc/delete_old_articles",
    JSON.stringify(requests),
  );
  const saved = requests[0].body as { guid: string }[];
  assert(saved.map((story) => story.guid).join() === "new,undated");
  const clearing = requests[2].body as Record<string, unknown>;
  assert(clearing.p_subscription_id === "feed");
  assert(String(clearing.p_listed_guids) === "new,undated,old");
  const age = Date.now() - Date.parse(String(clearing.p_before));
  assert(Math.abs(age / (24 * 60 * 60_000) - 90) < 0.01, String(age));
});

Deno.test("A feed that fails keeps its old stories", async () => {
  for (
    const { requests, error } of [
      await requestsFor(new Response("", { status: 500 })),
      await requestsFor(new Response("<rss><channel><item>")),
      await requestsFor(feed(), "feed_articles"),
    ]
  ) {
    assert(error);
    assert(!requests.some((request) => request.path === "rpc/delete_old_articles"));
  }
});

Deno.test("A clearing that fails does not fail the refresh", async () => {
  const { error } = await requestsFor(feed(), "rpc/delete_old_articles");
  assert(!error, String(error));
});
