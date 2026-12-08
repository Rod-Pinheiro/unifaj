#!/usr/bin/env bash
# Questão 4 - demonstração da interface REST de Projeto com curl.
# Uso: ./demonstracao-curl.sh [URL_BASE]
set -euo pipefail

BASE="${1:-${BASE:-http://localhost:8080}}"
TMP="$(mktemp)"
trap 'rm -f "$TMP"' EXIT

titulo() {
  printf '\n===== %s =====\n' "$1"
}

titulo "1) GET $BASE/projeto  (listar todos)"
curl -sS "$BASE/projeto" | jq .

titulo "2) POST $BASE/projeto  (incluir como NAO_INICIADO)"
cat >"$TMP" <<'JSON'
{
  "nome": "Sistema de RH",
  "gp": { "id": 1 },
  "gf": { "id": 2 },
  "dataInicio": "2026-07-01",
  "estado": "NAO_INICIADO"
}
JSON
cat "$TMP"
printf '\n'
RESPOSTA="$(curl -sS -X POST "$BASE/projeto" \
  -H 'Content-Type: application/json' \
  --data-binary @"$TMP")"
printf '%s\n' "$RESPOSTA" | jq .
ID="$(printf '%s' "$RESPOSTA" | jq -r '.id')"
printf 'HTTP 201 Created - id gerado: %s\n' "$ID"

titulo "3) GET $BASE/projeto/$ID  (obter o projeto incluído)"
curl -sS "$BASE/projeto/$ID" | jq .

titulo "4) PUT $BASE/projeto/$ID  (alterar nome, GP/GF e estado para ATIVO)"
cat >"$TMP" <<'JSON'
{
  "nome": "Sistema de RH (v2)",
  "gp": { "id": 2 },
  "gf": { "id": 1 },
  "dataInicio": "2026-07-05",
  "estado": "ATIVO"
}
JSON
cat "$TMP"
printf '\n'
curl -sS -X PUT "$BASE/projeto/$ID" \
  -H 'Content-Type: application/json' \
  --data-binary @"$TMP" | jq .

titulo "5) PATCH $BASE/projeto/$ID/estado  (finalizar o projeto)"
printf '%s\n' '{ "estado": "FINALIZADO" }'
curl -sS -X PATCH "$BASE/projeto/$ID/estado" \
  -H 'Content-Type: application/json' \
  -d '{ "estado": "FINALIZADO" }' | jq .

titulo "6) DELETE $BASE/projeto/$ID  (excluir)"
curl -sS -o /dev/null -w 'HTTP %{http_code}\n' -X DELETE "$BASE/projeto/$ID"

titulo "7) GET $BASE/projeto/$ID  (confirmar que foi excluído: 404)"
STATUS="$(curl -sS -o "$TMP" -w '%{http_code}' "$BASE/projeto/$ID")"
jq . "$TMP"
printf 'HTTP %s\n' "$STATUS"

titulo "8) POST inválido (sem nome/GP/GF) -> 400"
STATUS="$(curl -sS -o "$TMP" -w '%{http_code}' -X POST "$BASE/projeto" \
  -H 'Content-Type: application/json' \
  -d '{ "nome": "", "dataInicio": "2026-07-01" }')"
jq . "$TMP"
printf 'HTTP %s\n' "$STATUS"

titulo "9) GET $BASE/gerente-funcional  (segundo agregado com DAO)"
curl -sS "$BASE/gerente-funcional" | jq .

titulo "10) GET $BASE/projeto  (lista final)"
curl -sS "$BASE/projeto" | jq .
