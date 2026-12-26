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

    @Test void cyclomaticComplexity_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_CyclomaticComplexity_Vulnerable.py", "CyclomaticComplexity"),
                "Esperaba la regla CyclomaticComplexity en test/Test_CyclomaticComplexity_Vulnerable.py");
    }

    @Test void cyclomaticComplexity_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_CyclomaticComplexity_Secure.py", "CyclomaticComplexity"),
                "No esperaba la regla CyclomaticComplexity en test/Test_CyclomaticComplexity_Secure.py");
    }

    @Test void longMethod_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_LongMethod_Vulnerable.py", "LongMethod"),
                "Esperaba la regla LongMethod en test/Test_LongMethod_Vulnerable.py");
    }

    @Test void longMethod_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_LongMethod_Secure.py", "LongMethod"),
                "No esperaba la regla LongMethod en test/Test_LongMethod_Secure.py");
    }

    @Test void weakHashAlgorithm_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_WeakHashAlgorithm_Vulnerable.py", "WeakHashAlgorithm"),
                "Esperaba la regla WeakHashAlgorithm en test/Test_WeakHashAlgorithm_Vulnerable.py");
    }

    @Test void weakHashAlgorithm_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_WeakHashAlgorithm_Secure.py", "WeakHashAlgorithm"),
                "No esperaba la regla WeakHashAlgorithm en test/Test_WeakHashAlgorithm_Secure.py");
    }

    @Test void insecureCookieConfig_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_InsecureCookieConfig_Vulnerable.py", "InsecureCookieConfig"),
                "Esperaba la regla InsecureCookieConfig en test/Test_InsecureCookieConfig_Vulnerable.py");
    }

    @Test void insecureCookieConfig_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_InsecureCookieConfig_Secure.py", "InsecureCookieConfig"),
                "No esperaba la regla InsecureCookieConfig en test/Test_InsecureCookieConfig_Secure.py");
    }

    @Test void insecureYamlLoad_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_InsecureYamlLoad_Vulnerable.py", "InsecureYamlLoad"),
                "Esperaba la regla InsecureYamlLoad en test/Test_InsecureYamlLoad_Vulnerable.py");
    }

    @Test void insecureYamlLoad_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_InsecureYamlLoad_Secure.py", "InsecureYamlLoad"),
                "No esperaba la regla InsecureYamlLoad en test/Test_InsecureYamlLoad_Secure.py");
    }

    @Test void unsafeFilePermissions_vulnerable_reporta_regla() throws Exception {
        assertTrue(reportaRegla("test/Test_UnsafeFilePermissions_Vulnerable.py", "UnsafeFilePermissions"),
                "Esperaba la regla UnsafeFilePermissions en test/Test_UnsafeFilePermissions_Vulnerable.py");
    }

    @Test void unsafeFilePermissions_secure_no_reporta_regla() throws Exception {
        assertFalse(reportaRegla("test/Test_UnsafeFilePermissions_Secure.py", "UnsafeFilePermissions"),
                "No esperaba la regla UnsafeFilePermissions en test/Test_UnsafeFilePermissions_Secure.py");
    }
}