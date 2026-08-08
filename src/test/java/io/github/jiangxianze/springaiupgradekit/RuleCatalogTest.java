package io.github.jiangxianze.springaiupgradekit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class RuleCatalogTest {
    @Test
    void hasBroadMigrationCoverage() {
        assertThat(RuleCatalog.rules()).hasSizeGreaterThanOrEqualTo(35);
    }

    @Test
    void ruleIdsAreStableAndUnique() {
        List<String> ids = RuleCatalog.rules().stream().map(MigrationRule::id).collect(Collectors.toList());
        assertThat(new HashSet<>(ids)).hasSameSizeAs(ids);
    }

    @Test
    void target200Excludes201Rules() {
        assertThat(RuleCatalog.rules().stream().filter(rule -> rule.appliesTo("2.0.0")))
                .noneMatch(rule -> rule.id().startsWith("SA21"));
    }

    @Test
    void target201Includes201Rules() {
        assertThat(RuleCatalog.rules().stream().filter(rule -> rule.appliesTo("2.0.1")))
                .anyMatch(rule -> rule.id().equals("SA2101"));
    }
}
