# Guía de pruebas

Cómo ejecutar la suite, qué fixtures existen y qué exige el build.

## Comandos

| Comando | Qué hace |
|---------|----------|
| `mvn test` | Compila y ejecuta la suite JUnit 5 |
| `mvn clean verify` | Build completo: parser ANTLR + compilación + tests + **JaCoCo con `check`** (piso de cobertura) |
| `mvn clean package` | Build + empaquetado del jar (ejecuta tests) |

Ejecutar un análisis manual sobre un fixture:

```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test01.py"
```

## Estado actual de la suite

La suite vive en `src/test/java/` y se apoya en el helper `Analyzer`:

- `Analyzer.runSource(codigo)` — analiza código Python en memoria.
- `Analyzer.run(archivo)` — analiza un archivo desde disco.

Clases de test:

| Clase | Qué cubre |
|-------|-----------|
| `GoldenFileTest` | Golden tests por regla: fixtures `test/*_Vulnerable.py` reportan y `test/*_Secure.py` no reportan |
| `InputGoldenTableTest` | Tabla golden parametrizada: fixture `input/TestNN.py` → conjunto esperado de reglas |
| `QualityRulesThresholdTest` | Frontera exacta de umbrales: LongMethod (50/51/100/101), DeepNesting (4/5/6/7), LongParameterList (5/6/7), CyclomaticComplexity (10/11/21) |
| `TaintRulesNegativeTest` | Casos negativos de reglas con seguimiento simple (SQL parametrizado, pickle interno, `yaml.safe_load`, cookies seguras) |
| `CodeDuplicationRuleTest` | Regresión: keywords preservadas al normalizar |
| `CyclomaticComplexityRuleTest` | Regresión: `label()` con comilla cerrada |
| `DeepNestingRuleTest` | Humo: la regla está registrada y viva |
| `MainExitCodeTest` | Contrato CLI: exit codes 0/1/2 |
| `DeadCodeRuleTest`, `DangerousFileDeleteRuleTest` | Tests específicos por regla |
| `IssueFormatTest` | Formato de `Issue` y cálculo de deuda técnica |
| `SecurityRuleUtilTest` | Utilidades compartidas de detección de literales |

## Fixtures

- **`input/Test01.py`–`Test54.py`**: 54 fixtures de demostración y regresión
  (credenciales, SQL, YAML, cookies, criptografía, red/TLS, archivos, deuda
  técnica, casos seguros). El mapeo fixture → reglas está en
  [reglas.md](reglas.md) y se valida automáticamente en
  `InputGoldenTableTest`.
- **`test/Test_<Regla>_Vulnerable.py` / `_Secure.py`**: pares por regla usados
  por los golden tests.

## Cobertura JaCoCo (piso exigible)

El `pom.xml` configura `jacoco:check` en la fase `verify` con esta regla:

| Elemento | Contador | Mínimo |
|----------|----------|--------|
| `BUNDLE` | `LINE` (covered ratio) | **0.46** |

`mvn verify` **falla** si la cobertura de líneas cae por debajo del umbral. El
reporte HTML se genera en `target/site/jacoco/index.html`.

> El umbral es un piso, no un objetivo: la política es que no baje, no
> premiar. Si la cobertura sube de forma sostenida, se puede revisar el
> mínimo al primer entero por debajo del valor real.

## Política de pruebas

1. **Nunca** deshabilitar (`@Disabled`) un test existente para "arreglar" un
   cambio.
2. Todo bug corregido lleva su test de regresión.
3. Todo umbral de regla de calidad lleva test de frontera (dentro y fuera).
4. El CI (`.github/workflows/ci.yml`) ejecuta `mvn -B -ntp verify` en matriz
   ubuntu/windows × JDK 17/21: cualquier test rojo o cobertura por debajo del
   piso bloquea el PR.

## Solución de problemas frecuentes

- **`mvn` no se reconoce:** instalar Maven 3.8+ (`mvn -version`).
- **Caracteres extraños en la salida:** configurar UTF-8 en la consola
  (`chcp 65001` / `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8`).
- **Warnings de JaCoCo instrumentando clases del JDK** (`Unsupported class
  file major version`): ruido conocido del agente en Windows; no afecta los
  resultados de la suite.
- **Build falla por cobertura:** revisar el reporte
  `target/site/jacoco/index.html` e identificar qué clase perdió cobertura.