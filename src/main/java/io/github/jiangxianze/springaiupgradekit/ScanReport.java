package io.github.jiangxianze.springaiupgradekit;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record ScanReport(
        String targetVersion,
        int filesScanned,
        int rulesEnabled,
        List<UpgradeFinding> findings,
        Map<Severity, Long> counts) {

    public ScanReport(String targetVersion, int filesScanned, int rulesEnabled, List<UpgradeFinding> findings) {
        this(targetVersion, filesScanned, rulesEnabled, List.copyOf(findings), count(findings));
    }

    private static Map<Severity, Long> count(List<UpgradeFinding> findings) {
        Map<Severity, Long> result = new EnumMap<>(Severity.class);
        for (Severity severity : Severity.values()) {
            result.put(severity, findings.stream().filter(f -> f.severity() == severity).count());
        }
        return result;
    }

    public boolean fails(Severity threshold) {
        return findings.stream().anyMatch(finding -> finding.severity().atLeast(threshold));
    }
}
