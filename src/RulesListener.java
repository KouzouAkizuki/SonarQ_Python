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

    private final List<AnalysisRule> rules = RuleFactory.create();

    public void analyze(ParseTree tree, CommonTokenStream tokens) {
        for (AnalysisRule r : rules) {
            if (r instanceof TokenAwareRule ta) {
                ta.setTokenStream(tokens);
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
        return report(System.out);
    }

    public int report(java.io.PrintStream out) {
        var issues = issues();
        out.println(SEP);
        if (issues.isEmpty()) {
            out.println("OK: Sin incidencias detectadas.");
            out.println("Deuda técnica total: 0min");
        } else {
            issues.forEach(i -> out.println("  " + i));
            out.println(SEP);

            var counts = issues.stream()
                    .collect(Collectors.groupingBy(Issue::severity, Collectors.counting()));
            out.print("  Total: " + issues.size() + "  |  ");
            Arrays.stream(Severity.values())
                    .filter(counts::containsKey)
                    .forEach(s -> out.print(s + ": " + counts.get(s) + "  "));
            out.println();
            
            // Calcular deuda técnica total
            int totalMinutes = issues.stream()
                    .mapToInt(Issue::getEstimatedMinutes)
                    .sum();
            out.println("  Deuda técnica total: " + Issue.formatMinutesToTime(totalMinutes));
        }
        out.println(SEP);
        // Exit code: 1 si hay CRITICAL o HIGH, 0 si no
        return issues.stream().anyMatch(i -> i.severity().ordinal() < Severity.MEDIUM.ordinal()) ? 1 : 0;
    }
}