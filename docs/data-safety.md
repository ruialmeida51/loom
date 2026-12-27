# Play data-safety worksheet

This describes the current Android implementation. Reconcile it with the current Play Console questions and provider settings before public distribution. Data supplied to Supabase is collected off-device even when other household members cannot see it. Household sharing chosen by a user and processing by service providers have specific exceptions in Google's definition of sharing; read the form's current guidance rather than marking every provider as a sale or advertising recipient.

| Data | Use | Collection choice |
| --- | --- | --- |
| Email address, account ID, display name and Google-provided profile information when using Google sign-in | Authentication, account management, household membership and member identification. | Required for the signed-in service. |
| Shopping lists, reminders, household names, invitations, RSS URLs and read state | Shared household features, feed delivery and personalization within the app. These are user content/other app data; text may include personal information. | Feature-dependent; users choose which content to add. |
| Who finished which chore, and when | Whose turn is next, and What's new for the household. | Saved when a chore is ticked; reopening it removes its latest record. |
| Names of guests in a trip or event account: people without a Loom account, typed by a member | Splitting what they paid or owe, shown to the people in the household. | Optional; removing a guest keeps the name with the expenses they were part of. |
| Expense descriptions, amounts, participants, balances, repayments and statement snapshots | Financial recordkeeping and household splitting. No bank connection, card number, payment execution or credit assessment is implemented. | Optional financial features. |
| How someone likes to be paid back: an MB Way phone number, Revolut and PayPal usernames and an IBAN | Shown to people who currently share a household with them, to copy or open when paying them back. The app adds them to a reminder or balances text only when their owner shares one. Never sent to analytics or written to logs. Declare Phone number under Personal info, and User payment info under Financial info for the IBAN if Play's current definition includes an account number used to receive money. | Optional: each one is typed in by its owner, who can remove it. |
| Birthdays (day and month only), wishes, private gift ideas, dinner plans, savings goals and house notes, which may hold contacts, a Wi-Fi password or where a key is | Shared household features. Wishes hide who took them from their owner; gift ideas are private until shared. Declare Date of birth handling under Other info if Play's current definition includes a day and month without a year. | Optional features; users choose what to add. |
| Game scores: one number for each person, household and game, their best | Shown to the household beside each other's. Nothing else about playing is sent. | Saved when a signed-in person sets a best score. Declare as App activity (other actions) if Play's current definition includes it. |
| Profile and household pictures | Shown to the household instead of initials; kept in private Supabase Storage. A household the person has left keeps their name but no longer sees their profile picture. | Optional: chosen from the picker or camera, resized and re-encoded before upload. Replacing or removing one queues the previous file for deletion. Declare the Photos category. |
| Receipt photos | Optional expense attachments in private Supabase Storage, readable only with the expense’s household access. Photos may themselves contain personal/payment details. They are resized and re-encoded before upload; they are never sent to analytics. | Optional: one photo explicitly selected from the picker or camera. Declare the Photos category. |
| Firebase Messaging installation/registration identifiers, platform and notification preferences | Messaging infrastructure and delivery of requested reminders and household updates. | The SDK initializes with the app and can create identifiers before notification opt-in. Household token registration and notifications are optional; notification permission does not opt into analytics. |
| Firebase app-instance/device identifiers, screen visits, feature-use events and app/device/session information | Product analytics through Firebase, only after explicit consent at startup or in You → What you share. Google can derive approximate location from network information; account/household data and financial amounts are excluded from our event schema. | Optional; collection starts off and can be withdrawn. |
| Firebase Crashlytics crash logs, exception information, diagnostic/device/app/OS information and pseudonymous installation identifiers | Diagnosing stability failures. Loom sets no Crashlytics user ID and attaches no household content as custom report data. Library exception information may include failure context. | Optional, independent of analytics; disabled until consent. Declare Crash logs, Diagnostics and applicable Device or other IDs. |
| The two currencies of an expense in another currency, with the phone's IP address | The phone asks `api.frankfurter.dev` for the exchange rate. No amount, expense or account is sent. | Only when someone adds an expense in another currency. |
| The phone's IP address, seen by news publishers | The phone loads each story's picture from the publisher. | Only in households that follow news. |
| Request metadata and infrastructure security logs, including IP information | Operation, abuse prevention and security through hosting providers. | Necessary service operation; verify actual provider retention and logging configuration. |

Declare applicable **Personal info** (including Phone number), **Financial info**, **Photos and videos** (photos only), **App activity**, **App info and performance** (crash logs and diagnostics), **Device or other IDs** and, where Google's SDK guidance requires it, **Approximate location** categories. Do not claim that pseudonymous identifiers or approximate location are anonymous merely because Loom omits account IDs. Use Google's current [Firebase Android data-disclosure guidance](https://firebase.google.com/docs/android/play-data-disclosure) when answering the SDK-specific fields.

The app has no ads. The manifest removes advertising/AdServices permissions and disables advertising-ID, SSAID, automatic screen reporting and ad-personalization collection. Firebase ad-storage, ad-user-data and ad-personalization consent remain denied when usage analytics is enabled. Custom events accept only enums; they cannot carry free text, amounts, URLs or account identifiers.

Account and household data travel over HTTPS to Supabase. Device session credentials use platform-protected storage. Household authorization depends on current membership and server-side policies. Do not describe this as end-to-end encryption.

Provide both the public Privacy Policy and account-deletion URL listed in [release setup](play-store-release.md). The app links to the same support-assisted deletion process from authentication and Settings. Requests must actually be fulfilled; the public page alone does not delete data. See [the runbook](account-deletion.md) for the current operational process and retained shared records.

Opting out stops subsequent Android/iOS analytics collection and resets local Firebase analytics data. It does not retroactively remove aggregate reports or all historical Google data. Confirm the Analytics property's retention settings and handle historical rights requests with Google's supported tools. Both platforms include Firebase Analytics and Crashlytics with independent choices. Crash reporting opt-out disables collection and deletes unsent reports; reports cached during an opted-out period are discarded before a later opt-in. Historical reports follow Firebase retention and rights-request tools.

Review [Play's definitions](https://support.google.com/googleplay/android-developer/answer/10787469) whenever the app's data uses, providers or monetization change.

Receipt, profile and household photo uploads normalize orientation, resize and re-encode to JPEG. Original image metadata is not
forwarded. Android uses the system picker/external camera; iOS declares its camera purpose in the
platform resource. Photos and their paths never enter analytics. Confirm the Photos and videos
category in Play Console before a Play release; Firebase remains the current distribution target.

Receipt permissions use the system image picker and an external camera on Android; the app does not request broad photo-library access. iOS camera access has a purpose string. Removing a receipt or voiding/deleting its expense unlinks it and queues Storage API cleanup. Unattached interrupted uploads are collected after 24 hours, or after one hour for profile and household pictures. Record the optional Photos collection in Play Console before a public Play release.

## How long things are kept

Most household content stays until somebody deletes it, or the household. Expenses, payments, regular bills, wishes, shopping items and trip guests are only marked as deleted: the row stays, hidden by the app, until the household is deleted or an operator erases it. These go by themselves:

- Notifications and their delivery records: 30 days. The worker deletes at most 500 a minute. The ones that say a wish was removed stay, so that the same person is not told twice.
- News stories and their read marks: 90 days after the story was published, the next time its feed refreshes, unless the feed still lists them.
- Replaced or unattached pictures and receipts: as soon as the cleanup queue reaches them.

A deleted household leaves its management records (`loom_private.management_operations`) behind: that it was deleted, and every earlier change of role, member who left or was removed, and invitation that was replaced or revoked. Each holds the identifiers of the household, of who did it and of the member or invitation concerned, and the time. None holds a name or an invitation code.
