package io.github.jiangxianze.springaiupgradekit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.Collectors;

public final class ProjectScanner {
    private static final Set<String> IGNORED_DIRECTORIES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(".git", ".gradle", ".idea", "target", "build", "node_modules", "out")));

    private final List<MigrationRule> catalog;

    public ProjectScanner() {
        this(RuleCatalog.rules());
    }

    ProjectScanner(List<MigrationRule> catalog) {
        this.catalog = Collections.unmodifiableList(new ArrayList<>(catalog));
    }

    public ScanReport scan(List<Path> inputs, String targetVersion) throws IOException {
        if (!Arrays.asList("2.0.0", "2.0.1").contains(targetVersion)) {
            throw new IllegalArgumentException("Supported targets are 2.0.0 and 2.0.1");
        }
        List<Path> files = discover(inputs);
        List<MigrationRule> enabled = catalog.stream().filter(rule -> rule.appliesTo(targetVersion))
                .collect(Collectors.toList());
        List<UpgradeFinding> findings = new ArrayList<>();
        List<SourceFile> sources = new ArrayList<>();
        Path displayRoot = displayRoot(inputs);

        for (Path file : files) {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            String display = display(displayRoot, file);
            sources.add(new SourceFile(file, display, lines));
            FileKind kind = FileKind.from(file);
            for (int index = 0; index < lines.size(); index++) {
                String line = lines.get(index);
                if (ignorableLine(line)) continue;
                for (MigrationRule rule : enabled) {
                    if (!rule.fileKinds().contains(kind)) continue;
                    Matcher matcher = rule.pattern().matcher(line);
                    if (matcher.find()) {
                        findings.add(finding(rule, display, index + 1, line));
                    }
                }
            }
        }

        findings.addAll(CompatibilityAnalyzer.analyze(sources, targetVersion));
        findings.sort(Comparator.comparing(UpgradeFinding::path)
                .thenComparingInt(UpgradeFinding::line)
                .thenComparing(UpgradeFinding::ruleId));
        return new ScanReport(targetVersion, files.size(), enabled.size() + 2, findings);
    }

    private static UpgradeFinding finding(MigrationRule rule, String path, int line, String source) {
        return new UpgradeFinding(rule.id(), rule.targetVersion(), rule.category(), rule.severity(), path, line,
                evidence(source), rule.message(), rule.replacement(), rule.reference());
    }

    private static List<Path> discover(List<Path> requested) throws IOException {
        List<Path> inputs = requested == null || requested.isEmpty()
                ? Collections.singletonList(java.nio.file.Paths.get(".")) : requested;
        Set<Path> unique = new HashSet<>();
        for (Path input : inputs) {
            Path normalized = input.toAbsolutePath().normalize();
            if (!Files.exists(normalized)) throw new IOException("Input does not exist: " + input);
            if (Files.isRegularFile(normalized)) {
                if (FileKind.from(normalized) != null) unique.add(normalized);
                continue;
            }
            try (Stream<Path> stream = Files.walk(normalized)) {
                stream.filter(Files::isRegularFile)
                        .filter(path -> FileKind.from(path) != null)
                        .filter(path -> !ignored(path, normalized))
                        .map(Path::toAbsolutePath)
                        .map(Path::normalize)
                        .forEach(unique::add);
            }
        }
        return unique.stream().sorted().collect(Collectors.toList());
    }

    private static boolean ignored(Path path, Path root) {
        Path relative = root.relativize(path);
        for (Path part : relative) {
            if (IGNORED_DIRECTORIES.contains(part.toString())) return true;
        }
        return false;
    }

    private static Path displayRoot(List<Path> requested) {
        if (requested != null && requested.size() == 1) {
            Path path = requested.get(0).toAbsolutePath().normalize();
            return Files.isDirectory(path) ? path : path.getParent();
        }
        return java.nio.file.Paths.get("").toAbsolutePath().normalize();
    }

    private static String display(Path root, Path file) {
        try {
            return root.relativize(file).toString().replace('\\', '/');
        } catch (IllegalArgumentException exception) {
            return file.toString().replace('\\', '/');
        }
    }

    private static boolean ignorableLine(String line) {
        String trimmed = line.trim();
        return trimmed.isEmpty() || trimmed.startsWith("//") || trimmed.startsWith("#")
                || trimmed.startsWith("<!--") || trimmed.startsWith("*");
    }

    private static String evidence(String line) {
        String compact = line.trim().replaceAll("\\s+", " ");
        return compact.length() <= 180 ? compact : compact.substring(0, 177) + "...";
    }

    static final class SourceFile {
        private final Path file;
        private final String displayPath;
        private final List<String> lines;

        SourceFile(Path file, String displayPath, List<String> lines) {
            this.file = file;
            this.displayPath = displayPath;
            this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
        }

        Path file() { return file; }
        String displayPath() { return displayPath; }
        List<String> lines() { return lines; }

        String content() {
            return String.join("\n", lines);
        }
    }
}

final class CompatibilityAnalyzer {
    private static final Pattern SPRING_AI_2 = Pattern.compile(
            "(?s)(<spring-ai\\.version>\\s*2\\.|spring-ai-bom.{0,250}<version>\\s*2\\.|spring-ai-bom[^\\n]{0,100}[\"':]2\\.)");
    private static final Pattern BOOT_3 = Pattern.compile(
            "(?s)(spring-boot-starter-parent.{0,250}<version>\\s*3\\.|org\\.springframework\\.boot[^\\n]{0,150}(version\\s*)?[\"']3\\.)");
    private static final Pattern OLD_JAVA = Pattern.compile(
            "<java\\.version>\\s*(?:8|9|10|11|12|13|14|15|16)\\s*</java\\.version>|JavaVersion\\.VERSION_(?:1_8|9|10|11|12|13|14|15|16)\\b|sourceCompatibility\\s*=.*(?:VERSION_)?(?:1_8|11)\\b");

    private CompatibilityAnalyzer() {
    }

    static List<UpgradeFinding> analyze(List<ProjectScanner.SourceFile> sources, String targetVersion) {
        List<ProjectScanner.SourceFile> buildFiles = sources.stream()
                .filter(source -> FileKind.from(source.file()) == FileKind.BUILD).collect(Collectors.toList());
        String allBuilds = buildFiles.stream().map(ProjectScanner.SourceFile::content).reduce("", (a, b) -> a + "\n" + b);
        if (!SPRING_AI_2.matcher(allBuilds).find()) return Collections.emptyList();

        List<UpgradeFinding> findings = new ArrayList<>();
        for (ProjectScanner.SourceFile source : buildFiles) {
            addMatches(findings, source, BOOT_3, "SAK001", targetVersion, Severity.ERROR,
                    "Spring AI 2.0.x supports Spring Boot 4.0.x and 4.1.x, but this project still declares Spring Boot 3.x.",
                    "Upgrade Spring Boot to a compatible 4.0.x or 4.1.x release and follow the Spring Boot migration guide.");
            addMatches(findings, source, OLD_JAVA, "SAK002", targetVersion, Severity.ERROR,
                    "Spring AI 2.0 requires Java 17 or later, but this build declares an older Java level.",
                    "Set the project toolchain/release to Java 17 or later; Java 21 is the recommended LTS baseline.");
        }
        return findings;
    }

    private static void addMatches(List<UpgradeFinding> findings, ProjectScanner.SourceFile source, Pattern pattern,
            String id, String targetVersion, Severity severity, String message, String replacement) {
        for (int index = 0; index < source.lines().size(); index++) {
            String line = source.lines().get(index);
            if (pattern.matcher(line).find()) {
                findings.add(new UpgradeFinding(id, targetVersion, Category.COMPATIBILITY, severity,
                        source.displayPath(), index + 1, line.trim(), message, replacement,
                        "https://docs.spring.io/spring-ai/reference/getting-started.html"));
                return;
            }
        }
        Matcher whole = pattern.matcher(source.content());
        if (whole.find()) {
            int line = 1 + (int) source.content().substring(0, whole.start()).chars().filter(c -> c == '\n').count();
            String evidence = source.lines().get(Math.min(line - 1, source.lines().size() - 1)).trim();
            findings.add(new UpgradeFinding(id, targetVersion, Category.COMPATIBILITY, severity,
                    source.displayPath(), line, evidence, message, replacement,
                    "https://docs.spring.io/spring-ai/reference/getting-started.html"));
        }
    }
}
