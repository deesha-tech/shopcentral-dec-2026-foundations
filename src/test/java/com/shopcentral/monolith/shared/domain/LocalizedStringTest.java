package com.shopcentral.monolith.shared.domain;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Lab 3: text in several languages, with a fallback that never fails. */
@Disabled("enable in Lab 3")
class LocalizedStringTest {

    private static final LocalizedString KURTA = LocalizedString.of(ordered(
            "en", "Cotton kurta",
            "en-IN", "Cotton kurta, hand block-printed",
            "hi-IN", "सूती कुर्ता",
            "de-DE", "Baumwoll-Kurta"));

    @ParameterizedTest(name = "{0} reads \"{1}\"")
    @CsvSource({
            "en-IN, 'Cotton kurta, hand block-printed'",
            "hi-IN, सूती कुर्ता",
            "de-DE, Baumwoll-Kurta",
            "en-GB, Cotton kurta",
            "en,    Cotton kurta",
            "de-AT, Baumwoll-Kurta",
            "fr-FR, Cotton kurta"
    })
    void resolvesWithFallback(String requested, String expected) {
        assertThat(KURTA.resolve(requested)).isEqualTo(expected);
    }

    @Test
    void fallsBackToTheSameLanguageInAnotherRegion() {
        LocalizedString onlyIndianEnglish = LocalizedString.of(ordered("hi-IN", "चावल", "en-IN", "Basmati rice"));

        assertThat(onlyIndianEnglish.resolve(Locale.forLanguageTag("en-GB"))).isEqualTo("Basmati rice");
    }

    @Test
    void fallsBackToTheFirstEntryLast() {
        LocalizedString germanFirst = LocalizedString.of(ordered("de-DE", "Gusseisenpfanne", "en-GB", "Cast-iron pan"));

        assertThat(germanFirst.resolve("ja-JP")).isEqualTo("Gusseisenpfanne");
    }

    @Test
    void refusesNoTranslationsAndBlankText() {
        assertThatIllegalArgumentException().isThrownBy(() -> new LocalizedString(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> LocalizedString.of("en", " "))
                .withMessageContaining("en");
    }

    @Test
    void cannotBeChangedFromOutside() {
        Map<Locale, String> values = new LinkedHashMap<>();
        values.put(Locale.ENGLISH, "Phone");
        LocalizedString phone = new LocalizedString(values);

        values.put(Locale.ENGLISH, "Toaster");

        assertThat(phone.resolve(Locale.ENGLISH)).isEqualTo("Phone");
    }

    private static Map<String, String> ordered(String... tagsAndTexts) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < tagsAndTexts.length; i += 2) {
            map.put(tagsAndTexts[i], tagsAndTexts[i + 1]);
        }
        return map;
    }
}
