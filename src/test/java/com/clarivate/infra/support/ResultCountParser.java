package com.clarivate.infra.support;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ResultCountParser {

    private static final Pattern NUMERIC_PATTERN = Pattern.compile("[\\d,\\.]+");

    private ResultCountParser() {
    }

    public static long parse(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            throw new IllegalStateException(
                    "Cannot parse result count from blank or null text. Raw: '" + rawText + "'");
        }

        Matcher matcher = NUMERIC_PATTERN.matcher(rawText);
        while (matcher.find()) {
            String candidate = matcher.group().replaceAll("[,\\.]", "");
            if (!candidate.isEmpty()) {
                try {
                    return Long.parseLong(candidate);
                } catch (NumberFormatException ignored) {
                    // Continue to next match
                }
            }
        }

        throw new IllegalStateException(
                "No numeric result count found in result stats text. Raw: '" + rawText + "'");
    }
}
