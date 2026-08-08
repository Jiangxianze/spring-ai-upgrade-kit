package io.github.jiangxianze.springaiupgradekit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProjectScannerTest {
    @TempDir
    Path directory;

    @Test
    void findsDependencyConfigurationAndJavaMigrations() throws Exception {
        write("pom.xml", """
                <artifactId>spring-ai-advisors-vector-store</artifactId>
                <artifactId>spring-ai-autoconfigure-model-chat-memory-redis</artifactId>
                """);
        write("src/main/resources/application.properties", """
                spring.ai.openai.chat.internal-tool-execution-enabled=true
                spring.ai.chat.memory.redis.host=localhost
                """);
        write("src/main/java/App.java", """
                import org.springframework.ai.tool.execution.ToolExecutionEligibilityPredicate;
                class App { void run() { client.toolNames("weather"); options.N(1); } }
                """);

        ScanReport report = scan("2.0.1");

        assertThat(ids(report)).contains("SA2001", "SA2003", "SA2004", "SA2008", "SA2018", "SA2101", "SA2102");
    }

    @Test
    void reportsSpringBootAndJavaCompatibility() throws Exception {
        write("pom.xml", """
                <parent>
                  <artifactId>spring-boot-starter-parent</artifactId>
                  <version>3.5.2</version>
                </parent>
                <properties>
                  <spring-ai.version>2.0.1</spring-ai.version>
                  <java.version>11</java.version>
                </properties>
                """);
        assertThat(ids(scan("2.0.1"))).contains("SAK001", "SAK002");
    }

    @Test
    void doesNotReportCompatibilityWithoutSpringAi2() throws Exception {
        write("pom.xml", """
                <artifactId>spring-boot-starter-parent</artifactId>
                <version>3.5.2</version>
                <java.version>11</java.version>
                """);
        assertThat(ids(scan("2.0.1"))).doesNotContain("SAK001", "SAK002");
    }

    @Test
    void ignoresBuildOutputDirectories() throws Exception {
        write("target/generated/Bad.java", "class Bad { Object x = new FunctionCallback(); }");
        assertThat(scan("2.0.1").filesScanned()).isZero();
    }

    @Test
    void ignoresCommentOnlyMatches() throws Exception {
        write("src/main/java/App.java", "// client.toolNames(\"weather\");\nclass App {}\n");
        assertThat(ids(scan("2.0.1"))).doesNotContain("SA2008");
    }

    @Test
    void preservesLineNumbers() throws Exception {
        write("src/main/java/App.java", "package sample;\n\nclass App { Object x = FunctionCallingOptions.builder(); }\n");
        UpgradeFinding finding = scan("2.0.1").findings().stream()
                .filter(item -> item.ruleId().equals("SA2011")).findFirst().orElseThrow();
        assertThat(finding.line()).isEqualTo(3);
    }

    @Test
    void rejectsUnknownTarget() {
        assertThatThrownBy(() -> scan("3.0.0")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void missingInputFailsClearly() {
        assertThatThrownBy(() -> new ProjectScanner().scan(List.of(directory.resolve("missing")), "2.0.1"))
                .isInstanceOf(java.io.IOException.class).hasMessageContaining("does not exist");
    }

    private ScanReport scan(String target) throws Exception {
        return new ProjectScanner().scan(List.of(directory), target);
    }

    private List<String> ids(ScanReport report) {
        return report.findings().stream().map(UpgradeFinding::ruleId).toList();
    }

    private void write(String relative, String content) throws Exception {
        Path file = directory.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
