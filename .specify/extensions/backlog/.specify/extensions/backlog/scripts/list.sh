#!/usr/bin/env bash
# spec-kit-backlog: list all items in specs/backlog/
set -euo pipefail

BACKLOG_DIR="specs/backlog"

if [ ! -d "$BACKLOG_DIR" ]; then
  echo "📭 Your backlog is empty."
  echo ""
  echo "Add an item with: /speckit.backlog.add {name}"
  exit 0
fi

# Collect .md files (exclude rejected/ subdir)
shopt -s nullglob
files=("$BACKLOG_DIR"/*.md)
shopt -u nullglob

if [ ${#files[@]} -eq 0 ]; then
  echo "📭 Your backlog is empty."
  echo ""
  echo "Add an item with: /speckit.backlog.add {name}"
  exit 0
fi

# Map priority label to sort key: high=1, medium=2, low=3, empty=2 (treats unset as medium)
priority_key() {
  case "$1" in
    high)   echo "1" ;;
    low)    echo "3" ;;
    *)      echo "2" ;;
  esac
}

# Build sort key: "{priority_key} {date} {file}"
IFS=$'\n' sorted_files=($(
  for file in "${files[@]}"; do
    date_val=$(grep -m1 "\*\*Created:\*\*" "$file" 2>/dev/null | sed 's/.*\*\*Created:\*\* *//' | tr -d '\r' || echo "0000-00-00")
    priority_val=$(grep -m1 "^\*\*Priority:\*\*\|^> \*\*Priority:\*\*" "$file" 2>/dev/null | sed 's/.*\*\*Priority:\*\* *//' | tr -d '\r' | tr '[:upper:]' '[:lower:]' || echo "")
    pkey=$(priority_key "${priority_val:-}")
    echo "${pkey} ${date_val:-0000-00-00} $file"
  done | sort | awk '{print $3}'
))
unset IFS

count=${#sorted_files[@]}
echo "📋 Spec Backlog — $count item(s)"
echo "─────────────────────────────────────────────"

for file in "${sorted_files[@]}"; do
  slug=$(basename "$file" .md)
  title=$(grep -m1 "^# " "$file" 2>/dev/null | sed 's/^# //' | tr -d '\r' || echo "$slug")
  created=$(grep -m1 "\*\*Created:\*\*" "$file" 2>/dev/null | sed 's/.*\*\*Created:\*\* *//' | tr -d '\r' || echo "unknown")
  priority=$(grep -m1 "^\*\*Priority:\*\*\|^> \*\*Priority:\*\*" "$file" 2>/dev/null | sed 's/.*\*\*Priority:\*\* *//' | tr -d '\r' || echo "")
  overview=$(awk '/^## Overview/{found=1; next} found && /^## /{exit} found && /^<!--/{next} found && /^[[:space:]]*$/{next} found{gsub(/^[[:space:]]+|[[:space:]]+$/, ""); print; exit}' "$file" 2>/dev/null || echo "")

  echo ""
  echo "  $slug"
  echo "  Title:    ${title:-$slug}"
  echo "  Created:  ${created:-unknown}"
  echo "  Priority: ${priority:-medium}"
  echo "  Overview: ${overview:-(no overview yet)}"
done

echo ""
echo "─────────────────────────────────────────────"
echo "To promote an item: /speckit.backlog.promote {slug}"
echo "To add a new item:  /speckit.backlog.add {name}"
