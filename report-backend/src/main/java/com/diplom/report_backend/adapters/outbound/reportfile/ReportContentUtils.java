package com.diplom.report_backend.adapters.outbound.reportfile;

public final class ReportContentUtils {

    private ReportContentUtils() {
    }

    public static String titlePageQuotedReportName(String reportName) {
        if (reportName == null || reportName.isBlank()) {
            return "«»";
        }
        String inner = reportName.replace("«", "").replace("»", "").trim();
        return "«" + inner + "»";
    }

    public static String stripDatasetSuffix(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceFirst("\\s*\\([^)]*\\)\\s*$", "").trim();
    }

    public static String normalizeDescription(String description, String originalTitle, String cleanTitle) {
        if (description == null) {
            return "";
        }
        String normalized = description;
        if (originalTitle != null && !originalTitle.isBlank()) {
            normalized = normalized.replace(originalTitle, cleanTitle);
        }
        return normalized.replaceFirst("\\s*\\([^)]*\\)\\.", ".");
    }

    public static String truncateForPdf(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    public static String truncateLegend(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value == null ? "" : value;
        }
        return value.substring(0, Math.max(0, maxLength - 3)) + "...";
    }

    public static double parseDouble(String value) {
        try {
            return Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException exception) {
            return 0d;
        }
    }
}
