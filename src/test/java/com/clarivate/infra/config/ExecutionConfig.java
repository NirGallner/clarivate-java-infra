package com.clarivate.infra.config;

import java.util.Set;

public final class ExecutionConfig {

    private static final String BROWSER_PROPERTY = "browser";
    private static final String BASE_URL_PROPERTY = "baseUrl";
    private static final String TIMEOUT_PROPERTY = "timeoutSeconds";

    private static final String DEFAULT_BROWSER = "chrome";
    private static final String DEFAULT_BASE_URL = "https://www.google.com";
    private static final int DEFAULT_TIMEOUT_SECONDS = 20;

    private static final Set<String> ALLOWED_BROWSERS = Set.of("chrome", "firefox", "edge");

    private final String browser;
    private final String baseUrl;
    private final int timeoutSeconds;

    public ExecutionConfig() {
        this.browser = resolveBrowser();
        this.baseUrl = System.getProperty(BASE_URL_PROPERTY, DEFAULT_BASE_URL);
        this.timeoutSeconds = resolveTimeout();
    }

    public String getBrowser() {
        return browser;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    private String resolveBrowser() {
        String value = System.getProperty(BROWSER_PROPERTY, DEFAULT_BROWSER).trim().toLowerCase();
        if (!ALLOWED_BROWSERS.contains(value)) {
            throw new IllegalArgumentException(
                    "Unsupported browser: '" + value + "'. Allowed values: " + ALLOWED_BROWSERS);
        }
        return value;
    }

    private int resolveTimeout() {
        String raw = System.getProperty(TIMEOUT_PROPERTY, String.valueOf(DEFAULT_TIMEOUT_SECONDS));
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid value for '" + TIMEOUT_PROPERTY + "': '" + raw + "'. Must be an integer.");
        }
    }
}
