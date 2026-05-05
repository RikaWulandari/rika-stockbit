#!/bin/bash
# rika-stockbit | push to GitHub
# Usage: ./scripts/push_to_github.sh <github-username>

set -e
USERNAME="${1}"
REPO="rika-stockbit"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

[ -z "$USERNAME" ] && { echo "Usage: $0 <github-username>"; exit 1; }

REMOTE="https://github.com/${USERNAME}/${REPO}.git"

echo ""
echo "Pushing to: $REMOTE"
cd "$ROOT"

[ ! -d ".git" ] && { git init; git branch -M main; }

git remote get-url origin &>/dev/null \
    && git remote set-url origin "$REMOTE" \
    || git remote add origin "$REMOTE"

git add .
git commit -m "feat: rika-stockbit QA automation — Android + Web + API" 2>/dev/null \
    || echo "Nothing new to commit."

git push -u origin main

echo ""
echo "Done → https://github.com/${USERNAME}/${REPO}"
