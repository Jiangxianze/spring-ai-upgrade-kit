package io.github.jiangxianze.springaiupgradekit;

import java.util.Set;
import java.util.Collections;
import java.util.HashSet;
import java.util.regex.Pattern;

public final class MigrationRule {
    private final String id;
    private final String targetVersion;
    private final Category category;
    private final Severity severity;
    private final Set<FileKind> fileKinds;
    private final Pattern pattern;
    private final String message;
    private final String replacement;
    private final String reference;

    public MigrationRule(String id, String targetVersion, Category category, Severity severity,
            Set<FileKind> fileKinds, Pattern pattern, String message, String replacement, String reference) {
        this.id = id;
        this.targetVersion = targetVersion;
        this.category = category;
        this.severity = severity;
        this.fileKinds = Collections.unmodifiableSet(new HashSet<>(fileKinds));
        this.pattern = pattern;
        this.message = message;
        this.replacement = replacement;
        this.reference = reference;
    }

    public String id() { return id; }
    public String targetVersion() { return targetVersion; }
    public Category category() { return category; }
    public Severity severity() { return severity; }
    public Set<FileKind> fileKinds() { return fileKinds; }
    public Pattern pattern() { return pattern; }
    public String message() { return message; }
    public String replacement() { return replacement; }
    public String reference() { return reference; }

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
