package com.diplom.report_backend.domain.report.enums;

import com.diplom.report_backend.domain.report.exception.ReportDomainException;

import java.util.Locale;


public enum ReportOutputFormat {
    PDF("PDF"),
    DOCX("Документ Word");

    private final String displayNameRu;

    ReportOutputFormat(String displayNameRu) {
        this.displayNameRu = displayNameRu;
    }

    public String displayNameRu() {
        return displayNameRu;
    }

    public static ReportOutputFormat parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return PDF;
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ReportDomainException("Unsupported outputFormat: " + raw);
        }
    }
}
