#!/usr/bin/env bash
# Ejecucion multiplataforma del analizador sobre los fixtures.
# Uso:
#   ./run_tests.sh              -> mvn test (suite JUnit 5; ruta preferida)
#   ./run_tests.sh fixtures     -> analyze input/*.py (smoke manual, requiere compilacion previa)
set -euo pipefail
cd "$(dirname "$0")"

MODE="${1:-mvn}"

if [[ "$MODE" == "fixtures" ]]; then
  if [[ -d target/classes ]]; then
    CP="target/classes:$HOME/.m2/repository/org/antlr/antlr4-runtime/4.13.1/antlr4-runtime-4.13.1.jar"
  elif [[ -d out ]]; then
    CP="out:$HOME/.m2/repository/org/antlr/antlr4-runtime/4.13.1/antlr4-runtime-4.13.1.jar"
  else
    echo "ERROR: no hay clases compiladas. Ejecuta primero: ./build.sh" >&2
    exit 1
  fi
  for f in input/*.py; do
    echo "=== Analizando: $f ==="
    java -cp "$CP" Main "$f" || true
  done
  exit 0
fi

if command -v mvn >/dev/null 2>&1; then
  mvn test
else
  echo "ERROR: Maven no esta disponible. Instala Maven 3.8+." >&2
  exit 1
fi