import org.antlr.v4.runtime.CommonTokenStream;

/**
 * Interfaz de capacidad: regla que necesita acceso al token stream
 */
public interface TokenAwareRule {
    void setTokenStream(CommonTokenStream tokens);
}