package io.github.jiangxianze.springaiupgradekit;

public enum Severity {
    INFO(0),
    WARNING(1),
    ERROR(2);

    private final int rank;

    Severity(int rank) {
        this.rank = rank;
    }

    public boolean atLeast(Severity threshold) {
        return rank >= threshold.rank;
    }
}
