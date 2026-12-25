import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.Arrays;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Orquesta las reglas y genera el reporte.
 * Cada regla recorre el árbol de forma independiente con ParseTreeWalker.
 */
public class RulesListener {

    private final List<AnalysisRule> rules = List.of(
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

    public void analyze(ParseTree tree, CommonTokenStream tokens) {
        for (AnalysisRule r : rules) {
            // TodoCommentsRule necesita acceso a los tokens para leer comentarios
            if (r instanceof TodoCommentsRule) {
                ((TodoCommentsRule) r).setTokenStream(tokens);
            }
            ParseTreeWalker.DEFAULT.walk(r, tree);
        }
    }

    private List<Issue> issues() {
        return rules.stream()
                .flatMap(r -> r.getIssues().stream())
                .sorted(Comparator.comparing(Issue::severity).thenComparingInt(Issue::line))
                .toList();
    }

    // ── Reporte en consola ────────────────────────────────────────────────

    private static final String SEP = "─".repeat(70);

    public int report() {
        var issues = issues();
        System.out.println(SEP);
        if (issues.isEmpty()) {
            System.out.println("OK: Sin incidencias detectadas.");
            System.out.println("Deuda técnica total: 0min");
        } else {
            issues.forEach(i -> System.out.println("  " + i));
            System.out.println(SEP);

            var counts = issues.stream()
                    .collect(Collectors.groupingBy(Issue::severity, Collectors.counting()));
            System.out.print("  Total: " + issues.size() + "  |  ");
            Arrays.stream(Severity.values())
                    .filter(counts::containsKey)
                    .forEach(s -> System.out.print(s + ": " + counts.get(s) + "  "));
            System.out.println();
            
            // Calcular deuda técnica total
            int totalMinutes = issues.stream()
                    .mapToInt(Issue::getEstimatedMinutes)
                    .sum();
            System.out.println("  Deuda técnica total: " + Issue.formatMinutesToTime(totalMinutes));
        }
        System.out.println(SEP);
        // Exit code: 1 si hay CRITICAL o HIGH, 0 si no
        return issues.stream().anyMatch(i -> i.severity().ordinal() < Severity.MEDIUM.ordinal()) ? 1 : 0;
    }
}