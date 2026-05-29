package com.diplom.report_backend.domain.report.value;

import com.diplom.report_backend.domain.report.exception.ReportDomainException;

import java.util.Objects;

public final class ReportName {
    private static final int MAX_LENGTH = 255;

    private final String value;

    private ReportName(String value) {
        this.value = value;
    }

    public static ReportName of(String rawValue) {
        String normalized = rawValue == null ? "" : rawValue.trim();
        if (normalized.isEmpty()) {
            throw new ReportDomainException("reportName is required");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new ReportDomainException("reportName must be <= " + MAX_LENGTH + " characters");
        }
        return new ReportName(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ReportName that)) {
            return false;
        }
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
