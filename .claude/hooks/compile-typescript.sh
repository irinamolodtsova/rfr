#!/bin/bash
root="${CLAUDE_PROJECT_DIR:-$(pwd)}"
file=$(jq -r '.tool_input.file_path // .tool_response.filePath // empty')
case "$file" in
  "$root/rfr-gql-client/"*.ts|"$root/rfr-gql-client/"*.tsx) ;;
  *) exit 0 ;;
esac
if output=$(cd "$root/rfr-gql-client" && npx tsc --noEmit 2>&1); then
  jq -n '{hookSpecificOutput: {hookEventName: "PostToolUse", additionalContext: "TypeScript check passed"}}'
else
  { echo "TypeScript check failed after editing $file:"; echo "$output" | tail -n 80; } >&2
  exit 2
fi
