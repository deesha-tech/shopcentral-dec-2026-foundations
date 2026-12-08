package com.shopcentral.monolith.shared.infrastructure;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;

/**
 * Reads a seed file from the classpath ({@code src/main/resources/seed/}) into records that mirror its JSON.
 *
 * <pre>{@code
 * List<ProductRow> rows = SeedFile.readAll("products.json", ProductRow.class);
 * }</pre>
 *
 * <p>Pre-built: reading JSON is not this course's lesson until CJ-16. A missing or malformed file stops the
 * application at start-up with a message that names it. CJ-05 turns this class into an {@code AutoCloseable}
 * with its own exception type.
 */
public final class SeedFile {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private SeedFile() {
    }

    /** The whole of {@code seed/<name>}, a JSON array, as an immutable list of {@code elementType}. */
    public static <T> List<T> readAll(String name, Class<T> elementType) {
        JavaType listType = MAPPER.getTypeFactory().constructCollectionType(List.class, elementType);
        List<T> rows = read(name, listType);
        return List.copyOf(rows);
    }

    /** The whole of {@code seed/<name>}, a JSON object, as {@code type}. */
    public static <T> T readObject(String name, Class<T> type) {
        return read(name, MAPPER.getTypeFactory().constructType(type));
    }

    private static <T> T read(String name, JavaType type) {
        Objects.requireNonNull(name, "name");
        try (InputStream in = SeedFile.class.getClassLoader().getResourceAsStream("seed/" + name)) {
            if (in == null) {
                throw new IllegalStateException("Seed file seed/" + name + " is not on the classpath");
            }
            return MAPPER.readValue(in, type);
        } catch (JacksonException e) {
            throw new IllegalStateException("Seed file seed/" + name + " is not valid JSON for " + type, e);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read seed file seed/" + name, e);
        }
    }
}
