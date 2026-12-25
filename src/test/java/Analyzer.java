import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class Analyzer {

    private Analyzer() { }

    static List<Issue> runSource(String py) {
        CharStream input = CharStreams.fromString(py);
        return analizar(input);
    }

    static List<Issue> run(String archivo) throws Exception {
        CharStream input = CharStreams.fromPath(Path.of(archivo), StandardCharsets.UTF_8);
        return analizar(input);
    }

    private static List<Issue> analizar(CharStream input) {
        PythonLexer lexer = new PythonLexer(input);
        lexer.removeErrorListeners();

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        PythonParser parser = new PythonParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> rec, Object sym,
                                    int line, int col,
                                    String msg, RecognitionException e) {
                throw new IllegalStateException("Error de sintaxis en linea " + line + ": " + msg);
            }
        });

        ParseTree tree = parser.file_input();

        List<Issue> issues = new ArrayList<>();
        for (var rule : reglas()) {
            ParseTreeWalker.DEFAULT.walk(rule, tree);
            issues.addAll(rule.getIssues());
        }
        issues.sort(Comparator.comparing(Issue::severity).thenComparingInt(Issue::line));
        return issues;
    }

    /** Instancia las mismas 32 reglas que registra RulesListener (ver src/RulesListener.java:17-48). */
    private static List<AnalysisRule> reglas() {
        return List.of(
                new HardcodedCredentialsRule(),
                new SQLInjectionConcatRule(),
                new InsecureDeserializationPickleRule(),
                new InsecureYamlLoadRule(),
                new InsecureCookieConfigRule(),
                new WeakHashAlgorithmRule(),
                new InsecureRandomForSecretsRule(),
                new WeakCryptographyModeRule(),
                new HardcodedCryptoKeyRule(),
                new InsecurePasswordHashingRule(),
                new JWTWeakConfigurationRule(),
                new TLSVerificationDisabledRule(),
                new InsecureHttpUsageRule(),
                new RequestsWithoutTimeoutRule(),
                new BasicAuthOverHttpRule(),
                new OpenRedirectRule(),
                new PathTraversalRule(),
                new FileOverwriteRiskRule(),
                new InsecureTempFileUsageRule(),
                new UnsafeArchiveExtractionRule(),
                new UnsafeFilePermissionsRule(),
                new DangerousFileDeleteRule(),
                new DeepNestingRule(),
                new CyclomaticComplexityRule(),
                new LongMethodRule(),
                new MagicNumbersRule(),
                new TodoCommentsRule(),
                new CodeDuplicationRule(),
                new LongParameterListRule(),
                new GlobalVariableRule(),
                new UnusedImportsRule(),
                new DeadCodeRule()
        );
    }
}