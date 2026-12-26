# Changelog

Todos los cambios notables de este proyecto se documentan en este archivo.

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto adhiere a [Semantic Versioning](https://semver.org/lang/es/).

## [1.0.0] - 2026-12-26

Primera versión estable del analizador estático de seguridad y deuda técnica para Python.

### Added
- Analizador estático basado en ANTLR 4.13.1 (gramática de Python 3.13) con 32 reglas registradas en `RulesListener`.
- CLI (`Main`): analiza un archivo `.py` y reporta issues con severidad, línea/columna y deuda técnica estimada; códigos de salida 0/1/2.
- Suite de pruebas JUnit 5 (19 tests): golden files, formato de issue, utilidades de seguridad y reglas específicas.
- Build Maven reproducible con generación del parser, cobertura JaCoCo y scripts multiplataforma (`build.sh`, `run_tests.sh`).
- CI multiplataforma (GitHub Actions) con matriz Windows/Linux y JDK 17/21.
- Documentación de contributing (`CONTRIBUTING.md`) y changelog (`CHANGELOG.md`).

### Changed
- Licencia del repositorio alineada a AGPL-3.0 en la documentación (`README.md`).
- README actualizado: fixtures reales (`input/Test01.py`–`Test54.py`), JDK 17+, conteo correcto de reglas (32).
- `SecurityRuleUtil` como fuente única de detección de literales de cadena/bytes.
- `CyclomaticComplexityRule` ya no reporta exceso de parámetros (SRP; vive solo en `LongParameterListRule`).

### Fixed
- `CodeDuplicationRule`: preserva keywords al normalizar (evita falsos positivos).
- `CyclomaticComplexityRule`: cierra la comilla en `label()`.
- `Main`: manejo de errores con código de salida 2 y lectura UTF-8 forzosa.
- `DeepNestingRule` registrado en el orquestador (la regla estaba muerta).