# Upload and automatic release

1. Extract this ZIP. Copy its CONTENTS into your existing repository root (next to .git).
   Do not copy a parent folder, and do not create another HisabKhata directory.
   Include the hidden .github directory. This ZIP contains no .git repository.
2. One-time signing setup is REQUIRED: run bash scripts/setup_release_signing.sh
   on a trusted computer, or configure KEYSTORE_BASE64, KEYSTORE_PASSWORD,
   KEY_ALIAS and KEY_PASSWORD under GitHub Settings > Secrets and variables > Actions.
   Use the existing upload/release key if already published. Never commit a private key.
3. Commit and push the extracted files to main. Uploading the ZIP itself does NOT
   build the project. GitHub web uploads must include the extracted folders and .github.
4. Open Actions > Signed Android release. It runs on main pushes, v* tags, or Run workflow.
5. When successful, download APK and AAB from Releases > Hisab Khata v1.7.0,
   or from the signed workflow artifact. Missing secrets fail clearly; unsigned
   APKs are not published as signed releases.

For subsequent releases increase versionCode/versionName and add matching changelog
notes before pushing main. Avoid reusing published versions/tags.
Google Play publication remains a separate manual step.
