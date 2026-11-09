#!/usr/bin/env bash
# Publishes review material for a PR and posts it as one PR comment:
#  - screenshots/recordings -> committed to the `review-assets` branch, embedded inline
#  - APK -> attached to the prerelease `pr-<N>` (download link in the comment)
#  - APK -> also Taildropped to your phone if TAILDROP_TARGET is set
#
# Usage: scripts/publish-review.sh <pr-number> <summary.md> <app.apk> [media files...]
#   summary.md = Claude's description of what changed and how to test it (markdown)
#   media files are shown in the order given; name them e.g. 1-before.png, 2-after.png
set -euo pipefail

PR="${1:?pr number}"; SUMMARY="${2:?summary markdown file}"; APK="${3:?apk path}"; shift 3
REPO="${GITHUB_REPOSITORY:-$(gh repo view --json nameWithOwner -q .nameWithOwner)}"
ASSET_BRANCH="review-assets"
STAMP="$(date +%Y%m%d-%H%M%S)"
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT

[ -f "$SUMMARY" ] || { echo "summary not found: $SUMMARY" >&2; exit 1; }
[ -f "$APK" ] || { echo "apk not found: $APK" >&2; exit 1; }

# 1) Media -> review-assets branch via the contents API (no checkout needed).
MEDIA_MD=""
for f in "$@"; do
  [ -f "$f" ] || { echo "skipping missing file $f" >&2; continue; }
  name="$(basename "$f")"
  path="pr-${PR}/${STAMP}-${name}"
  base64 -w0 "$f" > "$WORK/b64"
  jq -n --rawfile c "$WORK/b64" --arg m "PR #${PR}: ${name}" --arg b "$ASSET_BRANCH" \
     '{message:$m, branch:$b, content:$c}' > "$WORK/body.json"
  gh api -X PUT "repos/${REPO}/contents/${path}" --input "$WORK/body.json" >/dev/null
  url="https://github.com/${REPO}/blob/${ASSET_BRANCH}/${path}?raw=true"
  label="${name%.*}"
  case "$name" in
    *.png|*.jpg|*.jpeg|*.gif|*.webp) MEDIA_MD+="**${label}**"$'\n\n'"<img src=\"${url}\" width=\"270\">"$'\n\n' ;;
    *) MEDIA_MD+="**${label}**: [${name}](${url})"$'\n\n' ;;
  esac
done

# 2) APK -> prerelease pr-<N> (created once, asset replaced on later rounds).
TAG="pr-${PR}"
HEAD_BRANCH="$(gh pr view "$PR" --json headRefName -q .headRefName)"
APK_NAME="${REPO##*/}-pr${PR}-${STAMP}.apk"
cp "$APK" "$WORK/$APK_NAME"
if gh release view "$TAG" >/dev/null 2>&1; then
  # Drop older APKs so the release only holds the current build.
  for old in $(gh release view "$TAG" --json assets -q '.assets[].name'); do
    gh release delete-asset "$TAG" "$old" --yes >/dev/null
  done
  gh release upload "$TAG" "$WORK/$APK_NAME"
else
  gh release create "$TAG" "$WORK/$APK_NAME" --prerelease --target "$HEAD_BRANCH" \
    --title "Review build for PR #${PR}" --notes "Debug build for review of #${PR}. Deleted automatically on merge."
fi
APK_URL="$(gh release view "$TAG" --json assets -q '.assets[0].url')"

# 3) Taildrop to the phone (best effort).
TAILDROP_NOTE=""
if [ -n "${TAILDROP_TARGET:-}" ] && command -v tailscale >/dev/null; then
  if tailscale file cp "$WORK/$APK_NAME" "${TAILDROP_TARGET}:" 2>/dev/null; then
    TAILDROP_NOTE=" (also sent to your phone via Taildrop)"
  fi
fi

# 4) One PR comment with everything.
{
  cat "$SUMMARY"
  echo
  echo "---"
  echo
  [ -n "$MEDIA_MD" ] && printf '%s' "$MEDIA_MD"
  echo "**APK:** [${APK_NAME}](${APK_URL})${TAILDROP_NOTE}"
  echo
  echo "Reply in the Linear issue with feedback, or write approved to merge."
} > "$WORK/comment.md"

gh pr comment "$PR" --body-file "$WORK/comment.md"
echo "Review material posted to PR #$PR"
