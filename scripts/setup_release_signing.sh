#!/usr/bin/env bash
# Run on your trusted local machine, never commit the resulting keystore.
set -euo pipefail
command -v gh >/dev/null || { echo 'Install GitHub CLI and run gh auth login first.'; exit 1; }
command -v keytool >/dev/null || { echo 'Install Java 17 first.'; exit 1; }
read -r -p 'Repository (OWNER/REPO): ' repo
read -r -p 'Path to existing keystore (or a NEW path): ' keystore
read -r -p 'Key alias: ' alias
if [[ ! -f "$keystore" ]]; then
  echo 'Only create a new key if this app has never been published with another key.'
  read -r -p 'Create a new release key? Type CREATE: ' confirm
  [[ "$confirm" == CREATE ]] || exit 1
  umask 077
  keytool -genkeypair -v -keystore "$keystore" -storetype JKS -alias "$alias" -keyalg RSA -keysize 3072 -validity 10000
fi
keytool -list -keystore "$keystore" -alias "$alias"
base64 < "$keystore" | tr -d '\r\n' | gh secret set KEYSTORE_BASE64 --repo "$repo"
printf '%s' "$alias" | gh secret set KEY_ALIAS --repo "$repo"
echo 'Enter the same store password when prompted by GitHub CLI:'
gh secret set KEYSTORE_PASSWORD --repo "$repo"
echo 'Enter the same key password (may equal store password):'
gh secret set KEY_PASSWORD --repo "$repo"
echo 'Signing secrets uploaded. Keep at least two encrypted offline keystore backups.'
