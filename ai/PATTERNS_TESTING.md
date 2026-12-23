# Validation and final audit

Adapted from Plannot `ai/PATTERNS_TESTING.md` and reviewer procedure.

Choose behavior tests for concurrency, errors, drafts, date/timezone boundaries, refresh and navigation.
Use disposable PostgreSQL for RLS, atomicity, invitation expiry/revocation/guess limits and upgrades.
Mock HTTP proves wire mapping, not authorization. Use native Android tests for IME, touch geometry,
refresh gestures, background/resume and system Back. JVM Compose tests cover state-driven UI flows.

Run ./gradlew detekt and tools/audit_project.py; appropriate Gradle JVM/common/Android builds; database integration checks;
release tools tests when affected. No concurrent Gradle processes. iOS verification requires macOS/Xcode.
Record actual checks and gaps. Screenshots/previews do not by themselves prove device behavior.

Finish with [the audit](SKILLS_AUDIT.md) of the whole change after validation, and audit again what its
fixes changed. Say which checks could not run.
