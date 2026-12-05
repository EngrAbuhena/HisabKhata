# Hisab Khata

**Android Cash Book, Loan Ledger & Notepad — v1.7.1**  
Package: `com.hisabkhata` · Version code: **13** · Android **7.0+ (API 24)**

Hisab Khata records deposits, costs, money lent, money borrowed and notes.
It is local-first: ledger work is saved on the device, with optional account-based
cloud sync and Google Drive backups.

## What's new in v1.7.1

- **Superadmin-managed accounts:** Create a user from the in-app Admin Dashboard
  with an email and temporary password.
- **Mandatory password setup:** After signing in with a temporary password, the
  user must choose a different password before entering the app or syncing data.
- **Superadmin-assisted recovery:** Reset a non-Superadmin account's password from
  the dashboard. The user signs in with the new temporary password and repeats
  mandatory password setup.
- **Backend enforcement:** The password-required flag is stored in admin-controlled
  Auth metadata. Database policies and account checks restrict cloud access until
  setup is complete, including for sessions with older JWT claims.
- **Release continuity:** Retains the signed-release workflow and the narrow R8
  rule for SLF4J's optional `StaticLoggerBinder` binding.

Existing users are not forced to change passwords merely by upgrading. The prompt
applies to newly created temporary-password accounts and accounts reset through
the new recovery flow.

## Features

### Cash Book & Loan Ledger

- Deposits, costs, running balances, search and month/date filters.
- Money lent and borrowed, with optional linked Cash Book entries.
- Mobile-friendly tables and confirmation before destructive operations.
- Exact integer-paisa storage for monetary values.
- CSV, Excel and PDF reports; CSV and Excel import with fictional bundled samples.

### Notepad

- Category, title, body, pinned notes and date/time display.
- Default category: **Uncategorized**.
- Private notes and public-note sharing, with optional author display.
- Other users' public notes are excluded from your backups.

### App modes & appearance

- **Local Only:** Use local features without signing in to cloud sync.
- **Full:** Sign in for account-based cloud features.
- **Remember Me:** Restore a saved session on restart when enabled. Temporary-
  password accounts must still complete password setup.
- English, Bengali and follow-phone language options; 0–9 digits in both languages.
- System, light and dark modes; bundled Inter font.
- Three color palettes: **Emerald Ledger**, **Midnight Indigo**, **Forest & Gold**.

### Sync & conflict resolution

- Manual **Sync now**, sign-in sync and network-constrained background sync.
- WorkManager uses a **15-minute minimum interval**; Android may delay execution.
  This is not realtime sync.
- Paginated cloud pulls and propagation of supported cloud soft deletions.
- Account-scoped upload queues and account-switch cache handling.
- Settings shows sync status and last successful sync time.
- **Keep Local / Keep Cloud** choices for conflicting changes.

### Backup & restore v2

- Local JSON, manual Google Drive and opt-in automatic daily Drive backups.
- Owned active notes are included with category, pinned status, visibility and
  modification time. Other authors' public feed notes are excluded.
- Account-owned backups include owner metadata and require the owning account
  for restore. Local-only and legacy backups without owner metadata remain portable.
- Version 1 ledger backups remain readable.
- Merge or confirmed replacement restore; Drive backup list and backup timestamps.

## Accounts & temporary passwords

There is no self-registration screen. In v1.7.1, only **Superadmin** can create
accounts or reset passwords through the app. Normal Admin accounts cannot perform
these actions, even by calling the new backend endpoint directly.

### Create an account

1. Sign in as Superadmin and open **Settings → Admin Dashboard**.
2. Choose **Create User** and enter email, name, role and a temporary password.
3. Use **8–128 characters** and share the temporary password through a trusted,
   private channel. The app does not email passwords or retain them for later display.
4. The user signs in with the email and temporary password.
5. The app asks for the temporary password again, a different new password and
   matching confirmation. Successful setup unlocks the app.

### Recover a user's password

1. Superadmin opens the user's dashboard card and selects **Reset password**.
2. Superadmin assigns another temporary password and shares it securely.
3. The user signs in with it and chooses a new password through the same flow.

Superadmin self-recovery is intentionally excluded from this dashboard flow.
Recover the owner account through trusted Supabase administration.

**Password reset is not a remote wipe.** It cannot erase data already cached on
an offline device. Older app versions may still show their offline cache.
See [Temporary passwords](docs/TEMPORARY-PASSWORDS.md) for deployment details and
manual acceptance tests.

## How cloud sync behaves

- **Local first:** Changes are saved locally before cloud upload. Signed-in writes
  use a durable, account-scoped queue; eligible unqueued local data is adopted for sync.
- **Retry-safe identity:** Stable client IDs identify records across devices and
  reduce duplicate uploads on retries.
- **Account scope:** Queued work is sent only for its recorded account. Switching
  accounts changes the local cache; keep a tested backup before account changes.
- **Conflicts:** Updates use the last known server version. Conflicting local edits
  remain queued until explicitly resolved in Settings.
  - **Keep Local** authorizes overwriting the cloud copy.
  - **Keep Cloud** downloads cloud state before discarding the conflicting queue entry.
  - The dialog identifies the record type/local ID; it is not a field-by-field diff.
- **Linked entries:** Loan/cash pairs use the backend's atomic linking operation.
- **Pull protection:** Pulls preserve queued edits, including unresolved conflicts.
- **Background authentication:** Cold-process sync requires Remember Me. Local Only
  mode does not run cloud sync, and temporary-password accounts remain gated.

Cloud authorization protects private ledgers from other ordinary app accounts,
including Admin and Superadmin dashboard users. It does **not** hide data from
whoever controls the Supabase infrastructure. Public notes are intentionally shared.
Sync is not encryption and is not a substitute for backups.

## Backup & restore

### Local JSON

Use the app's transfer/backup controls to export a JSON snapshot. Copy it somewhere
safe and test restoration before relying on it. Reports exported as CSV, Excel or
PDF are **not** complete backups.

### Google Drive

1. Open **Settings → Backup and restore** and sign in with Google.
2. Select the account and authorize private Drive app-data access.
3. Create a manual backup and verify it appears in the backup list.
4. Optionally enable automatic daily backup, which aims for **11:45 p.m. device-local
   time**. Android may defer it for connectivity, power or other restrictions.
5. Select a backup and restore manually, choosing merge or confirmed replacement.

Google authorization is separate from the app's Supabase account. Drive requires
internet, Google Play services and the correct OAuth configuration.

### Restore limitations

- Merge appends records and may create duplicates, including repeated note merges.
- Replace restores replace active owned notes while preserving other authors'
  cached public feed notes.
- Restore is not a server-wide rollback. Cloud rows absent from a backup are not
  automatically deleted and can reappear on sync.
- Restore is never automatic. Backups are limited to **32 MiB**.
- Owner metadata is a restore safety check, **not encryption or tamper protection**.
- Android may delay background work; force-stopping the app prevents background
  work until it is reopened.

See [Backup and sync v2](docs/BACKUP-SYNC-V2.md).

> **Data-loss warning:** Uninstalling the app or clearing its data deletes local
> records. Before uninstalling, switching devices, changing signing identity or
> replacing data, create and test a backup. Android automatic app backup is disabled.
> JSON, CSV, Excel and PDF files are not encrypted by the app. Protect exported
> files and your Google account. See [Privacy](PRIVACY.md).

## Build requirements

- JDK **17**.
- Android SDK Platform **35** and Build-Tools **35.0.0**; Gradle may install other
  required SDK components when licenses are accepted.
- Included Gradle **8.9** wrapper and Android Gradle Plugin **8.7.3**.
- Network access for dependency downloads.
- A configured Supabase backend for account and sync features.

### Debug build & tests

From the repository root:

```bash
chmod +x gradlew
./gradlew --no-daemon testDebugUnitTest assembleDebug
./gradlew --no-daemon lint
# Optional, with a connected Android device/emulator:
./gradlew connectedDebugAndroidTest
```

On Windows, use `gradlew.bat`. Debug APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

To use another Supabase project:

```bash
./gradlew assembleDebug \
  -PsupabaseUrl=https://YOUR-PROJECT.supabase.co \
  -PsupabasePublishableKey=sb_publishable_...
```

Alternatively set `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` in the build
environment. A publishable client key is designed to ship in an app; security
still depends on correct backend authorization and Row Level Security.
**Never put a service-role key, secret API key or database password in Android
source, BuildConfig, the repository or a downloadable ZIP.**

## Signed releases & GitHub Actions

The included release workflow runs on pushes to `main`, matching `v*` tags, or
manual **Run workflow**. It builds signed APK/AAB files and publishes a GitHub
Release with checksums when signing is configured and checks pass.

### One-time signing setup

Configure these repository **Actions secrets**:

| Secret | Purpose |
| --- | --- |
| `KEYSTORE_BASE64` | Base64-encoded private keystore |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Signing-key alias |
| `KEY_PASSWORD` | Signing-key password |

On your trusted local computer, Java 17 and GitHub CLI can assist:

```bash
gh auth login
bash scripts/setup_release_signing.sh
```

Use the existing release/upload key for an already published app. Keep encrypted
offline backups of the keystore and passwords. Base64 is encoding, not encryption.
Never commit signing material.

### Upload source & build v1.7.1

1. Extract the GitHub-ready source ZIP.
2. Copy its **contents**, including hidden `.github`, into the existing repository
   root. Do not create a nested repository or upload the ZIP as a single source file.
3. Commit and push to `main`.
4. Follow **Actions → Signed Android release**.
5. After success, download the APK/AAB from **Releases → Hisab Khata v1.7.1** or the
   signed workflow artifact.

For later releases, increase `versionCode` and `versionName`, add matching changelog
notes, and avoid reusing published versions/tags. The workflow fails if required
signing secrets are missing; it does not publish unsigned files as signed releases.

### Local release build

Use the ignored `keystore.properties` file based on
`keystore.properties.example`, or supply `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`,
`KEY_ALIAS` and `KEY_PASSWORD` in the environment:

```bash
./gradlew --no-daemon testDebugUnitTest lint assembleRelease bundleRelease
```

Outputs:

```text
app/build/outputs/apk/release/app-release.apk
app/build/outputs/bundle/release/app-release.aab
```

Without signing configuration, local release builds warn and produce unsigned
output. Release builds keep R8 and resource shrinking enabled. The ProGuard file
suppresses only the known optional SLF4J binder warning:

```proguard
-dontwarn org.slf4j.impl.StaticLoggerBinder
```

A release-signed APK generally cannot update a debug-signed installation. Android
requires a compatible signing certificate, the same application ID and a suitable
version code. Back up data before any uninstall or signing transition. Do not
assume that older distributed artifacts used a production signing certificate.

Signing does **not** automatically publish to Google Play. Play Console setup,
store listing, policy declarations and Play App Signing remain separate steps.
See [Release signing](docs/RELEASE-SIGNING.md).

## Supabase backend

`backend/` contains migrations, authorization policies, Edge Functions and tests.
Deploying Android source through GitHub does not automatically deploy this backend
to a different Supabase project.

For v1.7.1, backend setup includes:

- `account-password`: authenticated status, temporary-password change,
  Superadmin account creation and password reset.
- Legacy create-user handler (`quick-handler` on the configured project): delegates
  account creation to the same Superadmin-only flow.
- Password-readiness migrations covering data policies, public notes feed and
  shared active-account/RPC checks.

The configured project's password endpoints and gates were deployed during the
v1.7.1 implementation. On a separate project, apply the supplied migrations in
order and deploy the functions. The password endpoints use explicit bearer-token
validation with Supabase Auth; do not remove it even when platform JWT verification
is disabled. Privileged credentials stay in the Edge runtime, never in Android.

For the backend's local account test suite:

```bash
cd backend
./scripts/run_local_accounts_tests.sh
```

This requires the PostgreSQL setup described in [Backend README](backend/README.md).

## Google Drive setup

Enable Google Drive API, configure the OAuth consent screen/test users and register
Android OAuth credentials for `com.hisabkhata` using the SHA-1 of each installed
build's signing certificate. The app requests the `drive.appdata` scope.
See [Google setup](docs/GOOGLE_SETUP.md). Live Google authorization and Drive
operations require your own Google Cloud configuration and device testing.

## Language / ভাষা

Open **Settings → Language** and choose **English**, **বাংলা**, or **Follow phone
language**. The choice is saved and works offline. Bengali is used when supported
by the selected phone-language setting; otherwise English is used.

Numbers use 0–9 digits in both app languages. Amount fields accept Bengali digits
and normalize them; existing names, note bodies and descriptions are not translated.
English/Bengali CSV and Excel headings are recognized. JSON keys remain language-
independent. For exports intended for older app versions, prefer English headings.
System-owned dialogs may follow the phone's language rather than the app setting.

## Validation & testing

For the v1.7.1 implementation:

- **90 JVM unit tests passed**, including password-policy tests.
- Debug APK assembly succeeded.
- English/Bengali translation checks passed (**412 resources**).
- Repository secret scan passed.
- Both password endpoints rejected missing and invalid bearer tokens with HTTP 401.

These checks are not a substitute for device acceptance testing. Before production,
test user creation, first-login password setup, recovery, Remember Me, offline
changes, two-device conflicts and live Drive backup/restore using disposable data.
The signed GitHub release still needs to complete with your private signing secrets.

## Project structure

```text
app/src/main/java/com/hisabkhata/
  data/                     Room, cloud APIs, sync, transfer, preferences and Drive
  domain/                   Ledger logic, password policy, sync and backup codecs
  ui/                       Compose screens, admin dashboard, auth and themes
app/src/main/assets/samples/ Fictional CSV/XLSX import examples
app/src/main/res/            English/Bengali strings, bundled fonts and resources
app/src/test/                JVM unit tests
app/src/androidTest/         Android/Room and UI tests
app/schemas/                 Exported Room schemas
.github/workflows/           CI and signed-release automation
backend/                    Supabase migrations, Edge Functions and tests
scripts/                    Build, validation and signing helpers
docs/                       Setup, signing and feature documentation
```

## Known limitations

- Background sync and backup timings are best-effort, not exact alarms.
- No dedicated app lock or backup encryption is included.
- Restoring a backup does not roll back or delete the entire cloud account.
- Large monetary values may be compressed on narrow screens; accessibility exposes
  full values. Excel has about 15 significant digits of numeric precision, so larger
  exact exported values are written as text.
- Screenshots are not bundled. Use fictional, sanitized data when adding them.

## Documentation

- [Changelog](CHANGELOG.md)
- [Privacy](PRIVACY.md)
- [Temporary passwords & recovery](docs/TEMPORARY-PASSWORDS.md)
- [Backup & sync v2](docs/BACKUP-SYNC-V2.md)
- [Release signing](docs/RELEASE-SIGNING.md)
- [Google Drive setup](docs/GOOGLE_SETUP.md)
- [GitHub upload instructions](UPLOAD-TO-GITHUB.md)

## Rights

All rights reserved. No open-source license has been granted with this project.
