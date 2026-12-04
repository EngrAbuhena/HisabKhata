# Hisab Khata v1.7.1 — GitHub-ready source

1. Extract this ZIP. Copy the CONTENTS into your repository root, alongside .git.
   Include the hidden .github folder. Do not nest another HisabKhata directory.
2. Commit and push to main. The included user-provided release workflow runs
   automatically (or use Actions > Signed Android release > Run workflow).
3. The four release signing secrets must already be configured in GitHub Actions.
   Never upload a keystore or password to the repository.
4. Download the signed APK/AAB from Releases > Hisab Khata v1.7.1 after success.
   Uploading this ZIP as a single file does not trigger an Android source build.

## Backend
The connected Supabase project has the password endpoints and database gates
already deployed. You do not need to rerun the included migrations there.
For a separate project follow docs/TEMPORARY-PASSWORDS.md. Source ZIP upload alone
does not deploy Edge Functions or migrations to a different backend.

## New user/recovery flow
Superadmin creates a user with an 8–128 character temporary password, or uses Reset
password on an existing non-Superadmin user. Share it securely. After signing in,
the user must enter the temporary password again and choose a different new
password before accessing the app. Normal Admin accounts cannot create/reset users.

See docs/TEMPORARY-PASSWORDS.md for acceptance tests and offline-cache limitations.
