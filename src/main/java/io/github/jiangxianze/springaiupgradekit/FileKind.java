package io.github.jiangxianze.springaiupgradekit;

import java.nio.file.Path;
import java.util.Locale;

public enum FileKind {
    JAVA,
    BUILD,
    CONFIG,
    SQL;

    public static FileKind from(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".java") || name.endsWith(".kt")) return JAVA;
        if (name.equals("pom.xml") || name.equals("build.gradle") || name.equals("build.gradle.kts")) return BUILD;
        if (name.endsWith(".properties") || name.endsWith(".yml") || name.endsWith(".yaml")) return CONFIG;
        if (name.endsWith(".sql")) return SQL;
        return null;
    }
}
