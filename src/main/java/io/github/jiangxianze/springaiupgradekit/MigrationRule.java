package io.github.jiangxianze.springaiupgradekit;

import java.util.Set;
import java.util.regex.Pattern;

public record MigrationRule(
        String id,
        String targetVersion,
        Category category,
        Severity severity,
        Set<FileKind> fileKinds,
        Pattern pattern,
        String message,
        String replacement,
        String reference) {

    public MigrationRule {
        fileKinds = Set.copyOf(fileKinds);
    }

    public boolean appliesTo(String requestedTarget) {
        return versionNumber(targetVersion) <= versionNumber(requestedTarget);
    }

    private static int versionNumber(String value) {
        String[] parts = value.split("\\.");
        return Integer.parseInt(parts[0]) * 10_000
                + Integer.parseInt(parts[1]) * 100
                + Integer.parseInt(parts[2]);
    }
}
