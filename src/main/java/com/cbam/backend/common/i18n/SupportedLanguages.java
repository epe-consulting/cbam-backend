package com.cbam.backend.common.i18n;

import java.util.List;
import java.util.Locale;

/**
 * Languages the questionnaire texts are served in.
 *
 * <p>{@link #DEFAULT} (Bosnian) is the language of the base columns {@code question.label},
 * {@code question.help_text} and {@code question_option.label}; it is also the fallback when a
 * translation is missing (pre/038, post/content/029-031). Other languages live in
 * {@code question_translation} / {@code question_option_translation}.
 */
public final class SupportedLanguages {

    public static final String DEFAULT = "bs";

    /** Add a code here once its translation rows exist. */
    public static final List<String> SUPPORTED = List.of("bs", "en", "tr");

    private SupportedLanguages() {
    }

    /**
     * Returns the supported language code for a language tag ("en", "en-US", "EN"), or {@code null}
     * when the tag is blank or not supported.
     */
    public static String match(String tag) {
        if (tag == null) {
            return null;
        }
        String trimmed = tag.trim();
        if (trimmed.isEmpty() || "*".equals(trimmed)) {
            return null;
        }
        String primary = trimmed.split("[-_]", 2)[0].toLowerCase(Locale.ROOT);
        return SUPPORTED.contains(primary) ? primary : null;
    }

    /** Supported language code for the locale, or {@link #DEFAULT}. */
    public static String of(Locale locale) {
        String matched = locale == null ? null : match(locale.getLanguage());
        return matched != null ? matched : DEFAULT;
    }
}
