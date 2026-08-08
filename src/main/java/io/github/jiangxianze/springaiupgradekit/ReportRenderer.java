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
        switch (format) {
            case TEXT: return text(report);
            case JSON: return JSON.writeValueAsString(report) + "\n";
            case SARIF: return JSON.writeValueAsString(sarif(report)) + "\n";
            default: throw new IllegalArgumentException("unsupported format: " + format);
        }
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
            result.append(String.format("%s %s %s:%d [%s]%n",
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
            if (!ruleMap.containsKey(finding.ruleId())) {
                Map<String, Object> rule = new LinkedHashMap<>();
                rule.put("id", finding.ruleId());
                rule.put("shortDescription", singletonMap("text", finding.message()));
                rule.put("helpUri", finding.reference());
                rule.put("help", singletonMap("text", finding.replacement()));
                ruleMap.put(finding.ruleId(), rule);
            }
            Map<String, Object> physicalLocation = new LinkedHashMap<>();
            physicalLocation.put("artifactLocation", singletonMap("uri", finding.path()));
            physicalLocation.put("region", singletonMap("startLine", Math.max(1, finding.line())));
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("ruleId", finding.ruleId());
            result.put("level", sarifLevel(finding.severity()));
            result.put("message", singletonMap("text", finding.message() + " " + finding.replacement()));
            result.put("locations", java.util.Collections.singletonList(singletonMap("physicalLocation", physicalLocation)));
            results.add(result);
        }
        Map<String, Object> driver = new LinkedHashMap<>();
        driver.put("name", "Spring AI Upgrade Kit");
        driver.put("version", "0.1.0");
        driver.put("informationUri", "https://github.com/Jiangxianze/spring-ai-upgrade-kit");
        driver.put("rules", new ArrayList<>(ruleMap.values()));
        Map<String, Object> run = new LinkedHashMap<>();
        run.put("tool", singletonMap("driver", driver));
        run.put("results", results);
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("version", "2.1.0");
        root.put("$schema", "https://json.schemastore.org/sarif-2.1.0.json");
        root.put("runs", java.util.Collections.singletonList(run));
        return root;
    }

    private static Map<String, Object> singletonMap(String key, Object value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(key, value);
        return map;
    }

    private static String sarifLevel(Severity severity) {
        switch (severity) {
            case ERROR: return "error";
            case WARNING: return "warning";
            case INFO: return "note";
            default: throw new IllegalArgumentException("unsupported severity: " + severity);
        }
    }
}
