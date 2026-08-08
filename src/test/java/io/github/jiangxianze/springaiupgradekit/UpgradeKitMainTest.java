package io.github.jiangxianze.springaiupgradekit;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class UpgradeKitMainTest {
    @TempDir
    Path directory;

    @Test
    void writesJsonAndPlan() throws Exception {
        Files.write(directory.resolve("build.gradle"),
                "implementation 'org.springframework.ai:spring-ai-advisors-vector-store'".getBytes(StandardCharsets.UTF_8));
        Path json = directory.resolve("reports/upgrade.json");
        Path plan = directory.resolve("reports/plan.md");
        int exit = new CommandLine(new UpgradeKitMain()).execute(directory.toString(), "--format", "json",
                "--output", json.toString(), "--write-plan", plan.toString());
        assertThat(exit).isEqualTo(2);
        assertThat(new String(Files.readAllBytes(json), StandardCharsets.UTF_8)).contains("SA2001");
        assertThat(new String(Files.readAllBytes(plan), StandardCharsets.UTF_8)).contains("## Dependencies");
    }

    @Test
    void cleanProjectReturnsZero() throws Exception {
        Files.write(directory.resolve("pom.xml"), "<project/>".getBytes(StandardCharsets.UTF_8));
        int exit = new CommandLine(new UpgradeKitMain()).execute(directory.toString());
        assertThat(exit).isZero();
    }
}
