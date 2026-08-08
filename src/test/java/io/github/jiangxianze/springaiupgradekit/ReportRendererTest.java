package io.github.jiangxianze.springaiupgradekit;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class ReportRendererTest {
    private final UpgradeFinding finding = new UpgradeFinding(
            "SA2009", "2.0.0", Category.JAVA_API, Severity.ERROR, "src/App.java", 7,
            "ToolCallAdvisor.builder()", "ToolCallAdvisor was renamed.", "Use ToolCallingAdvisor.", RuleCatalog.UPGRADE_NOTES);
    private final ScanReport report = new ScanReport("2.0.1", 3, 40, Collections.singletonList(finding));

    @Test
    void textContainsActionableLocation() throws Exception {
        assertThat(ReportRenderer.render(report, OutputFormat.TEXT))
                .contains("ERROR SA2009 src/App.java:7", "Migrate: Use ToolCallingAdvisor.");
    }

    @Test
    void jsonIsMachineReadable() throws Exception {
        JsonNode root = ReportRenderer.JSON.readTree(ReportRenderer.render(report, OutputFormat.JSON));
        assertThat(root.path("findings").get(0).path("ruleId").asText()).isEqualTo("SA2009");
    }

    @Test
    void sarifContainsRuleAndLocation() throws Exception {
        JsonNode root = ReportRenderer.JSON.readTree(ReportRenderer.render(report, OutputFormat.SARIF));
        JsonNode run = root.path("runs").get(0);
        assertThat(run.path("tool").path("driver").path("rules").get(0).path("id").asText()).isEqualTo("SA2009");
        assertThat(run.path("results").get(0).path("locations").get(0)
                .path("physicalLocation").path("region").path("startLine").asInt()).isEqualTo(7);
    }

    @Test
    void reportUsesSeverityThreshold() {
        assertThat(report.fails(Severity.ERROR)).isTrue();
        assertThat(new ScanReport("2.0.1", 1, 40, Collections.<UpgradeFinding>emptyList())
                .fails(Severity.INFO)).isFalse();
    }
}
