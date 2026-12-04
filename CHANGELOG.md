# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions use
[Semantic Versioning](https://semver.org/).

## [1.7.1]

### Added
- Superadmin-created accounts use temporary passwords and must change them before entering the app.
- Superadmin password recovery issues a temporary password and requires a new user-selected password.
- Authenticated account-password Edge Function with server-side role checks.

## [1.7.0]

### Added
- Backup format v2 includes owned notes, categories, visibility, pins, and owner account metadata.
- JSON and Drive use the same snapshot; legacy v1 backups remain readable.
- Network-constrained periodic sync (15-minute minimum; Android may defer execution).
- Settings conflict dialog with explicit Keep Local / Keep Cloud choices.

### Changed
- Cloud pulls protect all queued edits including conflicts, not just the first batch.
- Account-owned backups require the owning account to restore.

## [1.3.0]

### Added
- Sign-in at launch. Accounts are created by the owner in the Supabase dashboard;
  self sign-up stays disabled, and the app has no registration screen.
- Private per-account cloud ledgers: cash entries, loan entries and people belong
  to one account and are never visible to other accounts, admins or the SuperAdmin.
- Offline-first sync with a durable on-device queue. Repeated edits collapse,
  retries are idempotent (`client_id` upserts) and queued work is account-scoped.
- Conflict detection: a row changed on another device is never silently
  overwritten; the change stays queued and Settings shows **Action needed**.
- Cloud pull, so a fresh install or second device shows the account's ledger.
- An Account card in Settings with the signed-in address, sync state, **Sync now**
  and **Sign out**, which warns before hiding unsynced work.
- English and Bengali text for every new screen.

### Changed
- The on-device database gains two sync tables (`sync_ids`, `sync_outbox`) in an
  additive Room migration. Ledger tables, amounts in paisa, dates and
  cash/loan links are unchanged.

### Notes
- Sign-in needs an internet connection the first time. Cached ledger data is used
  offline afterwards.
- Sync is not end-to-end encryption: the Supabase project operator can read the
  database. Keep local JSON backups for recovery.
- Existing v1.2.0 data upgrades in place; take a backup first.

## [1.2.0]

### Added
- English, Bengali and phone-language options under Settings, remembered across restarts.
- Bengali app text, calendar labels and backup alerts; app-generated numbers use 0–9 digits.
- Bengali digit input for amounts and Bengali/English CSV and Excel import headings.
- Bengali report headings, Unicode-safe PDF line wrapping and language/round-trip tests.
- A compact date dialog that keeps both edge columns visible on narrow screens and
  scrolls its calendar on short screens.

### Notes
- Existing ledger records and the JSON backup schema remain unchanged. Imported
  English files remain supported. Google/system-owned screens can use the phone language.
- Translation does not resolve Google OAuth configuration or replace a live Drive test.
- Android `versionCode` is 7; the existing debug certificate remains necessary for
  install-over compatibility and is not suitable for a Google Play release.

## [1.1.0] - 2026-11-07

### Added
- Opt-in automatic Google Drive app-data snapshots around 23:45 device-local time,
  with persistent Android background scheduling, network constraints and retries.
- Last automatic success and actionable failure/reauthorization status; optional
  notification alerts when attention is required.
- Tests for daily scheduling, opt-in/account changes, retries and safe restore paths.

### Notes
- Automatic timing is not exact and may be delayed by Android. Restore remains
  manual; merge appends records and replace requires confirmation.
- Google authorization and real Drive upload/restore must be tested using the
  owner's Google Cloud OAuth project, account, network and Play services.
- Android `versionCode` is 6. The supplied key remains the existing debug
  certificate for install-over compatibility, so these builds are not Play-ready.

## [1.0.0] - 2026-10-31

### Added
- Cash Book with running balances, search and date filters.
- Loan Ledger for money lent or borrowed, with optional linked Cash Book entries.
- Mobile-friendly ledger tables and confirmations for destructive actions.
- CSV, Excel and PDF exports; CSV and Excel import with fictional sample files.
- Local JSON backup and restore, and optional **manual** Google Drive app-data backup,
  restore, backup listing and last-backup time.
- System, light and dark themes.

### Release notes
- The existing app does **not** implement an automatic daily 23:45 Drive backup,
  a dedicated backup log, or an app lock. These are not included in v1.0.0.
- This release preserves the existing application ID, database schema and signing
  certificate; its Android `versionCode` is 5. The certificate is an Android debug
  certificate, so these artifacts are for update compatibility and are not Google
  Play-ready. Reprotecting a keystore copy does not undo any past key exposure.
