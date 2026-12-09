#!/usr/bin/env bash
# PreToolUse hook (Write|Edit): блокирует запись на что-то похожее на реальный API-ключ.
# Разрешены: пустые значения, dummy/placeholder, ссылки на переменные окружения (${VAR}, $VAR, <...>).
# Реальные ключи держите только в локальном secret.env (в .gitignore).
set -uo pipefail

input=$(cat)
content=$(printf '%s' "$input" | jq -r '[(.tool_input.content // ""), (.tool_input.new_string // "")] | join("\n")')

# Фрагменты вида NAME_API_KEY=value / NAME_TOKEN: value и т.п.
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
Отказано: похоже на запись реального API-ключа в файл.
Держите реальные ключи только в локальном secret.env (он в .gitignore) и никогда не коммитьте их.
Если это действительно dummy-значение — добавьте его в allowlist в .claude/hooks/block-real-api-key.sh.
EOF
  exit 2
done <<< "$matches"

exit 0