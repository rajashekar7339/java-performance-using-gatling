package com.example.perf.config;

public final class PerfConfig {

    private PerfConfig() {
    }

    public static String baseUrl() {
        return resolve("perf.baseUrl", "PERF_BASE_URL", "http://localhost:8088");
    }

    public static int users() {
        return positiveInt("perf.users", usersRaw());
    }

    public static int rampSeconds() {
        return nonNegativeInt("perf.rampSeconds", resolve("perf.rampSeconds", "PERF_RAMP_SECONDS", "30"));
    }

    public static int durationSeconds() {
        return nonNegativeInt("perf.durationSeconds", resolve("perf.durationSeconds", "PERF_DURATION_SECONDS", "60"));
    }

    public static double successRateMin() {
        double value = parseDouble("perf.successRateMin", resolve("perf.successRateMin", "PERF_SUCCESS_RATE_MIN", "99.0"));
        if (value < 0.0 || value > 100.0) {
            throw new IllegalArgumentException("perf.successRateMin must be between 0 and 100, got: " + value);
        }
        return value;
    }

    public static int p95MaxMs() {
        return positiveInt("perf.p95MaxMs", resolve("perf.p95MaxMs", "PERF_P95_MAX_MS", "500"));
    }

    public static int echoDelayMs() {
        return nonNegativeInt("perf.echoDelayMs", resolve("perf.echoDelayMs", "PERF_ECHO_DELAY_MS", "50"));
    }

    public static int smokeIterations() {
        return positiveInt("perf.smokeIterations", resolve("perf.smokeIterations", "PERF_SMOKE_ITERATIONS", "10"));
    }

    private static String usersRaw() {
        return resolve("perf.users", "PERF_USERS", "20");
    }

    private static String resolve(String systemProperty, String environmentVariable, String defaultValue) {
        String fromSystem = System.getProperty(systemProperty);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }

        String fromEnvironment = System.getenv(environmentVariable);
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment;
        }

        return defaultValue;
    }

    private static int positiveInt(String name, String raw) {
        int value = parseInt(name, raw);
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be > 0, got: " + value);
        }
        return value;
    }

    private static int nonNegativeInt(String name, String raw) {
        int value = parseInt(name, raw);
        if (value < 0) {
            throw new IllegalArgumentException(name + " must be >= 0, got: " + value);
        }
        return value;
    }

    private static int parseInt(String name, String raw) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be an integer, got: '" + raw + "'", ex);
        }
    }

    private static double parseDouble(String name, String raw) {
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be a number, got: '" + raw + "'", ex);
        }
    }
}
