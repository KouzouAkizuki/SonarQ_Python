import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests de humo de DeepNestingRule documentados en CHANGELOG
 */
class DeepNestingRuleTest {

    @Test void reporta_anidamiento_superior_a_seis_niveles() {
        String py = """
                def profundo(a, b, c, d, e, f, g):
                    if a:
                        if b:
                            if c:
                                if d:
                                    if e:
                                        if f:
                                            if g:
                                                pass
                """;
        List<Issue> issues = Analyzer.runSource(py);
        Issue issue = issues.stream()
                .filter(i -> i.rule().contains("DeepNesting"))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Esperaba que DeepNesting reportara anidamiento de 7 niveles"));
        assertEquals(Severity.HIGH, issue.severity(),
                "Anidamiento de 7 niveles (>{}) debe reportarse como HIGH".formatted(6));
    }

    @Test void no_reporta_anidamiento_dentro_del_umbral() {
        String py = """
                def superficial(a, b, c):
                    if a:
                        if b:
                            if c:
                                pass
                """;
        List<Issue> issues = Analyzer.runSource(py);
        assertTrue(issues.stream().noneMatch(i -> i.rule().contains("DeepNesting")),
                "Anidamiento de 3 niveles no debe reportar DeepNesting");
    }
}