import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SecurityRuleUtilTest {
    @Test void simpleName_identificador_valido() {
        assertEquals("foo", SecurityRuleUtil.simpleName("foo"));
    }
    @Test void simpleName_con_guion_es_nulo() {
        assertNull(SecurityRuleUtil.simpleName("foo-bar"));
    }
    @Test void stripQuotes_dobles() {
        assertEquals("hola", SecurityRuleUtil.stripQuotes("\"hola\""));
    }
    @Test void stripQuotes_triples() {
        assertEquals("hola", SecurityRuleUtil.stripQuotes("\"\"\"hola\"\"\""));
    }
    @Test void isStringOrBytesLiteral_prefijo_b() {
        assertTrue(SecurityRuleUtil.isStringOrBytesLiteral("b\"abc\""));
    }
}