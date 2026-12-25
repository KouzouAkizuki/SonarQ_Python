import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class DangerousFileDeleteRuleTest {
    @Test void borra_ruta_controlada_por_usuario() {
        String py = "import os\nos.remove(input('ruta: '))\n";
        List<Issue> issues = Analyzer.runSource(py);
        assertTrue(issues.stream().anyMatch(s -> s.rule().contains("DangerousFileDelete")));
    }
    @Test void no_flag_ruta_estatica() {
        String py = "import os\nos.remove('archivo_temporal.txt')\n";
        List<Issue> issues = Analyzer.runSource(py);
        assertFalse(issues.stream().anyMatch(s -> s.rule().contains("DangerousFileDelete")));
    }
}