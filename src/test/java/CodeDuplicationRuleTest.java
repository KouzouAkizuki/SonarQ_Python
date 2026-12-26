import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests de regresión del fix de CodeDuplicationRule documentado en CHANGELOG.
 */
class CodeDuplicationRuleTest {

    private static boolean reportaDuplicado(String py) {
        List<Issue> issues = Analyzer.runSource(py);
        return issues.stream().anyMatch(s -> s.rule().contains("CodeDuplication"));
    }

    @Test void no_confunde_keywords_distintas_con_codigo_duplicado() {
        String py = """
                def procesar_ventas(ventas):
                    total = 0
                    x = 1
                    if ventas:
                        total = total + 1
                    return total

                def procesar_inventario(inventario):
                    total = 0
                    x = 1
                    if inventario:
                        total = total + 1
                    continue
                """;
        assertFalse(reportaDuplicado(py),
                "Funciones con keywords distintas (return vs continue) no deben reportarse como duplicadas");
    }

    @Test void si_detecta_codigo_realmente_duplicado() {
        String py = """
                def funcion_uno():
                    a = 1
                    b = 2
                    c = 3
                    d = 4
                    e = 5
                    return a

                def funcion_dos():
                    a = 1
                    b = 2
                    c = 3
                    d = 4
                    e = 5
                    return a
                """;
        assertTrue(reportaDuplicado(py),
                "Bloques con keywords e identidad estructural iguales deben reportarse como duplicados");
    }
}