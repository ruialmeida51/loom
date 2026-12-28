# Account-deletion requests

The public deletion page and in-app link direct users to `eytherdeveloper@gmail.com`. This is a **manual, verified support process**, not an automatic deletion API. Monitor the mailbox and normally complete verified requests within 30 days, or explain a lawful extension. Google's requirements allow a customer-service email resource, but the developer must perform the deletion.

## Verify and scope the request

1. Verify control of the account email without requesting passwords or tokens. Do not delete an account solely because a stranger knows its email. Record the request and the minimum evidence needed for fulfilment.
2. Identify the account UUID and all memberships using privileged operator access. Identify owned/shared households, recurring schedules, personal push registrations/preferences, read states and references in stored statements. Discuss ownership transfer for households with remaining members.
3. Explain any specific lawful retention exception before retaining identifiable records. Other members' convenience alone does not establish an exception. Pseudonymization still requires a lawful reason for retention. Discuss redaction/removal where the requester supplied personal information inside shared descriptions.

## Fulfil with privileged operator tools

The schema deliberately preserves financial integrity: `profiles.id` references `auth.users.id` with `ON DELETE RESTRICT`, and historical financial rows reference household members. A blind hard delete of the Auth user will fail or break the intended retention process. Never bypass foreign keys, disable integrity triggers globally, or place a service-role key in the mobile app.

Perform the following through a reviewed server-side operation or the Supabase administrative tools. Prepare a transaction for database changes, verify row counts, and avoid printing personal records into CI logs:

1. Transfer ownership where agreed, or delete a sole-member household and its dependent records in foreign-key order. Pause/cancel schedules that should no longer generate records. Do not delete another household member's data without a lawful basis.
2. Revoke sessions/block new sign-ins and deactivate the departing user's memberships. Existing access JWTs can remain valid until expiry; membership checks must deny household access immediately, and any remaining personal endpoints must be considered before confirming deletion.
3. Remove what belongs to the person alone, in every household they were ever in. See [Where a person's data is](#where-a-persons-data-is) for the tables and files, and search for the account UUID afterwards to confirm nothing was missed.
4. Remove identifying profile information, including the profile picture and its stored file. Where historical records must lawfully remain, use a generic deleted-member label and inactive membership, with no original display name or email. Review user-authored text and notification payloads separately; changing the profile alone does not redact copies.
5. Review receipt photos supplied by the requester. Clear appropriate `expense_receipts.object_path` links while incrementing their version tokens, then verify the Storage cleanup queue is drained. Use the Storage API to remove files; deleting `storage.objects` rows alone does not delete physical blobs. Explain any lawful retention of shared receipt content.
6. Inspect `monthly_statements.payload`: stored member names are snapshots and do not update when a profile changes. Redact identifying copies through a narrowly scoped, reviewed administrative migration/process that preserves the statement integrity contract and recomputes the content hash. Existing exports held by other users cannot be recalled.
7. For retained foreign-key references, use Supabase Auth's supported **soft-delete** administrative option after checking the current API behavior. It removes access/identifying Auth fields while preserving the referenced row identifier. Do not substitute the ordinary hard-delete button for this step. If all references are lawfully removed, a hard delete can be appropriate instead. Verify the result, including linked identities, sessions, email metadata and recovery paths.
8. Confirm that the account cannot authenticate or read its former households, private data is gone, and only documented lawful retained records remain. Track provider backup/security-log expiry without restoring deleted identities to active use after a backup restore.

Use the current [Supabase Auth administration documentation](https://supabase.com/docs/reference/javascript/auth-admin-deleteuser) for exact API arguments. The app does not currently automate these operations; implement and test a dedicated privileged workflow before advertising instant deletion.

## Where a person's data is

Tables are in `public` unless a schema is named. Several have no foreign key to the account, so deleting the profile neither removes nor reveals them.

**Delete the person's rows**

| Where | What |
| --- | --- |
| `push_devices` (`loom_private.notification_deliveries` follow), `notification_preferences`, `notifications` | Phones, choices and messages sent to them. Also delete the birthday reminders others received about them: their `event_key` is `birthday:<the person's UUID>:…`. The worker removes those after 30 days |
| `payment_handles` | MB Way phone numbers, IBANs, Revolut and PayPal usernames, free text, and the names given to them |
| `wishlist_profiles` | Birthday, reminder choice and who may not see their list. Also take their UUID out of `hidden_from` on other people's rows |
| `wishes` by them (`wish_claims` on those follow), `wish_claims` by them on other people's wishes | Their wishes, and what they took |
| `gift_ideas` where they are `author_id` or `for_user_id` | Ideas they wrote, and ideas about them |
| `game_scores`, `article_reads`, `savings_schedules` | Best scores, read marks and monthly saving |
| `loom_private.invitation_attempts`, `loom_private.app_admins` | Invitation tries and admin access |
| `loom_private.household_invites` they created or used | Outstanding ones are revoked first, which also releases the code kept in Vault |

**Delete the files**

- `profiles.avatar_path`: note the path, clear it and delete the object from the `pictures` bucket through the Storage API. The column only changes through `set_profile_picture` or with `loom.picture_write` set to `on` in the transaction. If the path is only queued in `loom_private.picture_deletions`, confirm the worker emptied the queue.
- `households.image_path`, when the household is deleted, in the same bucket. If the household stays and the person asks for a picture they added, clear it the same way.
- Receipts are step 5.
- Every file that stays, such as a shared receipt or a household picture, still names who uploaded it: `storage.objects.owner_id` (and the older `owner`) holds their UUID. Clear it on the files that are kept.

**Shared records that name the person**

Decide with step 4 whether each is deleted or kept under the deleted-member label:

- Money: `expenses`, `expense_shares`, `split_values`, `settlements`, `recurring_expenses` (also the UUIDs in `shares`), `expense_accounts`, `expense_account_members`, `expense_account_guests` (names of people without an account), and the snapshots of step 6.
- Savings: `savings_goals` and `savings_entries`, whose `note` is free text.
- Home: `house_notes` (contacts, Wi-Fi passwords and other free text), `tasks` (`created_by`, `assignee_id`, and the UUIDs in `rotation`), `task_completions`, `dinner_days.cook_id`, `dinner_meals` (`created_by`, and the UUIDs in `loved_by`), `shopping_items.created_by` and `feed_subscriptions.created_by`.
- Membership: `households.created_by` and `household_members`.

**Records of the service**

- `loom_private.management_operations` keeps who left, was removed, was made an owner or a member again, replaced or revoked an invitation, or deleted a household. The person's UUID is in `actor_id` or in `payload` as `member_id`; `payload` and `result` can also hold an invitation's UUID. The rows stay after the household is deleted. It no longer holds household names. Delete the person's rows; they only answer a repeated request.
- `loom_legacy` holds the tables of the first prototype, archived and unreachable from the app. Search every table there for the person's UUID and email and delete what is found.

## Respond and retain minimally

Confirm completion, explain the categories/reason/duration of any retained data, and provide a contact for follow-up. Keep only the minimum support record needed to show fulfilment or meet a lawful obligation. Do not retain an unnecessary full export of the deleted account.

Analytics is deliberately not linked to an account UUID. Tell the requester how to withdraw consent on each installation, and use the provider's supported rights-request tools where historical analytics can be identified. Do not promise that deleting a Supabase account automatically erases Firebase history.
