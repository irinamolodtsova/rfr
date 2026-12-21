#!/bin/bash
root="${CLAUDE_PROJECT_DIR:-$(pwd)}"
file=$(jq -r '.tool_input.file_path // .tool_response.filePath // empty')
[[ "$file" == "$root"/*.java ]] || exit 0
dir=$(dirname "$file")
while [[ "$dir" != "$root" && "$dir" == "$root"/* && ! -f "$dir/build.gradle" && ! -f "$dir/build.gradle.kts" ]]; do
  dir=$(dirname "$dir")
done
[[ "$dir" == "$root"/* ]] || exit 0
project=":${dir#"$root"/}"
project="${project//\//:}"
if output=$(cd "$root" && ./gradlew "$project:testClasses" -q --console=plain 2>&1); then
  jq -n --arg p "$project" '{hookSpecificOutput: {hookEventName: "PostToolUse", additionalContext: ("Compilation of " + $p + " passed")}}'
else
  { echo "Compilation of $project failed after editing $file:"; echo "$output" | tail -n 80; } >&2
  exit 2
fi
