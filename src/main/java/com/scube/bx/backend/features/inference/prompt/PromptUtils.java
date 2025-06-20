package com.scube.bx.backend.features.inference.prompt;

import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for template-related operations.
 */
@UtilityClass
public class PromptUtils {

    /** Pattern to match placeholders in the format {key} **/
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\s*(\\w+)\\s*}");

    /**
     * Extracts all unique placeholders from the given template.
     *
     * @param template The template string.
     * @return A set of unique placeholder names.
     */
    public static Set<String> extractPlaceholders(String template) {
        Set<String> placeholders = new HashSet<>();
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        while (matcher.find()) {
            placeholders.add(matcher.group(1));
        }
        return placeholders;
    }
}
