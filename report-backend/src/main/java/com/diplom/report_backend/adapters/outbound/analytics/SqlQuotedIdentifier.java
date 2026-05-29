package com.diplom.report_backend.adapters.outbound.analytics;


public final class SqlQuotedIdentifier {

    private static final int MAX_LENGTH = 63;

    private SqlQuotedIdentifier() {
    }

    public static void validate(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Unsupported field format: empty identifier");
        }
        if (identifier.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Unsupported field format: identifier too long");
        }
        if (identifier.indexOf('"') >= 0 || identifier.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Unsupported field format: invalid characters");
        }
    }

    public static String quote(String identifier) {
        validate(identifier);
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }

    public static String monthlyGroupExpression(String bucketField) {
        return "to_char(date_trunc('month', " + quote(bucketField) + "::timestamp), 'YYYY-MM')";
    }
}
