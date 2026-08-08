package io.github.jiangxianze.springaiupgradekit;

public record UpgradeFinding(
        String ruleId,
        String targetVersion,
        Category category,
        Severity severity,
        String path,
        int line,
        String evidence,
        String message,
        String replacement,
        String reference) {
}
