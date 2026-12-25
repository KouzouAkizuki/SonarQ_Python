import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class DeadCodeRuleTest {
    @Test void detecta_codigo_tras_return() {
        String py = "def f():\n    x = 1\n    return x\n    print('nunca')\n";
        List<Issue> issues = Analyzer.runSource(py);
        assertTrue(issues.stream().anyMatch(s -> s.rule().contains("DeadCode")));
    }
    @Test void detecta_if_false() {
        String py = "if False:\n    print('muerto')\n";
        List<Issue> issues = Analyzer.runSource(py);
        assertTrue(issues.stream().anyMatch(s -> s.rule().contains("DeadCode")));
    }
}