# Backup and sync v2 (1.7.0)

- JSON export, manual Drive backup, and automatic Drive backup share the same snapshot.
- Format v2 stores only active, owned notes with category, title, body, pinned,
  isPublic, showAuthor, and modification time. Other authors' public feed entries
  are excluded. Format v1 ledger backups remain readable.
- New account-owned backups include ownerAccountId and require that account to
  be signed in for restore. Local-only and legacy backups have no owner metadata;
  they remain portable. This metadata is a safety check, not encryption or proof
  of identity: anyone with the JSON file can read or modify it.
- Replace restores replace active owned notes, preserving other authors' cached
  public notes. Merge appends notes using new local IDs. Repeated merges can
  duplicate notes. Restoring is not a server-wide rollback and does not delete
  cloud records absent from the backup. Existing cloud data may reappear on sync.
- WorkManager schedules sync with a connected-network constraint and a 15-minute
  minimum interval. Android power management may delay jobs; this is not realtime.
  Local Only mode never runs cloud sync. Cold-process background authentication
  requires Remember Me; otherwise sync uses an already signed-in process only.
- Settings offers conflict resolution one queued row at a time. Keep Local
  explicitly authorizes overwriting the cloud row. Keep Cloud downloads the
  server state before discarding the conflicting queue entry. Network failures
  leave the queued edit intact. The dialog identifies row type and local ID; it
  does not provide a field-by-field diff.

Device/Drive integration and two-device conflict scenarios still need manual
acceptance testing. Private release-signing configuration is separate; see
RELEASE-SIGNING.md.
