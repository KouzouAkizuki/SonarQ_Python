#!/usr/bin/env bash
# Compilacion multiplataforma del analizador SonarQ_Python.
# Uso:
#   ./build.sh        -> compila con Maven (ruta preferida)
#   ./build.sh javac  -> fallback: compila con javac usando el parser generado por Maven
set -euo pipefail
cd "$(dirname "$0")"

MODE="${1:-maven}"

if [[ "$MODE" == "javac" ]]; then
  if [[ ! -d target/generated-sources/antlr4 ]]; then
    echo "ERROR: falta el parser generado. Ejecuta primero: mvn -q antlr4:antlr4" >&2
    exit 1
  fi
  ANTLR_JAR="$HOME/.m2/repository/org/antlr/antlr4-runtime/4.13.1/antlr4-runtime-4.13.1.jar"
  if [[ ! -f "$ANTLR_JAR" ]]; then
    echo "ERROR: no se encontro antlr4-runtime-4.13.1.jar en el repo local Maven (~/.m2)." >&2
    echo "Ejecuta primero: mvn -q -DskipTests package" >&2
    exit 1
  fi
  mkdir -p out
  javac -encoding UTF-8 -cp "target/generated-sources/antlr4:$ANTLR_JAR" -d out src/*.java grammar/PythonLexerBase.java
  echo "Build OK (javac)"
  exit 0
fi

if command -v mvn >/dev/null 2>&1; then
  mvn -q -DskipTests package
else
  echo "ERROR: Maven no esta disponible. Instala Maven 3.8+ o usa './build.sh javac'." >&2
  exit 1
fi
echo "Build OK (maven)"