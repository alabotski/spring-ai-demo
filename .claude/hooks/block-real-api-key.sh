#!/usr/bin/env bash
# PreToolUse hook (Write|Edit): blocks writing anything that looks like a real API key.
# Allowed: empty values, dummy/placeholder, references to environment variables (${VAR}, $VAR, <...>).
# Keep real keys only in the local secret.env (it is gitignored).
set -uo pipefail

input=$(cat)
content=$(printf '%s' "$input" | jq -r '[(.tool_input.content // ""), (.tool_input.new_string // "")] | join("\n")')

# Fragments like NAME_API_KEY=<value> or NAME_TOKEN=<value> (also with a colon separator)
matches=$(printf '%s\n' "$content" | grep -oE '[A-Za-z_]*(API_KEY|APIKEY|TOKEN|SECRET|PASSWORD)[A-Za-z_]*[[:space:]]*[=:][[:space:]]*[^[:space:]]+' || true)

[ -z "$matches" ] && exit 0

while IFS= read -r m; do
  [ -z "$m" ] && continue
  value=${m#*=}
  value=${value#:}
  value=$(printf '%s' "$value" | sed -E "s/^[[:space:]]+//; s/^[\"']//; s/[\"'].*$//")

  case "$value" in
    ''|'${'*|'$'*|'<'*|test*|dummy*|placeholder*|changeme*|example*|sample*|none|todo|xxx*|your*|'***')
      continue
      ;;
  esac

  cat >&2 <<'EOF'
Refused: this looks like writing a real API key to a file.
Keep real keys only in the local secret.env (it is gitignored) and never commit them.
If this is really a dummy value — add it to the allowlist in .claude/hooks/block-real-api-key.sh.
EOF
  exit 2
done <<< "$matches"

exit 0