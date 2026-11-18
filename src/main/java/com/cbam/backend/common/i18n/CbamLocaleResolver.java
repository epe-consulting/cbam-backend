package com.cbam.backend.common.i18n;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Resolves the request language for localized questionnaire texts.
 *
 * <ol>
 *   <li>query parameter {@code ?lang=bs|en} (overrides the header),</li>
 *   <li>{@code Accept-Language} header (first supported language by q-weight),</li>
 *   <li>otherwise {@link SupportedLanguages#DEFAULT} ("bs").</li>
 * </ol>
 * Unsupported or malformed values are ignored.
 */
public class CbamLocaleResolver implements LocaleResolver {

    public static final String LANG_PARAM = "lang";

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        return Locale.forLanguageTag(resolveLanguage(request.getParameter(LANG_PARAM), request.getHeader("Accept-Language")));
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        throw new UnsupportedOperationException("Locale is resolved per request from ?lang or Accept-Language");
    }

    /** Language code for the given {@code lang} parameter and {@code Accept-Language} header values. */
    public static String resolveLanguage(String langParam, String acceptLanguage) {
        String fromParam = SupportedLanguages.match(langParam);
        if (fromParam != null) {
            return fromParam;
        }
        if (acceptLanguage != null && !acceptLanguage.isBlank()) {
            try {
                List<Locale.LanguageRange> ranges = Locale.LanguageRange.parse(acceptLanguage);
                for (Locale.LanguageRange range : ranges) {
                    if (range.getWeight() <= 0) {
                        continue;
                    }
                    String matched = SupportedLanguages.match(range.getRange());
                    if (matched != null) {
                        return matched;
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // malformed header -> default language
            }
        }
        return SupportedLanguages.DEFAULT;
    }
}
