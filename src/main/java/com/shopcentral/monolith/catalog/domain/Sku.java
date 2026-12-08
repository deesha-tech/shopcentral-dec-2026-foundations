package com.shopcentral.monolith.catalog.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A stock-keeping unit: the code that identifies one sellable variant, such as {@code TSHIRT-BLK-M} or
 * {@code RICE-BASMATI-5KG}.
 *
 * <p>A value object. A {@code Sku} that exists is valid: trimmed, upper case, 3 to 40 characters of letters and
 * digits in groups joined by single hyphens. Bad input is rejected when the object is made, so no other class
 * ever checks a SKU again.
 */
public final class Sku {

    public static final int MIN_LENGTH = 3;
    public static final int MAX_LENGTH = 40;
    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9]+(-[A-Z0-9]+)*");

    private final String value;

    private Sku(String value) {
        this.value = value;
    }

    /** Normalises, then validates. Throws {@link IllegalArgumentException} with the reason when the input is bad. */
    public static Sku of(String raw) {
        Objects.requireNonNull(raw, "sku");
        String normalised = raw.strip().toUpperCase(Locale.ROOT);
        if (normalised.isEmpty()) {
            throw new IllegalArgumentException("A SKU cannot be blank");
        }
        if (normalised.length() < MIN_LENGTH || normalised.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A SKU has " + MIN_LENGTH + " to " + MAX_LENGTH
                    + " characters, but '" + normalised + "' has " + normalised.length());
        }
        if (!FORMAT.matcher(normalised).matches()) {
            throw new IllegalArgumentException("A SKU is letters and digits in groups joined by single hyphens, "
                    + "but was '" + normalised + "'");
        }
        return new Sku(normalised);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Sku)) {
            return false;
        }
        Sku that = (Sku) other;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
