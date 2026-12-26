import type { SupabaseClient } from "@supabase/supabase-js";
import {
  fetchFeed,
  oldestStory,
  parseFeed,
  recentStories,
} from "../_shared/rss.ts";

export interface FeedSubscription {
  id: string;
  household_id: string;
  url: string;
}

/** Saves the feed's new stories and clears its old ones. Throws when the feed or its stories fail. */
export async function refreshFeed(
  database: SupabaseClient,
  subscription: FeedSubscription,
  hosts: string[],
): Promise<void> {
  const oldest = oldestStory();
  const listed = parseFeed(
    await fetchFeed(subscription.url, hosts),
    subscription.url,
  );
  const articles = recentStories(listed, oldest).map((article) => ({
    ...article,
    household_id: subscription.household_id,
    subscription_id: subscription.id,
  }));
  if (articles.length) {
    const { error } = await database.from("feed_articles").upsert(
      articles,
      { onConflict: "subscription_id,guid", ignoreDuplicates: true },
    );
    if (error) throw new Error("Could not save feed articles");
    // New stories arrive with their picture; this backfills ones saved before pictures were kept.
    const images = articles.filter((article) => article.image_url).map((
      article,
    ) => ({ guid: article.guid, image_url: article.image_url }));
    if (images.length) {
      await database.rpc("fill_article_images", {
        p_subscription_id: subscription.id,
        p_images: images,
      });
    }
  }
  const loadedAt = new Date().toISOString();
  const { error } = await database.from("feed_subscriptions").update({
    last_fetched_at: loadedAt,
    last_loaded_at: loadedAt,
    last_error: null,
  }).eq("id", subscription.id);
  if (error) throw new Error("Could not save feed status");
  // Only a feed that still works loses its old stories, and a failure here is tried again next time.
  // Everything the document lists counts as listed, not only what is recent: a story whose date is
  // missing or changed would otherwise be deleted and come back as unread.
  const { error: cleanupError } = await database.rpc("delete_old_articles", {
    p_subscription_id: subscription.id,
    p_before: oldest.toISOString(),
    p_listed_guids: listed.map((story) => story.guid),
  });
  if (cleanupError) console.error("Could not delete old stories");
}
