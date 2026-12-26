# Catálogo de reglas del analizador

Este documento es la referencia completa de las **32 reglas** implementadas en el
analizador estático de Python (ANTLR + Java). Cada regla sigue el patrón del
proyecto: una clase independiente que extiende `AnalysisRule`, se registra en
`RuleFactory.create()` (única fuente de verdad del catálogo) y reporta incidencias
con severidad, ubicación y descripción.

Para el pipeline de análisis ver [arquitectura.md](arquitectura.md); para las reglas
de deuda técnica en detalle ver [reglas-deuda-tecnica.md](reglas-deuda-tecnica.md).

## Índice por categoría

- [Seguridad (22 reglas)](#1-reglas-de-seguridad-22)
- [Calidad de código (6 reglas)](#2-reglas-de-calidad-de-codigo-6)
- [Mantenibilidad (3 reglas)](#3-reglas-de-mantenibilidad-3)
- [Comentarios (1 regla)](#4-reglas-de-comentarios-1)
- [Infraestructura](#infraestructura-no-contada-como-regla)

---

## 1. Reglas de seguridad (22)

### 1.1 HardcodedCredentials

Detecta credenciales, claves, tokens o secretos escritos directamente en el
codigo fuente.

- **Clase:** `HardcodedCredentialsRule`
- **Severidad:** `CRITICAL`
- **Detecta:** asignaciones como `password = "..."`, `api_key = "..."`,
  `client_secret = "..."`, atributos como `user.token = "..."` y targets con
  claves sensibles.
- **Evita falsos positivos:** ignora valores demasiado cortos, placeholders,
  valores dinamicos, concatenaciones y f-strings con interpolacion.
- **Tests relacionados:** `input/Test01.py`, `input/Test02.py`, `input/Test10.py`

### 1.2 SQLInjectionConcat

Detecta consultas SQL construidas dinamicamente antes de enviarlas al motor de
base de datos.

- **Clase:** `SQLInjectionConcatRule`
- **Severidad:** `CRITICAL`
- **Detecta:** `cursor.execute(...)`, `conn.execute(...)`, `executemany`,
  `executescript`, `raw` y `query` cuando el argumento SQL se construye con
  concatenacion, f-string, `.format()` o formateo con `%`.
- **Seguimiento simple:** marca variables que almacenan SQL dinamico y reporta
  cuando luego se ejecutan, por ejemplo `query = "SELECT..." + user_input` y
  despues `cursor.execute(query)`.
- **No reporta:** consultas parametrizadas como
  `cursor.execute("SELECT ... WHERE id = ?", (id,))`.
- **Tests relacionados:** `input/Test04.py`, `input/Test05.py`,
  `input/Test06.py`, `input/Test10.py`, `test/Test_SQLInjectionConcat_*.py`

### 1.3 InsecureDeserializationPickle

Detecta deserializacion insegura con `pickle` cuando los datos provienen de
fuentes externas o no confiables.

- **Clase:** `InsecureDeserializationPickleRule`
- **Severidad:** `HIGH`
- **Detecta:** `pickle.load(...)`, `pickle.loads(...)` y `pickle.Unpickler(...)`
  usados sobre datos provenientes de `request`, `input()`, sockets, archivos
  abiertos con `open(...)` o variables derivadas de esas fuentes.
- **Seguimiento simple:** propaga variables no confiables, por ejemplo
  `payload = request.get_data()` seguido de `pickle.loads(payload)`.
- **No reporta:** uso de JSON para datos externos o `pickle` aplicado sobre
  blobs internos controlados por la aplicacion.
- **Tests relacionados:** `input/Test07.py`, `input/Test08.py`,
  `input/Test09.py`, `input/Test10.py`

### 1.4 InsecureYamlLoad

Detecta carga insegura de YAML cuando se usa una API capaz de construir objetos
Python no seguros.

- **Clase:** `InsecureYamlLoadRule`
- **Severidad:** `HIGH`
- **Detecta:** `yaml.load(...)` sin `SafeLoader`, `yaml.full_load(...)`,
  `yaml.unsafe_load(...)`, imports con alias como `import yaml as y`, y formas
  directas como `from yaml import load`.
- **No reporta:** `yaml.safe_load(...)` ni `yaml.load(..., Loader=yaml.SafeLoader)`
  o `yaml.CSafeLoader`.
- **Tests relacionados:** `input/Test11.py`, `input/Test12.py`,
  `input/Test13.py`, `input/Test10.py`, `test/Test_InsecureYamlLoad_*.py`

### 1.5 InsecureCookieConfig

Detecta cookies creadas sin atributos de seguridad esenciales.

- **Clase:** `InsecureCookieConfigRule`
- **Severidad:** `HIGH`
- **Detecta:** llamadas como `response.set_cookie(...)`,
  `response.set_signed_cookie(...)` o `client.cookies.set(...)` cuando falta
  alguno de estos atributos: `HttpOnly`, `Secure` o `SameSite`.
- **No reporta:** cookies con `httponly=True`, `secure=True` y
  `samesite="Lax"` o `samesite="Strict"`.
- **Tests relacionados:** `input/Test14.py`, `input/Test15.py`,
  `input/Test16.py`, `input/Test10.py`, `test/Test_InsecureCookieConfig_*.py`

### 1.6 WeakHashAlgorithm

Detecta algoritmos de hash debiles usados en operaciones de seguridad.

- **Clase:** `WeakHashAlgorithmRule`
- **Severidad:** `HIGH`
- **Detecta:** `hashlib.md5(...)`, `hashlib.sha1(...)`, aliases directos y
  `hmac.new(..., digestmod=hashlib.sha1/md5)`.
- **Tests relacionados:** `input/Test17.py`, `input/Test18.py`,
  `test/Test_WeakHashAlgorithm_*.py`

### 1.7 InsecureRandomForSecrets

Detecta generadores no criptograficos usados para crear secretos.

- **Clase:** `InsecureRandomForSecretsRule`
- **Severidad:** `HIGH`
- **Detecta:** `random`, `randint()`, `choice()`, `choices()`, `randrange()`,
  `getrandbits()` o `randbytes()` asignados a tokens, claves, OTPs, PINs o
  contrasenas.
- **Tests relacionados:** `input/Test19.py`, `input/Test20.py`

### 1.8 WeakCryptographyMode

Detecta modos de cifrado inseguros o sin autenticacion visible.

- **Clase:** `WeakCryptographyModeRule`
- **Severidad:** `CRITICAL` para ECB, `HIGH` para CBC sin autenticacion visible,
  `MEDIUM` para padding manual riesgoso.
- **Detecta:** `MODE_ECB`, `MODE_CBC` sin HMAC/autenticacion evidente y padding
  manual PKCS7.
- **Tests relacionados:** `input/Test21.py`, `input/Test22.py`

### 1.9 HardcodedCryptoKey

Detecta material criptografico embebido directamente en el codigo.

- **Clase:** `HardcodedCryptoKeyRule`
- **Severidad:** `CRITICAL`
- **Detecta:** asignaciones literales a nombres como `aes_key`, `secret_key`,
  `private_key`, `iv`, `nonce` o `salt`.
- **Tests relacionados:** `input/Test23.py`, `input/Test24.py`

### 1.10 InsecurePasswordHashing

Detecta contrasenas procesadas con hashes rapidos o sin salt claro.

- **Clase:** `InsecurePasswordHashingRule`
- **Severidad:** `HIGH` para hashes rapidos, `MEDIUM` para PBKDF2 sin salt claro
  o con salt vacio.
- **Detecta:** `md5`, `sha1` o `sha256` aplicados a variables de password.
- **Tests relacionados:** `input/Test25.py`, `input/Test26.py`

### 1.11 JWTWeakConfiguration

Detecta configuraciones debiles al emitir o validar JWT.

- **Clase:** `JWTWeakConfigurationRule`
- **Severidad:** `HIGH` o `CRITICAL`
- **Detecta:** `jwt.decode(..., verify=False)`, `verify_signature=False`,
  algoritmo `none` y secretos hardcodeados en `jwt.encode(...)`.
- **Tests relacionados:** `input/Test27.py`, `input/Test28.py`

### 1.12 TLSVerificationDisabled

Detecta desactivacion de validacion TLS/certificados.

- **Clase:** `TLSVerificationDisabledRule`
- **Severidad:** `HIGH`
- **Detecta:** `verify=False`, `ssl._create_unverified_context()`,
  `CERT_NONE` y `check_hostname=False`.
- **Tests relacionados:** `input/Test29.py`, `input/Test30.py`

### 1.13 InsecureHttpUsage

Detecta HTTP claro en endpoints sensibles.

- **Clase:** `InsecureHttpUsageRule`
- **Severidad:** `HIGH`
- **Detecta:** URLs `http://` asociadas a login, autenticacion, APIs, tokens,
  secretos o webhooks.
- **Tests relacionados:** `input/Test31.py`, `input/Test32.py`

### 1.14 RequestsWithoutTimeout

Detecta llamadas de red sin timeout explicito.

- **Clase:** `RequestsWithoutTimeoutRule`
- **Severidad:** `MEDIUM`
- **Detecta:** `requests` y `httpx` con metodos como `get`, `post`, `put`,
  `delete`, `patch` o `request` sin argumento `timeout`.
- **Tests relacionados:** `input/Test33.py`, `input/Test34.py`

### 1.15 BasicAuthOverHttp

Detecta credenciales o tokens enviados sobre HTTP sin TLS.

- **Clase:** `BasicAuthOverHttpRule`
- **Severidad:** `HIGH`
- **Detecta:** `auth=...`, headers `Authorization`, `Basic`, `Bearer` o tokens
  usados en llamadas con URL `http://`.
- **Tests relacionados:** `input/Test35.py`, `input/Test36.py`

### 1.16 OpenRedirect

Detecta redirecciones construidas con parametros de usuario.

- **Clase:** `OpenRedirectRule`
- **Severidad:** `HIGH`
- **Detecta:** `redirect(...)` con `request.args`, `request.form` o variables
  derivadas sin allowlist visible.
- **Tests relacionados:** `input/Test37.py`, `input/Test38.py`

### 1.17 PathTraversal

Detecta rutas de lectura construidas desde entrada externa sin validacion.

- **Clase:** `PathTraversalRule`
- **Severidad:** `HIGH`
- **Detecta:** `open(...)`, `send_file(...)` y `send_from_directory(...)` con
  rutas provenientes de `request`, `input`, `sys.argv` o variables derivadas.
- **Tests relacionados:** `input/Test39.py`, `input/Test40.py`

### 1.18 FileOverwriteRisk

Detecta escritura o reemplazo de archivos con rutas no confiables.

- **Clase:** `FileOverwriteRiskRule`
- **Severidad:** `HIGH`
- **Detecta:** `open(..., "w/a/wb")`, `os.rename`, `os.replace` y
  `shutil.move` con rutas controladas por usuario.
- **Tests relacionados:** `input/Test41.py`, `input/Test42.py`

### 1.19 InsecureTempFileUsage

Detecta creacion insegura de archivos temporales.

- **Clase:** `InsecureTempFileUsageRule`
- **Severidad:** `HIGH` para `mktemp`, `MEDIUM` para rutas temporales
  predecibles.
- **Detecta:** `tempfile.mktemp()`, uso manual de `/tmp/...` y rutas temporales
  construidas por concatenacion o formato.
- **Tests relacionados:** `input/Test43.py`, `input/Test44.py`

### 1.20 UnsafeArchiveExtraction

Detecta extraccion de archivos comprimidos sin validacion de rutas internas.

- **Clase:** `UnsafeArchiveExtractionRule`
- **Severidad:** `HIGH`
- **Detecta:** `extractall()` y `extract()` sobre ZIP/TAR u objetos de archivo
  comprimido.
- **Tests relacionados:** `input/Test45.py`, `input/Test46.py`

### 1.21 UnsafeFilePermissions

Detecta permisos demasiado amplios en archivos o directorios.

- **Clase:** `UnsafeFilePermissionsRule`
- **Severidad:** `HIGH`
- **Detecta:** `chmod`, `mkdir` u operaciones similares con `0o777`, `0o666`
  o sus equivalentes decimales comunes.
- **Tests relacionados:** `input/Test47.py`, `input/Test48.py`,
  `test/Test_UnsafeFilePermissions_*.py`

### 1.22 DangerousFileDelete

Detecta borrado de archivos con rutas controladas por el usuario.

- **Clase:** `DangerousFileDeleteRule`
- **Severidad:** `HIGH`
- **Detecta:** `os.remove`, `os.unlink`, `shutil.rmtree` y aliases directos con
  rutas externas o variables derivadas.
- **Tests relacionados:** `input/Test49.py`, `input/Test50.py`,
  `test/Test_DangerousFileDelete_*.py`

---

## 2. Reglas de calidad de código (6)

### 2.1 CyclomaticComplexity

Analiza complejidad ciclomatica de funciones y lambdas.

- **Clase:** `CyclomaticComplexityRule`
- **Severidad:** `MEDIUM` (CC > 10) o `HIGH` (CC > 20)
- **Detecta:** funciones y lambdas con demasiados caminos de decision, usando
  estructuras como `if`, `elif`, `while`, `for`, `except`, `case`, operadores
  `and`/`or`, ternarios y filtros en comprehensions.
- **No reporta:** exceso de parametros (esa deteccion vive en `LongParameterListRule`).
- **Tests relacionados:** `input/Test03.py`, `input/Test10.py`,
  `test/Test_CyclomaticComplexity_*.py`

### 2.2 LongMethod

Detecta funciones con demasiadas lineas de codigo.

- **Clase:** `LongMethodRule`
- **Severidad:** `HIGH` (> 50 lineas) o `CRITICAL` (> 100 lineas)
- **Detecta:** funciones cuyo rango de lineas (`def` hasta ultimo `return`)
  supera el umbral.
- **Tests relacionados:** `input/Test53.py`, `test/Test_LongMethod_*.py`

### 2.3 LongParameterList

Detecta funciones con demasiados parametros.

- **Clase:** `LongParameterListRule`
- **Severidad:** `LOW` (> 5 parametros) o `MEDIUM` (> 7 parametros)
- **Detecta:** funciones con exceso de parametros posicionales, con valor por
  defecto y `*args`/`**kwargs` (cada uno cuenta como 1).
- **Tests relacionados:** `input/Test53.py`

### 2.4 DeepNesting

Detecta anidamiento excesivo de estructuras de control.

- **Clase:** `DeepNestingRule`
- **Severidad:** `MEDIUM` (> 4 niveles) o `HIGH` (> 6 niveles)
- **Detecta:** bloques `if`, `elif`, `else`, `for`, `while`, `try` y
  comprehensions anidados mas alla del umbral.
- **Tests relacionados:** `input/Test53.py`

### 2.5 CodeDuplication

Detecta bloques de codigo duplicados que deberian extraerse a funciones.

- **Clase:** `CodeDuplicationRule`
- **Severidad:** `MEDIUM`
- **Detecta:** secuencias de statements con firma identica que aparecen mas de
  una vez en distintas funciones; normaliza numeros y literales de cadena antes
  de comparar pero **preserva las keywords** para evitar falsos positivos.
- **No reporta:** bloques unicos o bloques que difieren en keywords.
- **Tests relacionados:** `input/Test53.py`

### 2.6 MagicNumbers

Detecta numeros magicos (literales numericos sin contexto).

- **Clase:** `MagicNumbersRule`
- **Severidad:** `LOW`
- **Detecta:** literales numericos fuera de constantes nombradas (`UPPER_CASE`),
  dentro de listas literales grandes (> 10 elementos) o en expresiones.
- **No reporta:** `0`, `1`, `-1`, `0.0`, `1.0`, numeros en notacion cientifica
  o bases alternativas (`0x`, `0b`, `0o`), ni asignaciones donde el sufijo del
  nombre coincide con el numero (`linea_2 = 2`).
- **Tests relacionados:** `input/Test53.py`

---

## 3. Reglas de mantenibilidad (3)

### 3.1 GlobalVariable

Detecta uso de variables globales o `nonlocal` que dificultan el testing.

- **Clase:** `GlobalVariableRule`
- **Severidad:** `MEDIUM` para `global`, `LOW` para `nonlocal`
- **Detecta:** declaraciones `global nombre` y `nonlocal nombre`.
- **Tests relacionados:** `input/Test53.py`

### 3.2 UnusedImports

Detecta imports no utilizados en el codigo.

- **Clase:** `UnusedImportsRule`
- **Severidad:** `LOW`
- **Detecta:** `import os` y `from pathlib import Path` cuyo simbolo no aparece
  usado en el resto del archivo.
- **No reporta:** `from modulo import *` (no se puede resolver estaticamente).
- **Tests relacionados:** `input/Test53.py`

### 3.3 DeadCode

Detecta codigo muerto (no utilizado) en el programa.

- **Clase:** `DeadCodeRule`
- **Severidad:** `MEDIUM` para codigo inalcanzable tras `return`, `LOW` para
  bloques `if False:`/`if 0:` y funciones posiblemente no usadas.
- **Detecta:** statements tras un `return` en la misma funcion, bloques
  condicionales con condicion constante falsa y funciones definidas que nunca
  se invocan.
- **No reporta:** funciones llamadas dentro de bloques `if __name__ == "__main__":`.
- **Tests relacionados:** `input/Test53.py`, `test/Test_DeadCode_*.py`

---

## 4. Reglas de comentarios (1)

### 4.1 TodoComments

Detecta comentarios de trabajo pendiente (`TODO`, `FIXME`, `HACK`, `XXX`, `BUG`).

- **Clase:** `TodoCommentsRule`
- **Severidad:** `MEDIUM` para `BUG`/`FIXME`, `LOW` para `HACK`, `INFO` para
  `TODO`/`XXX`
- **Detecta:** comentarios que casan con el patron `# (TODO|FIXME|HACK|XXX|BUG): ...`
  accediendo al stream de tokens (los comentarios viven en el canal oculto).
- **Tests relacionados:** `input/Test53.py`

---

## Infraestructura (no contada como regla)

### RuleFactory

`RuleFactory.create()` es la **unica fuente de verdad** del catalogo de reglas:
la lista de las 32 instancias vive solo ahi. `RulesListener` (produccion) y
`Analyzer` (tests) la consumen, de modo que anadir una regla futura requiere un
solo punto de registro.

### TokenAwareRule

`TokenAwareRule` es una **interfaz de capacidad** (no una regla): la implementan
las reglas que necesitan acceso al `CommonTokenStream` para inspeccionar el
canal oculto (comentarios), como `TodoCommentsRule`. `RulesListener.analyze()`
inyecta el stream en toda regla que la implemente antes de recorrer el arbol.

### AnalysisRule

Clase base de toda regla. Extiende `PythonParserBaseListener`, acumula sus
`Issue` en una lista interna y expone `flag(severity, line, col, message)` mas
helpers compartidos (`isStringLit`, `hasDescendant`, `hasPlusConcat`).