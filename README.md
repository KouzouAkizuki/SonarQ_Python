# SonarQ_Python - Analizador de Seguridad para Python

## Tabla de Contenido

1. [Descripción](#descripción)
2. [Prerrequisitos](#prerrequisitos)
   - [Software Requerido](#software-requerido)
   - [Librerías Python](#librerías-python-para-archivos-de-prueba)
   - [Estructura de Directorios](#estructura-de-directorios)
3. [Compilación](#compilación)
   - [Requisito: Maven](#requisito-maven)
   - [Compilar y Empaquetar](#compilar-y-empaquetar)
   - [Ejecutar Pruebas](#ejecutar-pruebas)
4. [Uso](#uso)
   - [Comando Básico](#comando-básico)
   - [Ejemplos de Uso](#ejemplos-de-uso)
5. [Archivos de Prueba Incluidos](#archivos-de-prueba-incluidos)
   - [Archivos de Demostración Simple](#archivos-de-demostración-simple)
   - [Archivos de Presentación Completos](#archivos-de-presentación-completos)
6. [Reglas de Seguridad Detectadas](#reglas-de-seguridad-detectadas)
   - [1. SQL Injection via String Concatenation](#1-sql-injection-via-string-concatenation)
   - [2. Insecure YAML Load](#2-insecure-yaml-load)
   - [3. Weak Hash Algorithm](#3-weak-hash-algorithm)
   - [4. Insecure Random for Secrets](#4-insecure-random-for-secrets)
   - [5. Weak Cryptography Mode](#5-weak-cryptography-mode)
7. [Solución de Problemas](#solución-de-problemas)
8. [Notas Importantes](#notas-importantes)
   - [Propósito Académico](#propósito-académico)
   - [Archivos de Prueba](#archivos-de-prueba)
   - [Limitaciones](#limitaciones)
   - [Recomendaciones](#recomendaciones)
9. [Ejemplos de Entrada y Salida](#ejemplos-de-entrada-y-salida)
10. [Contacto y Contribuciones](#contacto-y-contribuciones)
11. [Referencias](#referencias)

---

## Descripción

Las vulnerabilidades de seguridad y la deuda técnica son dos de las principales causas de fallos en software en producción. Detectarlas manualmente es lento e inconsistente.

Este proyecto implementa un analizador estático para Python inspirado en SonarQube, el cual analiza un archivo .py, recorre su árbol sintáctico con ANTLR4 para parsear código Python 3.13 y aplicar **32 reglas** de análisis organizadas en 7 categorías, y reporta tanto vulnerabilidades de seguridad, como problemas de calidad clasificados por severidad, sin ejecutar el código.


### 🔐 1. Autenticación & Credenciales (4 reglas)
- **HardcodedCredentials** - Credenciales hardcodeadas en código fuente
- **HardcodedCryptoKey** - Claves criptográficas, IVs, nonces hardcodeados
- **BasicAuthOverHttp** - Autenticación o tokens enviados sobre HTTP sin TLS
- **JWTWeakConfiguration** - JWT con verificación deshabilitada o algoritmo 'none'

### 🌐 2. Red & Protocolo (4 reglas)
- **InsecureHttpUsage** - URLs HTTP para transmitir datos sensibles
- **TLSVerificationDisabled** - Verificación TLS/certificados deshabilitada
- **RequestsWithoutTimeout** - Llamadas de red sin timeout explícito
- **InsecureCookieConfig** - Cookies sin HttpOnly, Secure o SameSite

### 💉 3. Inyección & Datos (5 reglas)
- **SQLInjectionConcat** - SQL injection mediante concatenación de strings
- **PathTraversal** - Rutas construidas con entrada externa sin validación
- **OpenRedirect** - Redirecciones construidas con parámetros de usuario
- **InsecureDeserializationPickle** - Deserialización insegura con pickle
- **InsecureYamlLoad** - Carga YAML insegura (load/full_load/unsafe_load)

### 🔒 4. Criptografía (4 reglas)
- **WeakHashAlgorithm** - Algoritmos de hash débiles (MD5, SHA-1)
- **InsecurePasswordHashing** - Contraseñas con hash rápido sin salt
- **WeakCryptographyMode** - Modos criptográficos inseguros (ECB, CBC sin auth)
- **InsecureRandomForSecrets** - Generador no criptográfico para secretos

### 📁 5. Sistema de Archivos (5 reglas)
- **UnsafeFilePermissions** - Permisos de archivo demasiado amplios (777, 666)
- **InsecureTempFileUsage** - Archivos temporales predecibles o inseguros
- **FileOverwriteRisk** - Escritura de archivos con rutas no confiables
- **DangerousFileDelete** - Borrado de archivos con rutas controladas por usuario
- **UnsafeArchiveExtraction** - Extracción de archivos sin validar rutas (Zip Slip)

### 📊 6. Calidad de Código (6 reglas)
- **CyclomaticComplexity** - Complejidad ciclomática excesiva (>10 MEDIUM, >20 HIGH)
- **LongMethod** - Métodos con demasiadas líneas (>50 HIGH, >100 CRITICAL)
- **LongParameterList** - Funciones con demasiados parámetros (>5 LOW, >7 MEDIUM)
- **DeepNesting** - Anidamiento excesivo de bloques (>4 MEDIUM, >6 HIGH)
- **CodeDuplication** - Bloques de código duplicados (≥5 líneas)
- **MagicNumbers** - Números literales sin constantes nombradas

### 🧹 7. Mantenibilidad (4 reglas)
- **GlobalVariable** - Uso de variables globales o nonlocal
- **UnusedImports** - Imports que no se usan en el código
- **DeadCode** - Código que nunca se ejecuta (after return, if False)
- **TodoComments** - Comentarios TODO/FIXME/HACK/XXX/BUG

**Total: 32 reglas** (22 seguridad + 6 calidad + 3 soporte + 1 comentarios)

---

## Prerrequisitos

### Software Requerido
- **Java JDK 17 o superior** (probado con JDK 25)
- **Apache Maven 3.8 o superior**
- **Python 3.x** (para ejecutar los archivos de prueba)

> **Nota:** No se necesita instalar ANTLR por separado. El parser se genera
> automáticamente durante el build de Maven (`antlr4-maven-plugin`) y las
> dependencias (ANTLR 4.13.1 y JUnit 5) se descargan del repositorio Maven Central.

### Librerías Python (para archivos de prueba)
```bash
pip install pyyaml pycryptodome
```

### Estructura de Directorios
```
SonarQ_Python/
├── pom.xml                     # Build Maven (dependencias, parser, pruebas)
├── grammar/                    # Gramática ANTLR de Python
│   ├── PythonLexer.g4
│   ├── PythonParser.g4
│   └── PythonLexerBase.java    # Superclase del lexer (MIT, R. Einhorn)
├── src/                        # Código fuente Java (32 reglas)
│   ├── Main.java               # Punto de entrada
│   ├── RulesListener.java      # Orquestador de reglas
│   ├── AnalysisRule.java       # Clase base para reglas
│   ├── Issue.java              # Modelo de incidencia
│   ├── Severity.java           # Niveles de severidad
│   ├── SecurityRuleUtil.java   # Utilidades compartidas
│   │
│   ├── # Reglas de Seguridad (22 reglas; DeepNestingRule se cuenta en Calidad)
│   ├── SQLInjectionConcatRule.java
│   ├── InsecureYamlLoadRule.java
│   ├── WeakHashAlgorithmRule.java
│   ├── InsecureRandomForSecretsRule.java
│   ├── WeakCryptographyModeRule.java
│   ├── HardcodedCredentialsRule.java
│   ├── HardcodedCryptoKeyRule.java
│   ├── InsecureDeserializationPickleRule.java
│   ├── InsecurePasswordHashingRule.java
│   ├── InsecureCookieConfigRule.java
│   ├── JWTWeakConfigurationRule.java
│   ├── TLSVerificationDisabledRule.java
│   ├── InsecureHttpUsageRule.java
│   ├── BasicAuthOverHttpRule.java
│   ├── RequestsWithoutTimeoutRule.java
│   ├── OpenRedirectRule.java
│   ├── PathTraversalRule.java
│   ├── FileOverwriteRiskRule.java
│   ├── DangerousFileDeleteRule.java
│   ├── InsecureTempFileUsageRule.java
│   ├── UnsafeArchiveExtractionRule.java
│   ├── UnsafeFilePermissionsRule.java
│   │
│   └── # Reglas de Calidad de Código (6 reglas) + Soporte (3 reglas)
│       ├── CyclomaticComplexityRule.java
│       ├── LongMethodRule.java
│       ├── LongParameterListRule.java
│       ├── DeepNestingRule.java
│       ├── CodeDuplicationRule.java
│       ├── MagicNumbersRule.java
│       ├── GlobalVariableRule.java
│       ├── UnusedImportsRule.java
│       ├── DeadCodeRule.java
│       └── TodoCommentsRule.java
├── input/                      # Archivos Python de prueba (Test01.py ... Test54.py)
├── test/                       # Archivos Python vulnerable/seguro por regla
├── src/test/java/              # Pruebas JUnit 5
│   ├── Analyzer.java           # Helper de análisis en memoria
│   ├── IssueFormatTest.java
│   ├── SecurityRuleUtilTest.java
│   ├── GoldenFileTest.java
│   ├── DeadCodeRuleTest.java
│   └── DangerousFileDeleteRuleTest.java
└── target/                     # Generado por Maven (no se versiona)
```

---

## Compilación

El proyecto usa **Maven** como único sistema de build. Todo (generación del
parser ANTLR, compilación, pruebas y empaquetado) se hace en un solo paso.

### Requisito: Maven
Verifica que Maven esté instalado:
```powershell
mvn -version
```

### Compilar y Empaquetar
```powershell
# Desde el directorio raíz del proyecto (donde está pom.xml)
mvn clean package
```

Esto ejecuta, en orden:
1. `antlr4-maven-plugin` — genera `PythonLexer.java`, `PythonParser.java`,
   visitor y listener desde `grammar/*.g4` hacia `target/generated-sources/antlr4/`
   (copiando antes la superclase `PythonLexerBase.java` del proyecto)
2. `maven-compiler-plugin` — compila `src/` + fuentes generadas
3. `maven-surefire-plugin` — ejecuta las pruebas JUnit 5 de `src/test/java/`
4. `maven-jar-plugin` — genera `target/sonarq-python-1.0.0.jar`

### Ejecutar Pruebas
```powershell
mvn test
```

Salida esperada: **19/19 pruebas verdes** (Tests run: 19, Failures: 0, Errors: 0).

---

## Uso

### Comando Básico
```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test01.py"
```

### Ejemplos de Uso

> **Nota:** los ejemplos usan los fixtures reales del repositorio (`input/Test01.py`–`Test54.py`). Las salidas mostradas corresponden a la ejecución real del analizador; la barra separadora `─` puede renderizarse de forma distinta según la consola (ver [Encoding UTF-8](#encoding-utf-8)).

#### 1. Analizar Código con Vulnerabilidades (fixture con casos de credenciales y SQL injection)
```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test01.py"
```

**Salida Esperada:**
```
──────────────────────────────────────────────────────────────────────
  [CRITICAL] HardcodedCredentials           linea 8:0 - Credencial hardcodeada en 'DB_PASSWORD' [1h]
  [CRITICAL] HardcodedCredentials           linea 9:0 - Credencial hardcodeada en 'API_KEY' [1h]
  [CRITICAL] HardcodedCryptoKey             linea 9:0 - Clave, IV, nonce o salt criptografico hardcodeado en 'API_KEY' [1h]
  [CRITICAL] SQLInjectionConcat             linea 19:4 - Consulta SQL construida por variable 'query' construida dinamicamente antes de ejecutarse [1h]
──────────────────────────────────────────────────────────────────────
  Total: 4  |  CRITICAL: 4
  Deuda técnica total: 4h
──────────────────────────────────────────────────────────────────────
```
Código de salida: **1** (hay issues CRITICAL/HIGH).

#### 2. Analizar Suite de Casos de Credenciales Hardcodeadas
```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test02.py"
```

**Salida Esperada:**
```
  [CRITICAL] HardcodedCredentials           linea 8:0 - Credencial hardcodeada en 'password' [1h]
  [CRITICAL] HardcodedCredentials           linea 12:0 - Credencial hardcodeada en 'API_KEY' [1h]
  [CRITICAL] HardcodedCryptoKey             linea 12:0 - Clave, IV, nonce o salt criptografico hardcodeado en 'API_KEY' [1h]
  [... 18 issues CRITICAL y 2 LOW en total ...]
  Total: 20  |  CRITICAL: 18  LOW: 2
  Deuda técnica total: 2d 2h 10min
```

#### 3. Analizar una Suite de Deuda Técnica (casos múltiples)
```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test53.py"
```

**Salida Esperada (extracto):**
```
  [MEDIUM] DeepNesting                     linea 121:20 - Anidamiento de 5 niveles - considerar simplificar [30min]
  [MEDIUM] LongParameterList               linea 160:0 - Funcion 'funcion_con_demasiados_parametros' con 8 parametros (>5) [30min]
  [... mas issues MEDIUM/LOW de complejidad, duplicacion, etc. ...]
  Total: ...  |  MEDIUM: ...  LOW: ...
  Deuda técnica total: ...
```
Cada suite en `input/` cubre un conjunto distinto de reglas (credenciales, YAML, criptografía, complejidad, duplicación, etc.); ver la lista completa en [Archivos de Prueba Incluidos](#archivos-de-prueba-incluidos).

#### 4. Analizar una Suite de Código Seguro
```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test01.py"
```

---

## Archivos de Prueba Incluidos

El repositorio incluye **54 fixtures** en [`input/`](input/): `Test01.py`–`Test54.py`. Cada archivo cubre un conjunto de reglas (credenciales, YAML, criptografía, complejidad, duplicación, deuda técnica, etc.) y se usa tanto para demostración manual como en las pruebas golden de [`src/test/java/GoldenFileTest.java`](src/test/java/GoldenFileTest.java).

Algunos ejemplos representativos:

| Fixture | Contenido |
|---------|-----------|
| `input/Test01.py` | Credenciales hardcodeadas + SQL Injection por concatenación (caso base del proyecto) |
| `input/Test02.py` | Suite exhaustiva de `HardcodedCredentials` (casos positivos y negativos) |
| `input/Test03.py` | Complejidad ciclomática (`CyclomaticComplexity`) |
| `input/Test53.py` | Deuda técnica: parámetros excesivos, anidamiento, duplicación, complejidad |

> **Nota:** los fixtures de demostración usados en versiones anteriores del README (`TestDemoVulnerable.py`, `TestDemoSeguro.py`, `TestPresentacionVulnerable.py`, `TestPresentacionSeguro.py`, `ejemplo_limpio.py`, `ejemplo_vulnerable.py`) **no existen** en el repositorio; las referencias a ellos se han corregido por los reales (`Test01.py`–`Test54.py`).

Además, el directorio [`test/`](test/) contiene pares `*_Vulnerable.py` / `*_Secure.py` por regla (p. ej. `Test_SQLInjectionConcat_Vulnerable.py` / `Test_SQLInjectionConcat_Secure.py`). Los 9 pares de reglas cubiertos hoy por golden tests son: `CyclomaticComplexity`, `DeadCode`, `DangerousFileDelete`, `HardcodedCredentials`, `InsecureCookieConfig`, `InsecureYamlLoad`, `LongMethod`, `SQLInjectionConcat` y `UnsafeFilePermissions`; el resto de los archivos de `test/` son fixtures manuales de demostración.

---

## Alcance del Proyecto

### Reglas Implementadas (32 Total)

#### A. Reglas de Seguridad (22 reglas)

1. **SQLInjectionConcatRule** - SQL Injection mediante concatenación
2. **InsecureYamlLoadRule** - Carga insegura de YAML
3. **WeakHashAlgorithmRule** - Algoritmos de hash débiles (MD5, SHA1)
4. **InsecureRandomForSecretsRule** - Random no criptográfico para secretos
5. **WeakCryptographyModeRule** - Modos de cifrado inseguros (ECB, CBC sin auth)
6. **HardcodedCredentialsRule** - Credenciales hardcodeadas
7. **HardcodedCryptoKeyRule** - Claves criptográficas hardcodeadas
8. **InsecureDeserializationPickleRule** - Deserialización insegura con Pickle
9. **InsecurePasswordHashingRule** - Hash de contraseñas sin salt
10. **InsecureCookieConfigRule** - Cookies sin atributos de seguridad
11. **JWTWeakConfigurationRule** - JWT con configuración débil
12. **TLSVerificationDisabledRule** - Verificación TLS deshabilitada
13. **InsecureHttpUsageRule** - HTTP para datos sensibles
14. **BasicAuthOverHttpRule** - Autenticación sobre HTTP
15. **RequestsWithoutTimeoutRule** - Llamadas de red sin timeout
16. **OpenRedirectRule** - Redirecciones abiertas
17. **PathTraversalRule** - Path traversal sin validación
18. **FileOverwriteRiskRule** - Sobrescritura de archivos peligrosa
19. **DangerousFileDeleteRule** - Borrado de archivos peligroso
20. **InsecureTempFileUsageRule** - Archivos temporales inseguros
21. **UnsafeArchiveExtractionRule** - Extracción de archivos sin validar (Zip Slip)
22. **UnsafeFilePermissionsRule** - Permisos de archivo demasiado amplios

#### B. Reglas de Calidad de Código (6 reglas)

23. **CyclomaticComplexityRule** - Complejidad ciclomática alta (>10)
24. **LongMethodRule** - Métodos largos (>50 líneas)
25. **LongParameterListRule** - Listas de parámetros largas (>5)
26. **DeepNestingRule** - Anidamiento profundo (>4 niveles)
27. **CodeDuplicationRule** - Código duplicado (≥5 líneas)
28. **MagicNumbersRule** - Números mágicos sin constantes

#### C. Reglas de Soporte (3 reglas) + Comentarios

29. **GlobalVariableRule** - Uso de variables globales
30. **UnusedImportsRule** - Imports no utilizados
31. **DeadCodeRule** - Código muerto (unreachable)
32. **TodoCommentsRule** - Comentarios TODO/FIXME/HACK/BUG

### Características del Analizador

- **Análisis estático completo** sin ejecutar el código
- **32 reglas** de análisis (22 seguridad + 6 calidad + 3 soporte + 1 comentarios)
- **5 niveles de severidad**: CRITICAL, HIGH, MEDIUM, LOW, INFO
- **Cálculo de deuda técnica** en formato SonarQube (días, horas, minutos)
- **Soporte Python 3.13** con gramática ANTLR actualizada
- **Detección de patrones complejos** (taint analysis básico)
- **Reportes detallados** con línea, columna y tiempo estimado

---

## Reglas de Seguridad Detalladas

### 1. SQL Injection via String Concatenation
**Severidad:** CRITICAL (60min)

**Detecta:**
- Concatenación con `+`
- F-strings con interpolación
- Método `.format()`
- Formateo con `%`

**Ejemplo Vulnerable:**
```python
query = "SELECT * FROM users WHERE id = " + user_id
cursor.execute(query)
```

**Corrección:**
```python
query = "SELECT * FROM users WHERE id = ?"
cursor.execute(query, (user_id,))
```

### 2. Insecure YAML Load
**Severidad:** HIGH (30min)

**Detecta:**
- `yaml.load()` sin SafeLoader
- `yaml.full_load()`
- `yaml.unsafe_load()`

**Ejemplo Vulnerable:**
```python
config = yaml.load(file)
```

**Corrección:**
```python
config = yaml.safe_load(file)
# o
config = yaml.load(file, Loader=yaml.SafeLoader)
```

### 3. Weak Hash Algorithm
**Severidad:** HIGH (30min)

**Detecta:**
- `hashlib.md5()`
- `hashlib.sha1()`
- `hashlib.new('md5')`

**Ejemplo Vulnerable:**
```python
password_hash = hashlib.md5(password.encode()).hexdigest()
```

**Corrección:**
```python
password_hash = hashlib.sha256(password.encode()).hexdigest()
# Mejor aún: usar bcrypt o argon2
```

### 4. Insecure Random for Secrets
**Severidad:** HIGH (30min)

**Detecta:**
- `random.randint()` para tokens, keys, passwords
- `random.choice()` para secretos
- `random.randbytes()` para nonces

**Ejemplo Vulnerable:**
```python
token = str(random.randint(100000, 999999))
api_key = random.randbytes(32)
```

**Corrección:**
```python
import secrets
token = secrets.token_hex(32)
api_key = secrets.token_bytes(32)
```

### 5. Weak Cryptography Mode
**Severidad:** CRITICAL (60min) para ECB, HIGH (30min) para CBC sin auth

**Detecta:**
- `AES.MODE_ECB`
- `AES.MODE_CBC` sin HMAC

**Ejemplo Vulnerable:**
```python
cipher = AES.new(key, AES.MODE_ECB)
encrypted = cipher.encrypt(data)
```

**Corrección:**
```python
from Crypto.Random import get_random_bytes
nonce = get_random_bytes(12)
cipher = AES.new(key, AES.MODE_GCM, nonce=nonce)
encrypted, auth_tag = cipher.encrypt_and_digest(data)
```

---

## Solución de Problemas

### Error: `mvn` no se reconoce como comando
**Solución:** Instalar Apache Maven 3.8+ y verificar con `mvn -version`.
El proyecto no requiere instalar ANTLR por separado: el parser se genera en el build.

### Error: ClassNotFoundException al ejecutar Main
```
Error: Could not find or load main class Main
```
**Solución:** Compilar primero con Maven:
```powershell
mvn clean package
```

### Error: Parser no encontrado (PythonParser)
```
Exception in thread "main" java.lang.NoClassDefFoundError: PythonParser
```
**Solución:** Ejecutar el build completo, que regenera el parser desde `grammar/*.g4`:
```powershell
mvn clean package
```

### Error: Las pruebas fallan
**Solución:** Verificar que se tenga JDK 17+ (`mvn -version`) y ejecutar:
```powershell
mvn clean test
```
Si el problema persiste, borrar la caché local: `mvn dependency:purge-local-repository`.

### Error: Encoding UTF-8
Si aparecen caracteres extraños en la salida:
```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
chcp 65001
```

---

## Notas Importantes

### Propósito Académico
Este es un proyecto académico para demostración de análisis de seguridad estático. No reemplaza herramientas profesionales como:
- **Bandit** (análisis de seguridad Python)
- **SonarQube** (análisis de calidad y seguridad)
- **Semgrep** (análisis estático multi-lenguaje)

### Archivos de Prueba
Los archivos de [`input/`](input/) (`Test01.py`–`Test54.py`) contienen **vulnerabilidades intencionales** con fines educativos. **NO usar este código en producción.**

### Limitaciones
- Análisis estático básico (no ejecuta el código)
- No detecta todas las vulnerabilidades posibles
- Puede generar falsos positivos en casos complejos
- No analiza dependencias externas

### Recomendaciones
1. Usar este analizador como herramienta educativa
2. Complementar con herramientas profesionales
3. Realizar revisiones de código manual
4. Implementar pruebas de seguridad automatizadas
5. Seguir las mejores prácticas de OWASP

---

## Ejemplos de Entrada y Salida

### Ejemplo 1: Archivo con Vulnerabilidades

**Entrada:** `input/Test01.py`
```python
# archivo: app.py
import sqlite3
from flask import Flask, request

app = Flask(__name__)

# Credenciales hardcoded
DB_PASSWORD = "admin123"
API_KEY = "sk_live_51HxYz2KqP9vN8X7K"

# SQL Injection vulnerable
@app.route('/user')
def get_user():
    user_id = request.args.get('id')
    conn = sqlite3.connect('users.db')
    cursor = conn.cursor()
    # Concatenación directa - VULNERABLE
    query = "SELECT * FROM users WHERE id = '" + user_id + "'"
    cursor.execute(query)
    result = cursor.fetchone()
    return str(result)
```

**Comando:**
```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test01.py"
```

**Salida:**
```
  [CRITICAL] HardcodedCredentials           linea 8:0 - Credencial hardcodeada en 'DB_PASSWORD' [1h]
  [CRITICAL] HardcodedCredentials           linea 9:0 - Credencial hardcodeada en 'API_KEY' [1h]
  [CRITICAL] HardcodedCryptoKey             linea 9:0 - Clave, IV, nonce o salt criptografico hardcodeado en 'API_KEY' [1h]
  [CRITICAL] SQLInjectionConcat             linea 19:4 - Consulta SQL construida por variable 'query' construida dinamicamente antes de ejecutarse [1h]
  Total: 4  |  CRITICAL: 4
  Deuda técnica total: 4h
```
Código de salida: **1** (hay issues CRITICAL/HIGH).

### Ejemplo 2: Suite de Casos de Credenciales

**Entrada:** `input/Test02.py` (suite de casos de `HardcodedCredentials` con asignaciones directas, atributos, subscript y prefijos de literal)

**Comando:**
```powershell
mvn -q compile exec:java -Dexec.mainClass=Main -Dexec.args="input/Test02.py"
```

**Salida (extracto):**
```
  [CRITICAL] HardcodedCredentials           linea 8:0 - Credencial hardcodeada en 'password' [1h]
  [CRITICAL] HardcodedCredentials           linea 12:0 - Credencial hardcodeada en 'API_KEY' [1h]
  [... 18 issues CRITICAL y 2 LOW en total ...]
  Total: 20  |  CRITICAL: 18  LOW: 2
  Deuda técnica total: 2d 2h 10min
```

---

## Contacto y Contribuciones

Este proyecto fue desarrollado como parte de un análisis de seguridad académico para Python.

**Versión:** 1.0
**Fecha:** Junio 2026
**Licencia:** AGPL-3.0 (ver [LICENSE](LICENSE))

---

## Referencias

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [ANTLR 4 Documentation](https://github.com/antlr/antlr4/blob/master/doc/index.md)
- [Python Security Best Practices](https://python.readthedocs.io/en/stable/library/security_warnings.html)
- [CWE - Common Weakness Enumeration](https://cwe.mitre.org/)