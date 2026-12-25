import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GoldenFileTest {

    private static boolean reportaRegla(String archivo, String regla) throws Exception {
        return Analyzer.run(archivo).stream()
                .anyMatch(i -> i.rule().contains(regla));
    }

    @Test void deadCode_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_DeadCode_Vulnerable.py", "DeadCode"),
                "Esperaba la regla DeadCode en test/Test_DeadCode_Vulnerable.py");
    }

    @Test void deadCode_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_DeadCode_Secure.py", "DeadCode"),
                "No esperaba la regla DeadCode en test/Test_DeadCode_Secure.py");
    }

    @Test void hardcodedCredentials_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_HardcodedCredentials_Vulnerable.py", "HardcodedCredentials"),
                "Esperaba la regla HardcodedCredentials en test/Test_HardcodedCredentials_Vulnerable.py");
    }

    @Test void hardcodedCredentials_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_HardcodedCredentials_Secure.py", "HardcodedCredentials"),
                "No esperaba la regla HardcodedCredentials en test/Test_HardcodedCredentials_Secure.py");
    }

    @Test void sqlInjectionConcat_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_SQLInjectionConcat_Vulnerable.py", "SQLInjectionConcat"),
                "Esperaba la regla SQLInjectionConcat en test/Test_SQLInjectionConcat_Vulnerable.py");
    }

    @Test void sqlInjectionConcat_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_SQLInjectionConcat_Secure.py", "SQLInjectionConcat"),
                "No esperaba la regla SQLInjectionConcat en test/Test_SQLInjectionConcat_Secure.py");
    }
}