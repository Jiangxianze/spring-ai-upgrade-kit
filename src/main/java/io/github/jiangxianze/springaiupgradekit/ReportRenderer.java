package io.github.jiangxianze.springaiupgradekit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReportRenderer {
    static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private ReportRenderer() {
    }

    public static String render(ScanReport report, OutputFormat format) throws JsonProcessingException {
        return switch (format) {
            case TEXT -> text(report);
            case JSON -> JSON.writeValueAsString(report) + "\n";
            case SARIF -> JSON.writeValueAsString(sarif(report)) + "\n";
        };
    }

    private static String text(ScanReport report) {
        StringBuilder result = new StringBuilder();
        result.append("Spring AI Upgrade Kit: target ").append(report.targetVersion())
                .append(", ").append(report.filesScanned()).append(" files, ")
                .append(report.rulesEnabled()).append(" rules, ")
                .append(report.findings().size()).append(" findings")
                .append(" (error ").append(report.counts().get(Severity.ERROR))
                .append(", warning ").append(report.counts().get(Severity.WARNING))
                .append(", info ").append(report.counts().get(Severity.INFO)).append(")\n");
        for (UpgradeFinding finding : report.findings()) {
            result.append("%s %s %s:%d [%s]%n".formatted(
                    finding.severity(), finding.ruleId(), finding.path(), finding.line(), finding.category()));
            result.append("  ").append(finding.message()).append('\n');
            result.append("  Migrate: ").append(finding.replacement()).append('\n');
        }
        return result.toString();
    }

    private static Map<String, Object> sarif(ScanReport report) {
        Map<String, Map<String, Object>> ruleMap = new LinkedHashMap<>();
        List<Map<String, Object>> results = new ArrayList<>();
        for (UpgradeFinding finding : report.findings()) {
            ruleMap.putIfAbsent(finding.ruleId(), Map.of(
                    "id", finding.ruleId(),
                    "shortDescription", Map.of("text", finding.message()),
                    "helpUri", finding.reference(),
                    "help", Map.of("text", finding.replacement())));
            results.add(Map.of(
                    "ruleId", finding.ruleId(),
                    "level", sarifLevel(finding.severity()),
                    "message", Map.of("text", finding.message() + " " + finding.replacement()),
                    "locations", List.of(Map.of("physicalLocation", Map.of(
                            "artifactLocation", Map.of("uri", finding.path()),
                            "region", Map.of("startLine", Math.max(1, finding.line())))))));
        }
        Map<String, Object> driver = new LinkedHashMap<>();
        driver.put("name", "Spring AI Upgrade Kit");
        driver.put("version", "0.1.0");
        driver.put("informationUri", "https://github.com/Jiangxianze/spring-ai-upgrade-kit");
        driver.put("rules", new ArrayList<>(ruleMap.values()));
        return Map.of(
                "version", "2.1.0",
                "$schema", "https://json.schemastore.org/sarif-2.1.0.json",
                "runs", List.of(Map.of(
                        "tool", Map.of("driver", driver),
                        "results", results)));
    }

    private static String sarifLevel(Severity severity) {
        return switch (severity) {
            case ERROR -> "error";
            case WARNING -> "warning";
            case INFO -> "note";
        };
    }
}
