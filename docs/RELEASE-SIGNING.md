# Release signing setup

The workflow already builds signed APK/AAB files on version tags and verifies that
both artifacts use the same certificate. Private GitHub Secrets have NOT been set
by this source update.

On your trusted computer, install Java 17 and GitHub CLI, then run:

```sh
gh auth login
bash scripts/setup_release_signing.sh
```

Use your existing release/upload keystore for an already published app. Replacing
it may prevent updates. For a new app, the script can create a key interactively.
Never upload the keystore or passwords in chat, source ZIPs, or git commits. Keep
two encrypted offline copies of the keystore and its passwords.

The script sets repository Actions secrets KEYSTORE_BASE64, KEYSTORE_PASSWORD,
KEY_ALIAS, and KEY_PASSWORD without printing them. Review Actions permissions,
versionCode, versionName, and CHANGELOG.md before pushing the matching release tag:

```sh
git tag v1.7.1
git push origin v1.7.1
```

Only do this once the commit is pushed and tests pass. Download APK/AAB and
SHA256SUMS from the resulting release. Google Play also requires store listing,
policy declarations, and Play App Signing enrollment; signing alone does not
publish the app.
