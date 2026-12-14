#!/usr/bin/env bash
# Makes Lyceum's Play upload key and hands it to GitHub Actions, in one go.
# Run it once, on your own computer, from the repository root:
#
#   tools/upload_key.sh ~/keys
#
# It creates ~/keys/lyceum-upload.jks (outside the repository; keep it and the password in your
# password manager), stores the four signing secrets in the lyceum repository with the GitHub CLI
# (`gh auth login` first), and prints the key's SHA-1 for the Drive OAuth client
# (docs/drive-setup.md). Nothing is written inside the repository. If a key already exists in
# that folder, it is reused rather than replaced.
set -euo pipefail

dir="${1:?Give a folder outside the repository for the key, for example: tools/upload_key.sh ~/keys}"
repo="${LYCEUM_REPO:-admintoolcrate/lyceum}"
alias_name="upload"
mkdir -p "$dir"
keystore="$(cd "$dir" && pwd)/lyceum-upload.jks"

case "$keystore" in
  "$(git rev-parse --show-toplevel 2>/dev/null || echo /nonexistent)"/*)
    rmdir "$dir" 2>/dev/null || true
    echo "Choose a folder outside the repository: the key must never be committed." >&2; exit 1 ;;
esac
for tool in keytool gh base64; do
  command -v "$tool" >/dev/null || { echo "This needs $tool on the PATH." >&2; exit 1; }
done

read -r -s -p "Password for the upload key (at least 6 characters): " pass; echo
if [ ! -f "$keystore" ]; then
  read -r -s -p "Same password again: " again; echo
  [ "$pass" = "$again" ] || { echo "Those didn't match." >&2; exit 1; }
  [ "${#pass}" -ge 6 ] || { echo "keytool needs at least 6 characters." >&2; exit 1; }
  keytool -genkeypair -keystore "$keystore" -alias "$alias_name" -keyalg RSA -keysize 4096 \
    -validity 10000 -storepass "$pass" -keypass "$pass" -dname "CN=Lyceum, O=ToolCrate"
  echo "Made $keystore"
else
  keytool -list -keystore "$keystore" -alias "$alias_name" -storepass "$pass" >/dev/null 2>&1 ||
    { echo "That password doesn't open $keystore." >&2; exit 1; }
  echo "Using the existing $keystore"
fi

# The same password protects the store and the key.
printf '%s' "$(base64 < "$keystore" | tr -d '\n')" | gh secret set UPLOAD_KEYSTORE_BASE64 --repo "$repo"
printf '%s' "$pass" | gh secret set UPLOAD_STORE_PASSWORD --repo "$repo"
printf '%s' "$pass" | gh secret set UPLOAD_KEY_PASSWORD --repo "$repo"
printf '%s' "$alias_name" | gh secret set UPLOAD_KEY_ALIAS --repo "$repo"
echo "The four signing secrets are set in $repo."

echo
echo "Upload key SHA-1 (for the Android OAuth client, RELEASE.md step 7):"
keytool -list -v -keystore "$keystore" -alias "$alias_name" -storepass "$pass" | grep -m1 'SHA1:'
