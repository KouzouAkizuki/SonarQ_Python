import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tabla golden automatizada sobre los fixtures de input.
 */
class InputGoldenTableTest {

    static Stream<Arguments> fixturesCalibrados() {
        return Stream.of(
                // ── Credenciales / SQL / ejemplo inicial ──
                Arguments.of("input/Test01.py",
                        Set.of("HardcodedCredentials", "HardcodedCryptoKey", "SQLInjectionConcat")),
                Arguments.of("input/Test02.py",
                        Set.of("HardcodedCredentials", "HardcodedCryptoKey", "MagicNumbers")),

                // ── Complejidad ciclomática ──
                Arguments.of("input/Test03.py",
                        Set.of("CyclomaticComplexity", "LongParameterList", "MagicNumbers")),

                // ── SQL injection por construcción dinámica ──
                Arguments.of("input/Test04.py", Set.of("SQLInjectionConcat")),
                Arguments.of("input/Test05.py", Set.of("SQLInjectionConcat")),
                Arguments.of("input/Test06.py", Set.of("SQLInjectionConcat")),

                // ── Deserialización insegura con pickle ──
                Arguments.of("input/Test07.py", Set.of("InsecureDeserializationPickle")),
                Arguments.of("input/Test08.py", Set.of("InsecureDeserializationPickle")),
                Arguments.of("input/Test09.py",
                        Set.of("InsecureDeserializationPickle", "MagicNumbers")),

                // ── YAML inseguro ──
                Arguments.of("input/Test11.py", Set.of("InsecureYamlLoad")),
                Arguments.of("input/Test12.py", Set.of("InsecureYamlLoad")),
                Arguments.of("input/Test13.py", Set.of("InsecureYamlLoad")),

                // ── Cookies inseguras ──
                Arguments.of("input/Test14.py", Set.of("InsecureCookieConfig")),
                Arguments.of("input/Test15.py", Set.of("InsecureCookieConfig")),
                Arguments.of("input/Test16.py", Set.of("InsecureCookieConfig")),

                // ── Hashes débiles ──
                Arguments.of("input/Test17.py", Set.of("WeakHashAlgorithm")),
                Arguments.of("input/Test18.py", Set.of("WeakHashAlgorithm")),

                // ── random para secretos ──
                Arguments.of("input/Test19.py",
                        Set.of("InsecureRandomForSecrets", "MagicNumbers")),
                Arguments.of("input/Test20.py",
                        Set.of("InsecureRandomForSecrets", "MagicNumbers")),

                // ── Modos criptográficos inseguros ──
                Arguments.of("input/Test21.py", Set.of("WeakCryptographyMode")),
                Arguments.of("input/Test22.py", Set.of("WeakCryptographyMode")),

                // ── Claves/IVs/salts hardcodeados ──
                Arguments.of("input/Test23.py", Set.of("HardcodedCryptoKey")),
                Arguments.of("input/Test24.py",
                        Set.of("HardcodedCryptoKey", "MagicNumbers")),

                // ── Hashing inseguro de contraseñas ──
                Arguments.of("input/Test25.py",
                        Set.of("InsecurePasswordHashing", "MagicNumbers")),
                Arguments.of("input/Test26.py",
                        Set.of("InsecurePasswordHashing", "WeakHashAlgorithm")),

                // ── JWT débil ──
                Arguments.of("input/Test27.py", Set.of("JWTWeakConfiguration")),
                Arguments.of("input/Test28.py", Set.of("JWTWeakConfiguration")),

                // ── TLS deshabilitado ──
                Arguments.of("input/Test29.py",
                        Set.of("MagicNumbers", "RequestsWithoutTimeout", "TLSVerificationDisabled")),
                Arguments.of("input/Test30.py", Set.of("TLSVerificationDisabled")),

                // ── HTTP en endpoints sensibles ──
                Arguments.of("input/Test31.py", Set.of("InsecureHttpUsage")),
                Arguments.of("input/Test32.py", Set.of("BasicAuthOverHttp", "InsecureHttpUsage",
                        "MagicNumbers", "RequestsWithoutTimeout")),

                // ── Llamadas de red sin timeout ──
                Arguments.of("input/Test33.py",
                        Set.of("MagicNumbers", "RequestsWithoutTimeout")),
                Arguments.of("input/Test34.py",
                        Set.of("MagicNumbers", "RequestsWithoutTimeout")),

                // ── Auth/tokens sobre HTTP ──
                Arguments.of("input/Test35.py", Set.of("BasicAuthOverHttp", "InsecureHttpUsage",
                        "MagicNumbers", "RequestsWithoutTimeout")),
                Arguments.of("input/Test36.py", Set.of("BasicAuthOverHttp", "InsecureHttpUsage",
                        "MagicNumbers", "RequestsWithoutTimeout")),

                // ── Redirecciones abiertas ──
                Arguments.of("input/Test37.py", Set.of("OpenRedirect")),
                Arguments.of("input/Test38.py", Set.of("OpenRedirect")),

                // ── Path traversal ──
                Arguments.of("input/Test39.py", Set.of("PathTraversal")),
                Arguments.of("input/Test40.py", Set.of("PathTraversal")),

                // ── Riesgo de sobrescritura ──
                Arguments.of("input/Test41.py", Set.of("FileOverwriteRisk")),
                Arguments.of("input/Test42.py", Set.of("FileOverwriteRisk")),

                // ── Temporales inseguros ──
                Arguments.of("input/Test43.py", Set.of("InsecureTempFileUsage")),
                Arguments.of("input/Test44.py", Set.of("InsecureTempFileUsage")),

                // ── Extracción insegura de archivos ──
                Arguments.of("input/Test45.py", Set.of("UnsafeArchiveExtraction")),
                Arguments.of("input/Test46.py", Set.of("UnsafeArchiveExtraction")),

                // ── Permisos de archivo amplios ──
                Arguments.of("input/Test47.py", Set.of("UnsafeFilePermissions")),
                Arguments.of("input/Test48.py", Set.of("UnsafeFilePermissions")),

                // ── Borrado peligroso ──
                Arguments.of("input/Test49.py", Set.of("DangerousFileDelete")),
                Arguments.of("input/Test50.py", Set.of("DangerousFileDelete")),

                // ── Casos seguros de control (red/criptografía) ──
                Arguments.of("input/Test51.py", Set.of("MagicNumbers")),
                Arguments.of("input/Test52.py", Set.of("MagicNumbers")),

                // ── Deuda técnica integral ──
                Arguments.of("input/Test53.py",
                        Set.of("CodeDuplication", "DeadCode", "DeepNesting", "GlobalVariable",
                                "LongMethod", "LongParameterList", "MagicNumbers")),

                // ── Documento limpio ──
                Arguments.of("input/Test54.py", Set.of())
        );
    }

    @ParameterizedTest(name = "{0} detecta exactamente {1}")
    @MethodSource("fixturesCalibrados")
    void fixture_detecta_exactamente_las_reglas_esperadas(String archivo, Set<String> reglasEsperadas)
            throws Exception {
        List<Issue> issues = Analyzer.run(archivo);
        Set<String> detectadas = issues.stream()
                .map(Issue::rule)
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(reglasEsperadas, detectadas,
                "El conjunto de reglas detectadas en " + archivo + " no coincide con la tabla golden");
    }

    /**
     * Test integral.
     */
    @Test void test10_integral_cubre_las_23_reglas_de_seguridad_declaradas() throws Exception {
        Set<String> declaradasEnDocstring = Set.of(
                "HardcodedCredentials", "SQLInjectionConcat", "InsecureDeserializationPickle",
                "InsecureYamlLoad", "InsecureCookieConfig", "CyclomaticComplexity",
                "WeakHashAlgorithm", "InsecureRandomForSecrets", "WeakCryptographyMode",
                "HardcodedCryptoKey", "InsecurePasswordHashing", "JWTWeakConfiguration",
                "TLSVerificationDisabled", "InsecureHttpUsage", "RequestsWithoutTimeout",
                "BasicAuthOverHttp", "OpenRedirect", "PathTraversal", "FileOverwriteRisk",
                "InsecureTempFileUsage", "UnsafeArchiveExtraction", "UnsafeFilePermissions",
                "DangerousFileDelete");

        List<Issue> issues = Analyzer.run("input/Test10.py");
        Set<String> detectadas = issues.stream()
                .map(Issue::rule)
                .collect(java.util.stream.Collectors.toSet());

        Set<String> faltantes = new java.util.TreeSet<>(declaradasEnDocstring);
        faltantes.removeAll(detectadas);
        assertTrue(faltantes.isEmpty(),
                "Test10.py debe detectar al menos las 23 reglas de seguridad declaradas en su "
                        + "docstring; faltan: " + faltantes);
    }

    @Test void el_directorio_input_contiene_54_fixtures() throws Exception {
        try (Stream<Path> archivos = Files.list(Path.of("input"))) {
            long count = archivos.filter(p -> p.getFileName().toString().matches("Test\\d+\\.py")).count();
            assertEquals(54, count, "Se esperaban 54 fixtures TestNN.py en input/");
        }
    }
}