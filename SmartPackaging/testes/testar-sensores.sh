#!/usr/bin/env bash
# Executar com: bash testar-sensores.sh
# Requer curl. Os POSTs validos criam novas leituras e alertas.
set -u
BASE="${BASE:-http://localhost:8080/SmartPackaging/api/v1}"
body=$(mktemp) || exit 1
trap 'rm -f "$body"' EXIT
pass=0
fail=0

# Verifica o codigo HTTP e, quando indicado, campos do corpo JSON.
test_api() {
    local title="$1" expected="$2" method="$3" path="$4" data="${5:-}" checks="${6:-}"
    local actual rc=0
    printf '\n--- %s (esperado HTTP %s) ---\n' "$title" "$expected"
    if [[ "$method" == POST ]]; then
        actual=$(curl -sS --max-time 20 -o "$body" -w '%{http_code}' -X POST "$BASE$path" \
            -H 'Content-Type: application/json' -d "$data") || rc=$?
    else
        actual=$(curl -sS --max-time 20 -o "$body" -w '%{http_code}' "$BASE$path") || rc=$?
    fi
    cat "$body"; printf '\nHTTP %s\n' "$actual"
    if [[ "$rc" != 0 || "$actual" != "$expected" ]]; then
        printf 'FALHOU: esperado %s\n' "$expected"; ((fail+=1)); return
    fi
    if [[ -n "$checks" ]]; then
        if command -v python3 >/dev/null 2>&1; then
            if ! python3 - "$body" "$checks" <<'PY'
import json, sys
try:
    with open(sys.argv[1]) as f:
        body = json.load(f)
    for key, expected in json.loads(sys.argv[2]).items():
        actual = body.get(key)
        if expected == '__present__':
            assert actual is not None, f'{key}: valor em falta'
        else:
            assert actual == expected, f'{key}: esperado {expected!r}, recebido {actual!r}'
except (ValueError, AssertionError, AttributeError) as e:
    print('FALHOU JSON:', e)
    sys.exit(1)
PY
            then ((fail+=1)); return; fi
        else
            printf 'Aviso: python3 ausente; apenas HTTP verificado.\n'
        fi
    fi
    printf 'OK\n'; ((pass+=1))
}

test_api 'EP05 sensor existente' 200 GET '/sensors/TEMP-001' '' '{"id":"TEMP-001","type":"TEMPERATURE","status":"ACTIVE","packageId":9101}'
# Sem dados iniciais ou com erro no esquema, nao executar POSTs.
if ((fail > 0)); then printf '\nCorrige primeiro o EP05 / dados iniciais.\n'; exit 1; fi
test_api 'EP05 sensor inexistente' 404 GET '/sensors/INEXISTENTE'
test_api 'EP06 temperatura' 201 POST '/sensors/TEMP-001/readings' '{"numericValue":-18.4}' '{"status":"RECORDED","alertGenerated":false,"readingId":"__present__","alertId":null}'
test_api 'EP06 pressao' 201 POST '/sensors/PRES-001/readings' '{"numericValue":1012.6}' '{"status":"RECORDED","alertGenerated":false}'
test_api 'EP06 GPS valido' 201 POST '/sensors/GPS-001/readings' '{"latitude":41.6894,"longitude":-6.6603}' '{"status":"RECORDED","alertGenerated":false}'
test_api 'EP06 GPS invalido' 422 POST '/sensors/GPS-001/readings' '{"latitude":91,"longitude":-6.6603}'
test_api 'EP06 campos incompativeis' 422 POST '/sensors/TEMP-001/readings' '{"latitude":41,"longitude":-6}'
test_api 'EP06 campos em falta' 422 POST '/sensors/TEMP-001/readings' '{}'
test_api 'EP06 aceleracao abaixo do limiar' 201 POST '/sensors/ACC-001/readings' '{"numericValue":2.0}' '{"status":"RECORDED","alertGenerated":false,"alertId":null}'
test_api 'EP06 aceleracao igual ao limiar' 201 POST '/sensors/ACC-001/readings' '{"numericValue":3.0}' '{"status":"RECORDED","alertGenerated":false,"alertId":null}'
test_api 'EP06 impacto acima do limiar' 201 POST '/sensors/ACC-001/readings' '{"numericValue":5.0}' '{"status":"RECORDED","alertGenerated":true,"alertId":"__present__"}'
test_api 'EP06 sensor inativo' 200 POST '/sensors/TEMP-002/readings' '{"numericValue":20}' '{"status":"IGNORED","reason":"SENSOR_INACTIVE","readingId":null,"alertGenerated":false}'
test_api 'EP06 volume entregue' 200 POST '/sensors/TEMP-003/readings' '{"numericValue":20}' '{"status":"IGNORED","reason":"PACKAGE_DELIVERED","readingId":null,"alertGenerated":false}'
test_api 'EP06 sensor inexistente' 404 POST '/sensors/INEXISTENTE/readings' '{"numericValue":20}'
test_api 'EP05 ultima leitura' 200 GET '/sensors/ACC-001' '' '{"lastReading":"__present__"}'
test_api 'EP07 historico normal' 200 GET '/sensors/ACC-001/readings' '' '{"page":0,"size":20}'
test_api 'EP07 primeira pagina' 200 GET '/sensors/ACC-001/readings?page=0&size=2' '' '{"page":0,"size":2}'
test_api 'EP07 segunda pagina' 200 GET '/sensors/ACC-001/readings?page=1&size=2' '' '{"page":1,"size":2}'
test_api 'EP07 pagina invalida' 400 GET '/sensors/ACC-001/readings?page=-1&size=20'
test_api 'EP07 size invalido' 400 GET '/sensors/ACC-001/readings?page=0&size=101'
test_api 'EP07 filtro temporal' 200 GET '/sensors/ACC-001/readings?from=2020-01-01T00:00:00Z&to=2099-12-31T23:59:59Z'
test_api 'EP07 intervalo invertido' 400 GET '/sensors/ACC-001/readings?from=2099-01-01T00:00:00Z&to=2020-01-01T00:00:00Z'
test_api 'EP07 data invalida' 400 GET '/sensors/ACC-001/readings?from=abc'
test_api 'EP07 sensor inexistente' 404 GET '/sensors/INEXISTENTE/readings'
test_api 'EP07 ignoradas nao persistidas (inativo)' 200 GET '/sensors/TEMP-002/readings' '' '{"total":0,"readings":[]}'
test_api 'EP07 ignoradas nao persistidas (entregue)' 200 GET '/sensors/TEMP-003/readings' '' '{"total":0,"readings":[]}'
printf '\n=== Resultado: %d OK, %d falharam ===\n' "$pass" "$fail"
((fail == 0))
