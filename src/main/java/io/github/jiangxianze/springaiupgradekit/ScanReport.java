package io.github.jiangxianze.springaiupgradekit;

import java.util.EnumMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class ScanReport {
    private final String targetVersion;
    private final int filesScanned;
    private final int rulesEnabled;
    private final List<UpgradeFinding> findings;
    private final Map<Severity, Long> counts;

    public ScanReport(String targetVersion, int filesScanned, int rulesEnabled, List<UpgradeFinding> findings) {
        this.targetVersion = targetVersion;
        this.filesScanned = filesScanned;
        this.rulesEnabled = rulesEnabled;
        this.findings = Collections.unmodifiableList(new ArrayList<>(findings));
        this.counts = Collections.unmodifiableMap(count(findings));
    }

    public String getTargetVersion() { return targetVersion; }
    public int getFilesScanned() { return filesScanned; }
    public int getRulesEnabled() { return rulesEnabled; }
    public List<UpgradeFinding> getFindings() { return findings; }
    public Map<Severity, Long> getCounts() { return counts; }
    public String targetVersion() { return targetVersion; }
    public int filesScanned() { return filesScanned; }
    public int rulesEnabled() { return rulesEnabled; }
    public List<UpgradeFinding> findings() { return findings; }
    public Map<Severity, Long> counts() { return counts; }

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
