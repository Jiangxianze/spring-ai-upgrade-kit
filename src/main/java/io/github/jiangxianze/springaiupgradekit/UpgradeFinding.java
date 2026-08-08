package io.github.jiangxianze.springaiupgradekit;

public final class UpgradeFinding {
    private final String ruleId;
    private final String targetVersion;
    private final Category category;
    private final Severity severity;
    private final String path;
    private final int line;
    private final String evidence;
    private final String message;
    private final String replacement;
    private final String reference;

    public UpgradeFinding(String ruleId, String targetVersion, Category category, Severity severity,
            String path, int line, String evidence, String message, String replacement, String reference) {
        this.ruleId = ruleId;
        this.targetVersion = targetVersion;
        this.category = category;
        this.severity = severity;
        this.path = path;
        this.line = line;
        this.evidence = evidence;
        this.message = message;
        this.replacement = replacement;
        this.reference = reference;
    }

    public String ruleId() { return ruleId; }
    public String targetVersion() { return targetVersion; }
    public Category category() { return category; }
    public Severity severity() { return severity; }
    public String path() { return path; }
    public int line() { return line; }
    public String evidence() { return evidence; }
    public String message() { return message; }
    public String replacement() { return replacement; }
    public String reference() { return reference; }
    public String getRuleId() { return ruleId; }
    public String getTargetVersion() { return targetVersion; }
    public Category getCategory() { return category; }
    public Severity getSeverity() { return severity; }
    public String getPath() { return path; }
    public int getLine() { return line; }
    public String getEvidence() { return evidence; }
    public String getMessage() { return message; }
    public String getReplacement() { return replacement; }
    public String getReference() { return reference; }
}
