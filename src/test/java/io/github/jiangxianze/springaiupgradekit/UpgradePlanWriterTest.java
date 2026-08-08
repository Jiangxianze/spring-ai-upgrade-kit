package io.github.jiangxianze.springaiupgradekit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class UpgradePlanWriterTest {
    @Test
    void groupsChecklistByCategory() {
        UpgradeFinding finding = new UpgradeFinding("SA2001", "2.0.0", Category.DEPENDENCY, Severity.ERROR,
                "pom.xml", 12, "old", "renamed", "Use the new artifact.", RuleCatalog.UPGRADE_NOTES);
        String plan = UpgradePlanWriter.render(new ScanReport("2.0.1", 1, 40, Collections.singletonList(finding)));
        assertThat(plan).contains("# Spring AI 2.0.1 migration plan", "## Dependencies", "- [ ] **SA2001** `pom.xml:12`");
    }

    @Test
    void alwaysAddsVerificationSteps() {
        String plan = UpgradePlanWriter.render(new ScanReport("2.0.1", 0, 40,
                Collections.<UpgradeFinding>emptyList()));
        assertThat(plan).contains("## Verification", "Re-run this scanner");
    }
}
