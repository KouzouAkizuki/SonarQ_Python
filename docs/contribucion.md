# Cómo contribuir: añadir una nueva regla

Guía paso a paso para agregar una regla al analizador. El proyecto mantiene
una única fuente de verdad del catálogo (`RuleFactory`) y una convención de
tests por regla.

## Pasos

### 1. Crear la clase de la regla

Crear `src/<NombreRule>.java` que extienda `AnalysisRule`:

```java
public class MiNuevaRule extends AnalysisRule {

    private static final int UMBRAL = 10; // constantes de umbral, nunca literales sueltos

    @Override
    protected String name() {
        return "MiNueva"; // identificador que aparece en el reporte
    }

    @Override
    public void enterAlgoDeInteres(PythonParser.AlgoDeInteresContext ctx) {
        // ... lógica de detección ...
        if (/* condicion */) {
            flag(Severity.MEDIUM,
                 ctx.start.getLine(),
                 ctx.start.getCharPositionInLine(),
                 "Mensaje descriptivo con contexto y sugerencia");
        }
    }
}
```

Convenciones obligatorias:

- La regla **solo** extiende `AnalysisRule`; no implementa su propio recorrido.
- Los umbrales se declaran como constantes con nombre (`private static final`).
- El mensaje de `flag()` incluye el nombre de la función/variable afectada y
  una sugerencia de corrección.
- Si la regla necesita comentarios (canal oculto de tokens), implementar
  también `TokenAwareRule` y usar el `CommonTokenStream` inyectado.

### 2. Registrar la regla en la factoría

Añadir la instancia en `src/RuleFactory.java`, dentro de `create()`:

```java
new MiNuevaRule(),
```

Este es el **único punto de registro**: `RulesListener` y el helper de tests
`Analyzer` consumen `RuleFactory.create()`, no mantienen listas propias.

### 3. Agregar fixtures vulnerable/seguro

Crear el par en `test/`:

- `test/Test_MiNueva_Vulnerable.py` — código que **debe** disparar la regla.
- `test/Test_MiNueva_Secure.py` — código que **no debe** dispararla.

Los fixtures contienen vulnerabilidades intencionales con fines educativos.

### 4. Agregar el golden test

En `src/test/java/GoldenFileTest.java`, replicar el patrón existente:

```java
@Test void miNueva_vulnerable_reporta_regla() throws Exception {
    assertTrue(reportaRegla("test/Test_MiNueva_Vulnerable.py", "MiNueva"),
            "Esperaba la regla MiNueva en test/Test_MiNueva_Vulnerable.py");
}

@Test void miNueva_secure_no_reporta_regla() throws Exception {
    assertFalse(reportaRegla("test/Test_MiNueva_Secure.py", "MiNueva"),
            "No esperaba la regla MiNueva en test/Test_MiNueva_Secure.py");
}
```

Si la regla tiene umbrales, además agregar tests de frontera en una clase
dedicada (ver `QualityRulesThresholdTest.java` como referencia): valor dentro
y valor fuera del umbral.

### 5. Documentar

Actualizar el catálogo en [reglas.md](reglas.md): sección con clase,
severidad, qué detecta, qué no reporta y tests relacionados.

### 6. Verificar

```powershell
mvn clean verify
```

El build compila, ejecuta la suite y aplica el piso de cobertura JaCoCo
(ver [testing.md](testing.md)). Cualquier test rojo o cobertura por debajo del
umbral bloquea el build.

## Política de tests

- **Nunca** deshabilitar (`@Disabled`) un test existente para "arreglar" un
  cambio: si un test falla, el cambio de producción o el test están mal.
- Nombres de test en español, aserciones descriptivas con mensaje
  (`assertX("mensaje", ...)`).
- Los tests de regresión de bugs corregidos se anotan en el `CHANGELOG.md`.

## Estructura de archivos relevante

```
src/
├── Main.java              # CLI (exit codes 0/1/2)
├── RuleFactory.java       # Registro único de las reglas  ← editar aquí
├── RulesListener.java     # Orquestador + reporte
├── AnalysisRule.java      # Clase base
├── TokenAwareRule.java    # Interfaz de capacidad (tokens ocultos)
├── Issue.java / Severity.java
└── <Nombre>Rule.java      # Una clase por regla          ← crear aquí

test/
└── Test_<Nombre>_Vulnerable.py / Test_<Nombre>_Secure.py  ← crear el par

src/test/java/
├── Analyzer.java          # Helper: runSource(py) / run(archivo)
├── GoldenFileTest.java    # Golden tests por regla        ← agregar aquí
└── QualityRulesThresholdTest.java  # Tests de umbrales