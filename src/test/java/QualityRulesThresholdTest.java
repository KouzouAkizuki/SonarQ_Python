import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests de valores límite de las reglas de calidad.
 */
class QualityRulesThresholdTest {

    // ───────────────────────── LongMethod ─────────────────────────

    private static String funcionConLineas(int total) {
        StringBuilder py = new StringBuilder("def funcion():\n");
        int asignaciones = total - 3;
        for (int i = 1; i <= asignaciones; i++) {
            py.append("    linea_").append(i).append(" = ").append(i).append("\n");
        }
        py.append("    return linea_").append(asignaciones).append("\n");
        return py.toString();
    }

    private static Issue issueDe(String py, String regla) {
        List<Issue> issues = Analyzer.runSource(py);
        return issues.stream()
                .filter(i -> i.rule().contains(regla))
                .findFirst()
                .orElse(null);
    }

    @Test void longMethod_50_lineas_no_reporta() {
        Issue issue = issueDe(funcionConLineas(50), "LongMethod");
        assertNull(issue, "Una función de exactamente 50 líneas no debe reportar LongMethod");
    }

    @Test void longMethod_51_lineas_reporta_HIGH() {
        Issue issue = issueDe(funcionConLineas(51), "LongMethod");
        assertNotNull(issue, "Una función de 51 líneas (>{}) debe reportar LongMethod".formatted(50));
        assertEquals(Severity.HIGH, issue.severity(),
                "51 líneas debe ser HIGH (umbral HIGH >50 en el código)");
    }

    @Test void longMethod_100_lineas_reporta_HIGH() {
        Issue issue = issueDe(funcionConLineas(100), "LongMethod");
        assertNotNull(issue, "Una función de 100 líneas (>{}) debe reportar LongMethod".formatted(50));
        assertEquals(Severity.HIGH, issue.severity(),
                "100 líneas debe seguir siendo HIGH (CRITICAL es estrictamente >100)");
    }

    @Test void longMethod_101_lineas_reporta_CRITICAL() {
        Issue issue = issueDe(funcionConLineas(101), "LongMethod");
        assertNotNull(issue, "Una función de 101 líneas (>{}) debe reportar LongMethod".formatted(100));
        assertEquals(Severity.CRITICAL, issue.severity(),
                "101 líneas debe ser CRITICAL (umbral CRITICAL >100 en el código)");
    }

    // ───────────────────────── DeepNesting ─────────────────────────

    private static String funcionConAnidamiento(int niveles) {
        StringBuilder py = new StringBuilder("def funcion(a, b, c, d, e, f, g):\n");
        for (int i = 0; i < niveles; i++) {
            py.append("    ".repeat(i + 1)).append("if a:\n");
        }
        py.append("    ".repeat(niveles + 1)).append("pass\n");
        return py.toString();
    }

    @Test void deepNesting_4_niveles_no_reporta() {
        Issue issue = issueDe(funcionConAnidamiento(4), "DeepNesting");
        assertNull(issue, "4 niveles de anidamiento no deben reportar DeepNesting");
    }

    @Test void deepNesting_5_niveles_reporta_MEDIUM() {
        Issue issue = issueDe(funcionConAnidamiento(5), "DeepNesting");
        assertNotNull(issue, "5 niveles de anidamiento (>{}) deben reportar DeepNesting".formatted(4));
        assertEquals(Severity.MEDIUM, issue.severity(),
                "5 niveles debe ser MEDIUM (umbral MEDIUM >4 en el código)");
    }

    @Test void deepNesting_6_niveles_reporta_MEDIUM() {
        Issue issue = issueDe(funcionConAnidamiento(6), "DeepNesting");
        assertNotNull(issue, "6 niveles de anidamiento (>{}) deben reportar DeepNesting".formatted(4));
        assertEquals(Severity.MEDIUM, issue.severity(),
                "6 niveles debe seguir siendo MEDIUM (HIGH es estrictamente >6)");
    }

    @Test void deepNesting_7_niveles_reporta_HIGH() {
        Issue issue = issueDe(funcionConAnidamiento(7), "DeepNesting");
        assertNotNull(issue, "7 niveles de anidamiento (>{}) deben reportar DeepNesting".formatted(6));
        assertEquals(Severity.HIGH, issue.severity(),
                "7 niveles debe ser HIGH (umbral HIGH >6 en el código)");
    }

    // ─────────────────────── LongParameterList ───────────────────────

    private static String funcionConParametros(int n) {
        StringBuilder params = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) params.append(", ");
            params.append("p").append(i);
        }
        return "def funcion(" + params + "):\n    return 1\n";
    }

    @Test void longParameterList_5_parametros_no_reporta() {
        Issue issue = issueDe(funcionConParametros(5), "LongParameterList");
        assertNull(issue, "5 parámetros no deben reportar LongParameterList");
    }

    @Test void longParameterList_6_parametros_reporta_LOW() {
        Issue issue = issueDe(funcionConParametros(6), "LongParameterList");
        assertNotNull(issue, "6 parámetros (>{}) deben reportar LongParameterList".formatted(5));
        assertEquals(Severity.LOW, issue.severity(),
                "6 parámetros debe ser LOW (umbral LOW >5 en el código)");
    }

    @Test void longParameterList_7_parametros_reporta_LOW() {
        Issue issue = issueDe(funcionConParametros(7), "LongParameterList");
        assertNotNull(issue, "7 parámetros (>{}) deben reportar LongParameterList".formatted(5));
        assertEquals(Severity.LOW, issue.severity(),
                "7 parámetros debe seguir siendo LOW (MEDIUM es estrictamente >7)");
    }

    @Test void longParameterList_8_parametros_reporta_MEDIUM() {
        Issue issue = issueDe(funcionConParametros(8), "LongParameterList");
        assertNotNull(issue, "8 parámetros (>{}) deben reportar LongParameterList".formatted(7));
        assertEquals(Severity.MEDIUM, issue.severity(),
                "8 parámetros debe ser MEDIUM (umbral MEDIUM >7 en el código)");
    }

    // ─────────────────────── CyclomaticComplexity ───────────────────────

    private static String funcionConComplejidadCiclos(int ccObjetivo) {
        StringBuilder py = new StringBuilder("def funcion(a, b, c):\n");
        int decisiones = ccObjetivo - 1;
        int dobles = decisiones / 2;   // "if a and b" → +2
        int simples = decisiones % 2;  // "if a"       → +1
        for (int i = 0; i < dobles; i++) {
            py.append("    if a and b:\n        pass\n");
        }
        for (int i = 0; i < simples; i++) {
            py.append("    if a:\n        pass\n");
        }
        return py.toString();
    }

    @Test void cyclomaticComplexity_cc10_no_reporta() {
        Issue issue = issueDe(funcionConComplejidadCiclos(10), "CyclomaticComplexity");
        assertNull(issue, "CC=10 no debe reportar CyclomaticComplexity");
    }

    @Test void cyclomaticComplexity_cc11_reporta_MEDIUM() {
        Issue issue = issueDe(funcionConComplejidadCiclos(11), "CyclomaticComplexity");
        assertNotNull(issue, "CC=11 (>{}) debe reportar CyclomaticComplexity".formatted(10));
        assertEquals(Severity.MEDIUM, issue.severity(),
                "CC=11 debe ser MEDIUM (umbral MEDIUM >10 en el código)");
    }

    @Test void cyclomaticComplexity_cc21_reporta_HIGH() {
        Issue issue = issueDe(funcionConComplejidadCiclos(21), "CyclomaticComplexity");
        assertNotNull(issue, "CC=21 (>{}) debe reportar CyclomaticComplexity".formatted(20));
        assertEquals(Severity.HIGH, issue.severity(),
                "CC=21 debe ser HIGH (umbral HIGH >20 en el código)");
    }
}