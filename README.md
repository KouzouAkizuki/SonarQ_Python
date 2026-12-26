# SonarQ_Python — Analizador estático de seguridad y deuda técnica para Python

Analizador estático para Python inspirado en SonarQube: parsea un archivo `.py`
con ANTLR 4 (gramática de Python 3.13), aplica **32 reglas** en 7 categorías y
reporta vulnerabilidades de seguridad y problemas de calidad con severidad,
ubicación y deuda técnica estimada — sin ejecutar el código.

## Documentación

| Documento | Contenido |
|-----------|-----------|
| [docs/reglas.md](docs/reglas.md) | Catálogo completo de las 32 reglas (clase, severidad, detecta, no reporta) |
| [docs/arquitectura.md](docs/arquitectura.md) | Pipeline de análisis, modelo `Issue`/`Severity` y exit codes |
| [docs/contribucion.md](docs/contribucion.md) | Cómo añadir una regla nueva |
| [docs/testing.md](docs/testing.md) | Suite de pruebas, fixtures y umbral de cobertura JaCoCo |
| [CHANGELOG.md](CHANGELOG.md) | Historial de cambios |

## Prerrequisitos

- **Java JDK 17 o superior**
- **Apache Maven 3.8 o superior**
- **Python 3.x** (solo para ejecutar los archivos de prueba)

> No se necesita instalar ANTLR por separado: el parser se genera durante el
> build de Maven y las dependencias (ANTLR 4.13.1, JUnit 5) se descargan de
> Maven Central.

## Build

```powershell
mvn clean package
```

Ejecuta en orden: generación del parser ANTLR desde `grammar/*.g4`,
compilación de `src/` + fuentes generadas, pruebas JUnit 5 y empaquetado del
jar (`target/sonarq-python-1.0.0.jar`).

## Ejecutar las pruebas

```powershell
mvn test          # solo la suite
mvn clean verify  # suite + piso de cobertura JaCoCo (falla si la cobertura baja)
```

Para un análisis manual sobre un fixture:

```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test01.py"
```

## Uso del CLI

```powershell
java -cp target/classes Main <archivo.py>
```

| Exit code | Significado |
|-----------|-------------|
| `0` | Sin incidencias CRITICAL/HIGH (o archivo con errores de sintaxis) |
| `1` | Hay al menos una issue CRITICAL o HIGH |
| `2` | Argumentos incorrectos o archivo ilegible |

Ejemplo de salida:

```
──────────────────────────────────────────────────────────────────────
  [CRITICAL] HardcodedCredentials      linea 8:0 - Credencial hardcodeada en 'DB_PASSWORD' [1h]
  [CRITICAL] SQLInjectionConcat        linea 19:4 - Consulta SQL construida dinamicamente [1h]
──────────────────────────────────────────────────────────────────────
  Total: 2  |  CRITICAL: 2
  Deuda técnica total: 2h
──────────────────────────────────────────────────────────────────────
```

## Estructura del repositorio

```
SonarQ_Python/
├── pom.xml          # Build Maven (parser, pruebas, JaCoCo)
├── grammar/         # Gramática ANTLR de Python
├── src/             # Código fuente Java (32 reglas + CLI)
├── src/test/java/   # Pruebas JUnit 5
├── input/           # Fixtures Test01.py–Test54.py
├── test/            # Pares vulnerable/seguro por regla
├── docs/            # Documentación extendida (ver índice)
└── target/          # Generado por Maven (no se versiona)
```

## Solución de problemas

- **`mvn` no se reconoce:** instalar Maven 3.8+ y verificar con `mvn -version`.
- **`ClassNotFoundException` / `NoClassDefFoundError: PythonParser`:** ejecutar
  `mvn clean package` para regenerar el parser y compilar.
- **Las pruebas fallan:** verificar JDK 17+ (`mvn -version`) y ejecutar
  `mvn clean test`; si persiste, `mvn dependency:purge-local-repository`.
- **Caracteres extraños en la salida (UTF-8):**
  `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8` y `chcp 65001`.

## Notas

- Proyecto **académico** de demostración de análisis estático; no reemplaza a
  Bandit, SonarQube ni Semgrep.
- Los archivos de [`input/`](input/) contienen **vulnerabilidades intencionales**
  con fines educativos: no usar en producción.
- Limitaciones: análisis estático básico, posibles falsos positivos, no analiza
  dependencias externas.
- **Licencia:** AGPL-3.0 (ver [LICENSE](LICENSE)).