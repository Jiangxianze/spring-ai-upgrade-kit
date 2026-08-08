package io.github.jiangxianze.springaiupgradekit;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class UpgradeKitMainTest {
    @TempDir
    Path directory;

    @Test
    void writesJsonAndPlan() throws Exception {
        Files.writeString(directory.resolve("build.gradle"), "implementation 'org.springframework.ai:spring-ai-advisors-vector-store'");
        Path json = directory.resolve("reports/upgrade.json");
        Path plan = directory.resolve("reports/plan.md");
        int exit = new CommandLine(new UpgradeKitMain()).execute(directory.toString(), "--format", "json",
                "--output", json.toString(), "--write-plan", plan.toString());
        assertThat(exit).isEqualTo(2);
        assertThat(Files.readString(json)).contains("SA2001");
        assertThat(Files.readString(plan)).contains("## Dependencies");
    }

    @Test
    void cleanProjectReturnsZero() throws Exception {
        Files.writeString(directory.resolve("pom.xml"), "<project/>");
        int exit = new CommandLine(new UpgradeKitMain()).execute(directory.toString());
        assertThat(exit).isZero();
    }
}
