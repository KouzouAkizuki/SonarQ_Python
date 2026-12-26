import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Casos negativos para las reglas con "seguimiento simple" (taint-tracking).
 */
class TaintRulesNegativeTest {

    private static boolean reporta(String py, String regla) {
        List<Issue> issues = Analyzer.runSource(py);
        return issues.stream().anyMatch(i -> i.rule().contains(regla));
    }

    // ───────────────────────── SQLInjectionConcat ─────────────────────────

    @Test void sql_parametrizado_no_reporta() {
        // rules.md: "No reporta consultas parametrizadas"
        String py = """
                import sqlite3
                conn = sqlite3.connect('app.db')
                cursor = conn.cursor()
                user_id = request.args.get('id')
                cursor.execute("SELECT * FROM users WHERE id = ?", (user_id,))
                """;
        assertFalse(reporta(py, "SQLInjectionConcat"),
                "Una consulta parametrizada no debe reportar SQLInjectionConcat");
    }

    @Test void sql_con_concatenacion_ejecutado_si_reporta() {
        // Positivo de control: la concatenación followed by execute() SÍ reporta.
        String py = """
                import sqlite3
                conn = sqlite3.connect('app.db')
                cursor = conn.cursor()
                user_id = request.args.get('id')
                query = "SELECT * FROM users WHERE id = '" + user_id + "'"
                cursor.execute(query)
                """;
        assertTrue(reporta(py, "SQLInjectionConcat"),
                "Una consulta concatenada y ejecutada debe reportar SQLInjectionConcat");
    }

    // ─────────────────── InsecureDeserializationPickle ───────────────────

    @Test void pickle_sobre_blob_interno_no_reporta() {
        // rules.md: "No reporta pickle aplicado sobre blobs internos
        // controlados por la aplicacion" (no request/open/socket).
        String py = """
                import pickle
                cache = {"session": b"\\x80\\x04\\x95"}
                datos = pickle.loads(cache["session"])
                """;
        assertFalse(reporta(py, "InsecureDeserializationPickle"),
                "Pickle sobre un blob interno controlado no debe reportar");
    }

    @Test void json_sobre_datos_externos_no_reporta() {
        // rules.md: "No reporta uso de JSON para datos externos".
        String py = """
                import json
                payload = request.get_data()
                datos = json.loads(payload.decode("utf-8"))
                """;
        assertFalse(reporta(py, "InsecureDeserializationPickle"),
                "JSON sobre datos externos no debe reportar InsecureDeserializationPickle");
    }

    @Test void pickle_sobre_request_si_reporta() {
        // Positivo de control: pickle sobre datos de request SÍ reporta.
        String py = """
                import pickle
                payload = request.get_data()
                datos = pickle.loads(payload)
                """;
        assertTrue(reporta(py, "InsecureDeserializationPickle"),
                "Pickle sobre datos de request debe reportar InsecureDeserializationPickle");
    }

    // ───────────────────────── InsecureYamlLoad ─────────────────────────

    @Test void yaml_safe_load_no_reporta() {
        // rules.md: "No reporta yaml.safe_load(...)"
        String py = """
                import yaml
                with open("config.yaml") as f:
                    config = yaml.safe_load(f)
                """;
        assertFalse(reporta(py, "InsecureYamlLoad"),
                "yaml.safe_load no debe reportar InsecureYamlLoad");
    }

    @Test void yaml_load_con_safe_loader_no_reporta() {
        // rules.md: "No reporta yaml.load(..., Loader=yaml.SafeLoader) o yaml.CSafeLoader"
        String py = """
                import yaml
                with open("config.yaml") as f:
                    config = yaml.load(f, Loader=yaml.SafeLoader)
                    config_c = yaml.load(f, Loader=yaml.CSafeLoader)
                """;
        assertFalse(reporta(py, "InsecureYamlLoad"),
                "yaml.load con SafeLoader/CSafeLoader no debe reportar InsecureYamlLoad");
    }

    @Test void yaml_load_sin_safe_loader_si_reporta() {
        // Positivo de control: yaml.load() sin SafeLoader SÍ reporta.
        String py = """
                import yaml
                with open("config.yaml") as f:
                    config = yaml.load(f)
                """;
        assertTrue(reporta(py, "InsecureYamlLoad"),
                "yaml.load sin SafeLoader debe reportar InsecureYamlLoad");
    }

    // ───────────────────────── InsecureCookieConfig ─────────────────────────

    @Test void cookie_completa_con_samesite_lax_no_reporta() {
        // rules.md: "No reporta cookies con httponly=True, secure=True
        // y samesite='Lax' o samesite='Strict'"
        String py = """
                def emitir(response):
                    response.set_cookie("session", "abc123", httponly=True, secure=True, samesite="Lax")
                """;
        assertFalse(reporta(py, "InsecureCookieConfig"),
                "Una cookie completa con samesite=Lax no debe reportar InsecureCookieConfig");
    }

    @Test void cookie_completa_con_samesite_strict_no_reporta() {
        String py = """
                def emitir(response):
                    response.set_cookie("session", "abc123", httponly=True, secure=True, samesite="Strict")
                """;
        assertFalse(reporta(py, "InsecureCookieConfig"),
                "Una cookie completa con samesite=Strict no debe reportar InsecureCookieConfig");
    }

    @Test void cookie_sin_httponly_si_reporta() {
        // Positivo de control: cookie sin HttpOnly SÍ reporta.
        String py = """
                def emitir(response):
                    response.set_cookie("session", "abc123", secure=True, samesite="Lax")
                """;
        assertTrue(reporta(py, "InsecureCookieConfig"),
                "Una cookie sin HttpOnly debe reportar InsecureCookieConfig");
    }
}