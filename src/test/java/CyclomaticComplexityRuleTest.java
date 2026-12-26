import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests de regresión del fix de CyclomaticComplexityRule documentado en CHANGELOG
 */
class CyclomaticComplexityRuleTest {

    private static String funcionConComplejidad(int ccObjetivo) {
        StringBuilder py = new StringBuilder("def objetivo(a, b, c):\n");
        int decisiones = ccObjetivo - 1; // CC base = 1
        for (int i = 0; i < decisiones; i++) {
            py.append("    if a and b:\n        pass\n");
        }
        return py.toString();
    }

    @Test void label_incluye_nombre_de_funcion_con_comillas_cerradas() {
        List<Issue> issues = Analyzer.runSource(funcionConComplejidad(12));
        Issue issue = issues.stream()
                .filter(i -> i.rule().contains("CyclomaticComplexity"))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Esperaba un issue de CyclomaticComplexity para CC=12"));
        assertTrue(issue.message().contains("Función 'objetivo'"),
                "El mensaje debe incluir el label con nombre de función y comillas cerradas, pero era: "
                        + issue.message());
    }

    @Test void no_rompe_con_funcion_de_baja_complejidad() {
        String py = """
                def simple(a):
                    if a:
                        pass
                    if a:
                        pass
                """;
        List<Issue> issues = Analyzer.runSource(py);
        assertTrue(issues.stream().noneMatch(i -> i.rule().contains("CyclomaticComplexity")),
                "Una función con CC bajo no debe reportar CyclomaticComplexity");
    }
}