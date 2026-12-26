# Arquitectura del analizador

Documento técnico del pipeline de análisis, el modelo de incidencias y los
códigos de salida del CLI.

## Visión general

```
archivo .py
   │
   ▼
CharStreams (UTF-8)                    ──► Main.run(args, out, err)
   │
   ▼
PythonLexer (ANTLR, grammar/PythonLexer.g4)
   │  CommonTokenStream (tokens visibles + canal oculto: comentarios)
   ▼
PythonParser (ANTLR, grammar/PythonParser.g4)
   │  ParseTree (regla inicial: file_input)
   ▼
RulesListener.analyze(tree, tokens)
   │  Por cada regla de RuleFactory.create():
   │    - si implementa TokenAwareRule → setTokenStream(tokens)
   │    - ParseTreeWalker.DEFAULT.walk(regla, tree)
   ▼
List<Issue> (ordenada por severidad y línea)
   │
   ▼
RulesListener.report(out) ──► exit code 0 / 1
```

## Componentes

### `Main` (`src/Main.java`)

Punto de entrada del CLI. Extrae la lógica a un método testeable
`run(String[] args, PrintStream out, PrintStream err)` que devuelve el código
de salida; `main()` solo hace `System.exit(run(args))`.

Flujo y errores:

1. Valida que reciba **exactamente un** argumento (ruta del archivo). Si no →
   exit `2`.
2. Lee el archivo como UTF-8 (`CharStreams.fromPath`). Si falla la lectura →
   exit `2`.
3. Ejecuta lexer y parser con `BaseErrorListener` propios: los errores léxicos
   y sintácticos se imprimen en `err` y no propagan excepción.
4. Si hay error sintáctico → termina con exit `0` (no analiza).
5. Si el parseo es correcto → construye `RulesListener`, ejecuta `analyze()` y
   delega el reporte y el exit code a `report()`.

### `RuleFactory` (`src/RuleFactory.java`)

Única fuente de verdad del catálogo: `create()` devuelve la lista de las 32
instancias de `AnalysisRule`. Ni `RulesListener` ni los tests mantienen listas
duplicadas (ver [contribucion.md](contribucion.md) para añadir una regla).

### `RulesListener` (`src/RulesListener.java`)

Orquestador. No es un listener de un solo nodo: recorre el árbol **una vez por
regla** con `ParseTreeWalker.DEFAULT.walk(r, tree)`. Antes del recorrido
inyecta el `CommonTokenStream` en las reglas que implementan `TokenAwareRule`.

`report()` imprime el reporte (separador `─`, una línea por issue, conteo por
severidad y deuda técnica total) y devuelve el exit code:

- `1` si existe al menos una issue con severidad **CRITICAL o HIGH**
  (`ordinal() < MEDIUM.ordinal()`).
- `0` en caso contrario (incluido el caso "sin incidencias").

### `AnalysisRule` (`src/AnalysisRule.java`)

Clase base abstracta de toda regla. Extiende `PythonParserBaseListener`
(hereda los `enter*`/`exit*` del parser ANTLR) y aporta:

- `List<Issue> issues` acumulado por la regla (`getIssues()`).
- `flag(Severity, line, col, message)` para reportar incidencias.
- `name()` abstracto: identificador de la regla en el reporte.
- Helpers compartidos: `isStringLit()` (delega en `SecurityRuleUtil`),
  `hasDescendant()`, `hasPlusConcat()`.

### `TokenAwareRule` (`src/TokenAwareRule.java`)

Interfaz de capacidad con un único método `setTokenStream(CommonTokenStream)`.
La implementan reglas que necesitan el canal oculto de tokens (comentarios),
p. ej. `TodoCommentsRule`. No es una regla contada en el catálogo de 32.

### `SecurityRuleUtil` (`src/SecurityRuleUtil.java`)

Fuente única de detección de literales de cadena/bytes, usada por las reglas
que necesitan distinguir strings de identificadores.

## Modelo de datos

### `Severity` (`src/Severity.java`)

```java
public enum Severity { CRITICAL, HIGH, MEDIUM, LOW, INFO }
```

El orden del enum importa: el exit code usa `ordinal() < MEDIUM.ordinal()`
(CRITICAL y HIGH cuentan como bloqueantes).

### `Issue` (`src/Issue.java`)

`record Issue(Severity severity, String rule, int line, int col, String message)`

- `getEstimatedMinutes()`: deuda técnica estimada por severidad
  (CRITICAL 60 min, HIGH 30, MEDIUM 15, LOW 5, INFO 2).
- `formatMinutesToTime()`: formato SonarQube (`Xd Yh Zmin`, día laboral de 8 h).
- `toString()`: `[SEVERIDAD] Regla  linea L:C - mensaje [tiempo]`.

## Códigos de salida

| Código | Significado |
|--------|-------------|
| `0` | Análisis correcto sin issues CRITICAL/HIGH (o archivo con errores de sintaxis: no se analiza) |
| `1` | Hay al menos una issue CRITICAL o HIGH |
| `2` | Número de argumentos incorrecto o archivo ilegible |

## Referencias cruzadas

- Catálogo completo de reglas: [reglas.md](reglas.md)
- Reglas de deuda técnica en detalle: [reglas-deuda-tecnica.md](reglas-deuda-tecnica.md)
- Cómo añadir una regla: [contribucion.md](contribucion.md)
- Cómo ejecutar la suite y la cobertura: [testing.md](testing.md)