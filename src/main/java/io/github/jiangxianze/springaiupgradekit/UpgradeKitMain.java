package io.github.jiangxianze.springaiupgradekit;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(
        name = "spring-ai-upgrade-kit",
        mixinStandardHelpOptions = true,
        version = "Spring AI Upgrade Kit 0.1.0",
        description = "Find Spring AI 1.x APIs and configuration that need attention before a 2.x upgrade.")
public final class UpgradeKitMain implements Callable<Integer> {

    @Parameters(arity = "0..*", paramLabel = "PATH", description = "Project directory or source/build file")
    private List<Path> paths = new ArrayList<>();

    @Option(names = "--target", defaultValue = "2.0.1", description = "Target version: 2.0.0 or 2.0.1")
    private String target;

    @Option(names = "--format", defaultValue = "text", description = "Report format: text, json, or sarif")
    private String format;

    @Option(names = "--output", description = "Write the report to this file")
    private Path output;

    @Option(names = "--write-plan", description = "Write an actionable Markdown migration checklist")
    private Path planOutput;

    @Option(names = "--fail-on", defaultValue = "error", description = "CI threshold: info, warning, or error")
    private String failOn;

    @Option(names = "--list-rules", description = "List enabled rules without scanning")
    private boolean listRules;

    @Override
    public Integer call() throws Exception {
        validateTarget();
        if (listRules) {
            printRules();
            return 0;
        }
        List<Path> inputs = paths.isEmpty() ? Collections.singletonList(java.nio.file.Paths.get("."))
                : Collections.unmodifiableList(new ArrayList<>(paths));
        ScanReport report = new ProjectScanner().scan(inputs, target);
        OutputFormat outputFormat = parse(OutputFormat.class, format, "format");
        String rendered = ReportRenderer.render(report, outputFormat);
        writeOrPrint(output, rendered);
        if (planOutput != null) write(planOutput, UpgradePlanWriter.render(report));
        Severity threshold = parse(Severity.class, failOn, "fail-on threshold");
        return report.fails(threshold) ? 2 : 0;
    }

    private void validateTarget() {
        if (!Arrays.asList("2.0.0", "2.0.1").contains(target)) {
            throw new CommandLine.ParameterException(new CommandLine(this),
                    "Unsupported --target " + target + "; choose 2.0.0 or 2.0.1");
        }
    }

    private void printRules() {
        System.out.println("ID      Target  Severity  Category       Migration");
        RuleCatalog.rules().stream().filter(rule -> rule.appliesTo(target)).forEach(rule ->
                System.out.printf("%-7s %-7s %-9s %-14s %s%n", rule.id(), rule.targetVersion(),
                        rule.severity(), rule.category(), rule.replacement()));
        System.out.println("SAK001  2.0.x   ERROR     COMPATIBILITY Spring Boot must be 4.0.x or 4.1.x.");
        System.out.println("SAK002  2.0.x   ERROR     COMPATIBILITY Java must be 17 or later.");
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String value, String label) {
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown " + label + ": " + value, exception);
        }
    }

    private static void writeOrPrint(Path destination, String content) throws Exception {
        if (destination == null) System.out.print(content);
        else write(destination, content);
    }

    private static void write(Path destination, String content) throws Exception {
        Path parent = destination.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.write(destination, content.getBytes(StandardCharsets.UTF_8));
    }

    public static void main(String[] args) {
        System.exit(new CommandLine(new UpgradeKitMain()).execute(args));
    }
}
