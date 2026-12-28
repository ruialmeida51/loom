#!/usr/bin/env python3
"""Build the public, tracker-free policy site from Loom's release configuration."""
import argparse
from html import escape
import json
from pathlib import Path
import shutil

from website_milestones import fetch_milestones

ROOT = Path(__file__).resolve().parents[1]

def configuration(allow_draft=False):
    values = {}
    for line in (ROOT / 'config/loom-legal.properties').read_text().splitlines():
        if line.strip() and not line.startswith('#'):
            key, value = line.split('=', 1)
            values[key] = value.strip()
    required = ('LEGAL_SITE_URL', 'SUPPORT_EMAIL', 'PUBLISHER_NAME', 'POLICY_VERSION')
    missing = [key for key in required if not values.get(key)]
    if missing and not allow_draft:
        raise ValueError('Confirm these publisher details before publication: ' + ', '.join(missing))
    return values


def milestone_cards(milestones):
    if not milestones:
        return ''
    cards = (('households', 'households run on Loom'), ('people', 'people sharing a home'))
    return '<div class="milestones">' + ''.join(
        f'<p><strong>{milestones[key]:,}+</strong><span>{label}</span></p>' for key, label in cards
    ) + '</div>'


def build(output, allow_draft=False, milestones=None):
    config = configuration(allow_draft)
    output.mkdir(parents=True, exist_ok=True)
    publisher = escape(config['PUBLISHER_NAME'] or '[publisher name awaiting confirmation]')
    email = escape(config['SUPPORT_EMAIL'])
    version = escape(config['POLICY_VERSION'])
    site = config['LEGAL_SITE_URL'].rstrip('/')
    prefix = '/' + '/'.join(site.split('/')[3:]).strip('/')
    if prefix == '/': prefix = ''
    contact = f'<a href="mailto:{email}">{email}</a>'
    provider = f'Loom is provided by its independent developer. Contact: {contact}.'
    pages = {
        '': ('Life, woven together.', f'''
            <p class="lead">A little less household admin. A little more life together.</p>
            <p>Loom helps roommates and couples manage shared shopping lists, reminders, expenses, recurring bills, dinners, savings goals, wishlists, house notes and household feeds.</p>
            {milestone_cards(milestones)}
            <div class="cards">
                <a href="{prefix}/privacy/"><strong>Your privacy</strong><span>Understand the data behind your household.</span></a>
                <a href="{prefix}/terms/"><strong>Terms of use</strong><span>The agreement for using Loom together.</span></a>
                <a href="{prefix}/delete-account/"><strong>Delete your account</strong><span>Request deletion without installing the app.</span></a>
            </div><p>Support and privacy contact: {contact}</p>'''),
        'privacy': ('Privacy policy', f'''
            <p class="lead">Your household information belongs in your household.</p>
            <p><strong>Effective date and policy version: {version}.</strong> This policy covers Loom, Android package <code>com.eyther.lumbridge</code>, and its public policy pages.</p>
            <h2>Who is responsible</h2><p>{provider} We act as the controller of the personal data described here.</p>
            <h2>Information Loom processes</h2>
            <ul>
              <li><strong>Account information:</strong> your email address, account identifier, display name and authentication/session information. You can use Google sign-in or an email/password account. When you choose Google, Google supplies account identifiers, email and profile information (such as your name or profile image) to Supabase Auth; we do not receive your Google password. Supabase Auth handles authentication; Loom stores sessions using the operating system's protected storage. Choosing Google sign-in does not enable optional analytics.</li>
              <li><strong>Household information:</strong> household names, membership and roles, invitations, chosen currency and timezone.</li>
              <li><strong>Profile and household pictures:</strong> optional photos you choose from the camera or photo picker. The app resizes and re-encodes them, which leaves out the original photo's location and camera details, and keeps them in private Supabase Storage.</li>
              <li><strong>How you like to be paid back:</strong> optional details you type in: MB Way phone numbers, Revolut and PayPal usernames, IBANs, any other way you write in your own words, and the names you give them, such as "Joint account". Loom shows them so that people you live with can pay you back outside the app. Loom does not make payments, connect to your bank or ask for card numbers.</li>
              <li><strong>Exchange rates:</strong> when you add an expense in another currency, your device asks frankfurter.dev for the rate. That service sees your IP address, the two currencies and ordinary request information, but not the amount or the expense.</li>
              <li><strong>Shared content:</strong> shopping lists and items, chores and reminders with their schedules, whose turn it is and who finished them, expenses, participants and shares, repayment records, recurring bills and monthly statement snapshots. A trip or event account can also hold the names of guests who do not use Loom, typed in by a member. Tell guests before you add them.</li>
              <li><strong>What your home keeps together:</strong> meals and dinner plans, savings goals and the amounts you record towards them, house notes, wishes, gift ideas and birthdays (day and month, never the year). House notes can hold contacts or a Wi-Fi password, so add only what your household should see. Your gift ideas stay private unless you share them. The person who made a wish cannot see who took it. Once their birthday has passed, or they mark the wish as received, someone who took it can choose to show them.</li>
              <li><strong>Optional receipt photos:</strong> one photo you choose to attach to an expense, from the camera or photo picker. The app resizes and re-encodes the selected image before uploading it to private Supabase Storage. Members who can access the expense can view its receipt. Photos may contain personal or payment information visible in the image.</li>
              <li><strong>Reading receipts:</strong> when you add a receipt to a new expense, your phone reads the shop, total, day and items from the photo itself. Neither the photo nor its text is sent anywhere for this, and with Keep the photo off, the photo is not uploaded. On Android the reader is Google's ML Kit, which sends Google technical information such as your phone model, the app version, an installation identifier, speed and errors.</li>
              <li><strong>Feed information:</strong> the news sites your household follows and which stories you have read. Our server collects the stories. Your device loads each story's picture directly from the publisher, and opening a story takes you to the publisher's site, so publishers can see your IP address and ordinary request information.</li>
              <li><strong>Game scores:</strong> when you set a best score in a game while signed in, Loom keeps one number for each game in that household.</li>
              <li><strong>Device preferences:</strong> theme, independent analytics/crash-report consent and notification preferences. The order of your shopping lists and Money accounts and your progress inside games are saved on your device and not sent to Loom. Enabling push notifications registers a device token and platform with Loom for delivery. The Firebase Messaging SDK can initialize installation and delivery identifiers when the Android app starts, separately from optional usage analytics.</li>
              <li><strong>Operational data:</strong> our hosting and infrastructure providers process request information, including IP addresses, timestamps and security/error logs, to operate and protect the service.</li>
            </ul>
            <h2>Why we use it</h2><p>We process account and household data to provide the service you request, including authentication, household sharing, calculations, reminders, feed reading and games. We rely on performance of our agreement for these functions, consent for optional analytics and crash reports, and legitimate interests in service reliability and security. We may also process information to meet applicable legal obligations or respond to rights requests.</p>
            <p>We count accounts, households, how many people opened Loom in the last week and how many households use each main part of it, and we check that our servers are working. Only Loom's administrators can see these totals, which contain no names and nothing you have written. Once Loom has at least ten households, its website shows rounded totals of households and people.</p>
            <p>Receipt photos are optional. Camera access is used only when you choose Take photo. The photo picker grants access to the selected image rather than your whole library.</p>
            <h2>Optional Firebase Analytics</h2><p>The Android and iOS apps offer Google Firebase Analytics. Collection is <strong>off by default</strong> until you choose it in the startup privacy sheet or You → What you share. We log a limited set of screen names and successful feature-use events. Firebase also processes app and device information, a pseudonymous app-instance identifier, session information and approximate geographic information derived by Google from network requests. We do not attach your account ID, email, household identifier, shopping/reminder text, RSS URLs, expense amounts, payment details, photos or financial records to analytics events.</p>
            <p>Loom disables advertising-ID collection and advertising/personalization consent. The app has no advertisements. The public policy website contains no analytics scripts or advertising trackers.</p>
            <p>Turn analytics off in You → What you share at any time to stop future collection and reset local analytics data and its app-instance identifier. Previously processed data follows the Google Analytics property's retention settings; aggregated reports may remain. Contact us about analytics data requests. Learn more from <a href="https://firebase.google.com/support/privacy">Firebase privacy information</a> and <a href="https://policies.google.com/privacy">Google's Privacy Policy</a>.</p>
            <h2>Optional crash reports</h2><p>Firebase Crashlytics is available on Android and iOS. It has a separate choice, <strong>off by default</strong>, in the startup privacy sheet and You → What you share. Declining either optional category does not stop household features from working. Notification permission is a separate choice, explained when you create or view a reminder or turn it on in You.</p>
            <p>When you allow crash reports, Firebase processes crash traces, exception/error information, app and operating-system versions, device characteristics and a pseudonymous installation identifier to help diagnose failures. Loom does not set a Crashlytics user ID or attach household names, expense records, payment details, photos or other shared content as custom report data. Native error information can contain context generated by a failing library. Turning reporting off stops future uploads and deletes unsent reports on the device; previously uploaded reports follow Firebase's retention rules. Reports stored during an opted-out period are discarded before a later opt-in. Contact us about historical diagnostic-data requests.</p>
            <h2>Who can see information</h2><p>Members of a household can see the content and financial records shared with that household, together with members' display names and pictures, birthdays, best game scores and the payment details they chose to add. Wishes and gift ideas follow the rules described above. Treat shared lists, reminders and descriptions as visible to those members.</p>
            <p>The app adds payment details to a message only when their owner shares a balance or a request to be paid back. When you share a list, an expense or a balance from Loom, you choose the people or apps that receive it.</p>
            <p>When you leave a household, its members can no longer see your payment details or profile picture unless you share another household with them. Your past expenses, payments and other shared records stay with the household, with your current display name beside them.</p>
            <p>Supabase provides authentication, database hosting, server functions and related infrastructure. Google Firebase Cloud Messaging delivers Android notifications; Apple Push Notification service delivers iOS notifications. Notification messages may contain household content and may appear on a device's lock screen. Google Firebase processes optional analytics and crash reports on Android and iOS when enabled. GitHub hosts these public legal pages. These providers process information needed for their services; their documentation describes their locations and safeguards.</p>
            <p>We do not sell personal data. We do not use your household content to target advertising. Information may be processed outside your country; applicable provider contractual safeguards and data-protection requirements apply to international transfers.</p>
            <h2>Retention and deletion</h2><p>We keep your account information until your account is deleted, and household content until your household deletes it or is itself deleted. Some things work differently:</p>
            <ul>
              <li><strong>Things you delete:</strong> expenses, payments, recurring bills, wishes and shopping items are hidden, but we keep a copy until the household, or the shopping list or trip account they belong to, is deleted. Shopping items are kept so that Loom can suggest things you have bought before. Someone who had already taken a wish can still see it, marked as removed. A guest you remove stays named on the expenses and payments they were part of. Contact us if you need something erased sooner.</li>
              <li><strong>Photos and pictures:</strong> we delete the file shortly after you remove or replace it, or delete its expense. Uploads that were never finished go within about an hour for profile and household pictures, and about a day for receipts.</li>
              <li><strong>Notifications we sent:</strong> 30 days. A notice that a wish was removed is kept longer, so that you are not told twice.</li>
              <li><strong>News stories and whether you read them:</strong> about 90 days after publication. They stay longer while the site still lists the story, or if its feed stops working.</li>
            </ul>
            <p>After a household is deleted, we keep a short record of the deletion and of past changes to its members, roles and invitations. It holds identifiers and times, without names or household content. When we delete your account, we remove the records that identify you.</p>
            <p>You can request account and associated-data deletion using You → Delete account, or the <a href="{prefix}/delete-account/">public deletion page</a>. We verify requests and normally complete them within 30 days, or explain any lawful extension.</p>
            <p>Deletion removes account credentials and identifying profile information, including your picture, payment details, birthday, wishes, gift ideas, best game scores, device registrations, notification preferences and which stories you read. If you own a shared household, someone else may need to become its owner. A household you use alone may be deleted. Shared records may be retained in pseudonymized form where a documented legal obligation or other lawful exception requires retention; we explain any retained information and the applicable reason when handling your request. You may also request redaction of personal information from shared content.</p>
            <p>Provider backups and security logs can retain residual information until their normal retention periods expire. We do not return deleted identifying information to active use when restoring ordinary service backups. Anything you shared outside Loom is controlled by its recipients.</p>
            <h2>Your choices and rights</h2><p>You can withdraw optional analytics and crash-report consent, manage notification permissions, change or remove your picture and payment details, and leave a household. For a copy of your data, contact us. Depending on the law that applies to you, you may request access, correction, deletion, portability or restriction of your data, object to processing, and complain to your local data-protection authority. Contact {contact}; we may verify your identity before responding.</p>
            <h2>Age and security</h2><p>Loom is intended for adults aged 18 or over. We use authenticated connections, household access controls and platform-protected session storage. No service can guarantee complete security; contact us if you believe an account or household has been compromised.</p>
            <h2>Changes</h2><p>We update the effective date when this policy changes. Material changes will be communicated through the app or another appropriate channel. New optional data uses require an appropriate choice before they begin.</p>'''),
        'terms': ('Terms of use', f'''
            <p class="lead">A shared home works better with clear expectations.</p><p><strong>Effective date and terms version: {version}.</strong></p>
            <h2>The agreement</h2><p>{provider} These terms govern Loom. By creating an account and accepting the terms, you agree to them. The <a href="{prefix}/privacy/">Privacy Policy</a> explains personal-data processing. You must be at least 18 and able to enter this agreement.</p>
            <h2>Your account and households</h2><p>Provide an email you control, protect your sign-in credentials, and contact us about unauthorized access. Invite people only to households you are authorized to manage. Other members can see information shared with their household. Household owners should use membership and invitation privileges responsibly.</p>
            <h2>Expenses and reminders</h2><p>Loom records information and calculates balances from the data members enter. Members remain responsible for checking amounts, splits, recurring schedules, statements and repayments. Payments happen through methods members arrange independently. Loom provides a recordkeeping tool; it does not provide banking, payment execution or financial advice.</p>
            <p>Recurring schedules can generate additional records until paused or cancelled. Notifications depend on device settings, permissions and service availability. Keep independent arrangements for critical or time-sensitive obligations.</p>
            <h2>Your content</h2><p>You retain your rights in content you add. You give us permission to host, process and display it as needed to provide Loom to you and the household members you choose. Add content you have permission to share. Respect other people's privacy and rights.</p>
            <h2>Acceptable use</h2><p>Use Loom lawfully. Do not attempt to access other households, compromise security, abuse invitations or notifications, distribute unlawful content, or disrupt the service. We may restrict access to address abuse, security concerns or legal requirements, and will provide notice where appropriate.</p>
            <h2>Third-party services and feeds</h2><p>Loom relies on infrastructure and notification providers. RSS publishers control their content and linked websites. Opening external links or sharing an export can involve another provider's terms and privacy practices.</p>
            <h2>Availability and changes</h2><p>We aim to provide a useful service but availability, delivery times and uninterrupted operation can vary. Keep copies of information you need. We may improve, change or discontinue features, with reasonable notice for material changes where practicable or legally required. Paid features, if introduced, require separate price and purchase disclosures.</p>
            <h2>Responsibility and consumer rights</h2><p>You are responsible for your entries and household agreements. Our responsibility is subject to applicable law. Nothing in these terms excludes rights or liabilities that cannot lawfully be excluded, including mandatory consumer protections and liability for conduct for which the law prohibits exclusion.</p>
            <h2>Leaving Loom</h2><p>You can stop using Loom and <a href="{prefix}/delete-account/">request deletion of your account and associated data</a>. Shared records and household ownership are handled as explained in the Privacy Policy and deletion process. Uninstalling the app alone does not delete your server account.</p>
            <h2>Applicable law and contact</h2><p>Mandatory consumer protections, applicable laws and dispute-resolution rights in the jurisdiction that applies to you remain in effect. Contact {contact} to raise an issue or ask about these terms.</p>'''),
        'delete-account': ('Delete your Loom account and data', f'''
            <p class="lead">You can request deletion here, even if you have already uninstalled Loom.</p>
            <div class="request"><h2>Send a deletion request</h2><p>Email {contact} from the email address used for your Loom account. Use the subject <strong>Loom account deletion</strong>.</p><a class="button" href="mailto:{email}?subject=Loom%20account%20deletion">Request account deletion</a></div>
            <h2>What to include</h2><p>Tell us that you want your Loom account and associated data deleted. If you cannot access your account email, tell us how to reach you so we can arrange verification. Never send passwords, signing keys or authentication tokens. If you own a shared household, identify it so we can discuss ownership transfer.</p>
            <h2>What happens next</h2><ol><li>We verify that the request comes from the account holder.</li><li>We explain any required ownership transfer and any shared records that must be retained.</li><li>We remove credentials, identifying profile information, your picture, payment details, birthday, wishes, gift ideas, best game scores, device registrations, notification preferences and which stories you read, and remove households used only by you where appropriate.</li><li>We confirm completion, normally within 30 days of verification, or explain a lawful extension.</li></ol>
            <p>Some shared records may remain in pseudonymized form where a documented legal obligation or other lawful exception requires retention. Backups and security logs follow provider retention periods. We explain relevant exceptions in our response. You can request deletion or correction of specific personal information without deleting your entire account.</p>
            <h2>Analytics and your device</h2><p>Turn off analytics and crash reports independently in You → What you share on Android or iOS. Turning off analytics resets its local analytics identifier; turning off crash reporting deletes unsent reports and stops future uploads. Contact us about historic analytics data requests; we do not link analytics events to your Loom account. Uninstalling alone does not submit an account deletion request.</p>
            <h2>Contact</h2><p>{provider} See the <a href="{prefix}/privacy/">Privacy Policy</a> for the complete data-handling explanation.</p>'''),
    }
    style = '''*{box-sizing:border-box}body{margin:0;background:#fbf8f1;color:#2d302b;font:17px/1.75 system-ui,-apple-system,sans-serif}a{color:#78551b;text-underline-offset:4px}a:focus-visible{outline:3px solid #9b772b;outline-offset:5px}header,main,footer{max-width:900px;margin:auto;padding:28px}header{display:flex;gap:24px;align-items:center;justify-content:space-between;border-bottom:1px solid #e4ddce}header>a{display:flex;align-items:center;gap:12px;text-decoration:none;font-size:24px;font-weight:750;color:#2d302b}header img{width:44px;height:44px;border-radius:12px}nav{display:flex;gap:20px;flex-wrap:wrap;font-size:14px}main{padding-top:64px;padding-bottom:72px}h1{font-size:clamp(35px,6vw,58px);line-height:1.12;letter-spacing:-.04em;font-weight:650;max-width:750px;margin:0 0 24px}h2{font-size:24px;line-height:1.3;margin-top:42px;letter-spacing:-.02em}.eyebrow{text-transform:uppercase;letter-spacing:.18em;color:#78551b;font-size:12px;font-weight:750}.lead{font-size:23px;line-height:1.5;color:#65675f;max-width:700px}li{padding:5px 0}footer{font-size:13px;border-top:1px solid #e4ddce;color:#65675f}.cards{display:grid;grid-template-columns:repeat(3,1fr);gap:16px;margin:44px 0}.cards a,.request{border:1px solid #ded6c4;border-radius:20px;background:#fffdf7;padding:24px}.cards a{text-decoration:none}.cards span{display:block;color:#65675f;font-size:15px;margin-top:12px}.milestones{display:grid;grid-template-columns:repeat(2,1fr);gap:16px;margin:44px 0 -28px}.milestones p{margin:0;border-radius:20px;background:#fffdf7;border:1px solid #ded6c4;padding:24px}.milestones strong{display:block;font-size:44px;line-height:1.1;letter-spacing:-.03em;color:#1e6b57}.milestones span{display:block;margin-top:8px}.request h2{margin-top:0}.button{display:inline-block;background:#78551b;color:white;border-radius:12px;padding:12px 22px;text-decoration:none}.draft{padding:12px;background:#fff0c4;border:1px solid #b18a2f}@media(max-width:640px){header{align-items:flex-start;flex-direction:column;gap:16px}.cards,.milestones{grid-template-columns:1fr}main{padding-top:36px}body{font-size:16px}}'''
    (output / 'assets').mkdir(exist_ok=True)
    (output / 'assets/style.css').write_text(style)
    logo = ROOT / 'shared/entrypoint/src/commonMain/composeResources/drawable/loom_logo.png'
    shutil.copyfile(logo, output / 'assets/loom-logo.png')
    for slug, (title, body) in pages.items():
        target = output / slug
        target.mkdir(exist_ok=True)
        warning = '<p class="draft">Unpublished draft — publisher details await confirmation.</p>' if allow_draft else ''
        html = f'''<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="description" content="Loom household management: privacy, terms and account deletion."><meta name="loom-policy-version" content="{version}"><link rel="stylesheet" href="{prefix}/assets/style.css"><title>{escape(title)} · Loom</title></head><body><header><a href="{prefix}/"><img src="{prefix}/assets/loom-logo.png" alt="">Loom</a><nav aria-label="Legal documents"><a href="{prefix}/privacy/">Privacy</a><a href="{prefix}/terms/">Terms</a><a href="{prefix}/delete-account/">Delete account</a></nav></header><main>{warning}<p class="eyebrow">Life, woven together</p><h1>{escape(title)}</h1>{body}</main><footer>{publisher} · {contact}<br>Policy version {version}</footer></body></html>'''
        (target / 'index.html').write_text(html)
    (output / '.nojekyll').write_text('')
    (output / 'release.json').write_text(json.dumps({'app':'Loom','package':'com.eyther.lumbridge','version':config['POLICY_VERSION'],'publisher':config['PUBLISHER_NAME'],'draft':allow_draft}))
    print('Built Loom policy pages' + (' (unpublished draft)' if allow_draft else ''))

if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--draft', action='store_true')
    parser.add_argument('--milestones', action='store_true', help='show the rounded public totals')
    parser.add_argument('--output', type=Path, default=ROOT/'legal-site/dist')
    arguments = parser.parse_args()
    try:
        build(arguments.output, arguments.draft, fetch_milestones() if arguments.milestones else None)
    except ValueError as error:
        raise SystemExit(str(error))
