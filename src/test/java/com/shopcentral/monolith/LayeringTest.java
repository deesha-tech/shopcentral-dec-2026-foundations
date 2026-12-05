package com.shopcentral.monolith;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 3: dependencies point inward. A test that reads the source files and checks each import against the
 * rules of the four roles. TST-01 replaces it with ArchUnit; the rules stay the same.
 */
class LayeringTest {

    private static final Path SOURCES = Path.of("src/main/java/com/shopcentral/monolith");
    private static final String ROOT_PACKAGE = "com.shopcentral.monolith.";

    /** For each role, the roles it must not import. */
    private static final Map<String, Set<String>> FORBIDDEN_ROLES = Map.of(
            "domain", Set.of("application", "infrastructure", "api"),
            "application", Set.of("infrastructure", "api"),
            "infrastructure", Set.of("api"));

    /** For each role, the technical packages it must not import. */
    private static final Map<String, List<String>> FORBIDDEN_TECHNOLOGY = Map.of(
            "domain", List.of("com.sun.net.httpserver", "tools.jackson", "java.sql", ROOT_PACKAGE + "shared.http"),
            "application", List.of("com.sun.net.httpserver", "tools.jackson", "java.sql", ROOT_PACKAGE + "shared.http"));

    @Test
    void everyImportPointsInward() {
        List<String> violations = sourceFiles().stream()
                .flatMap(file -> violationsIn(file).stream())
                .collect(Collectors.toList());

        assertThat(violations).as("imports that point the wrong way").isEmpty();
    }

    @Test
    void theRulesCatchAWrongImport() {
        // The checker itself is tested: a domain class that imports the api layer is a violation.
        assertThat(violation("catalog/domain/Example.java", "domain",
                "import com.shopcentral.monolith.catalog.api.ProjectView;")).isNotEmpty();
        assertThat(violation("catalog/api/Example.java", "api",
                "import com.shopcentral.monolith.catalog.domain.Sku;")).isEmpty();
    }

    private static List<Path> sourceFiles() {
        try (Stream<Path> files = Files.walk(SOURCES)) {
            return files.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<String> violationsIn(Path file) {
        String relative = SOURCES.relativize(file).toString().replace('\\', '/');
        String role = roleOf(relative.split("/"));
        if (role == null) {
            return List.of();
        }
        try (Stream<String> lines = Files.lines(file)) {
            return lines.map(String::strip)
                    .filter(line -> line.startsWith("import "))
                    .map(line -> violation(relative, role, line))
                    .filter(v -> !v.isEmpty())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String violation(String file, String role, String importLine) {
        String imported = importLine.replace("import static ", "").replace("import ", "").replace(";", "").strip();
        for (String technology : FORBIDDEN_TECHNOLOGY.getOrDefault(role, List.of())) {
            if (imported.startsWith(technology)) {
                return file + " imports " + imported + ": " + role + " must not depend on " + technology;
            }
        }
        if (imported.startsWith(ROOT_PACKAGE)) {
            String importedRole = roleOf(imported.substring(ROOT_PACKAGE.length()).split("\\."));
            if (importedRole != null && FORBIDDEN_ROLES.getOrDefault(role, Set.of()).contains(importedRole)) {
                return file + " imports " + imported + ": " + role + " must not depend on " + importedRole;
            }
        }
        return "";
    }

    /** The role is the second segment under the root package: catalog/domain/Sku.java is in domain. */
    private static String roleOf(String[] segments) {
        if (segments.length < 3) {
            return null;
        }
        String candidate = segments[1];
        return Set.of("domain", "application", "infrastructure", "api").contains(candidate) ? candidate : null;
    }
}
