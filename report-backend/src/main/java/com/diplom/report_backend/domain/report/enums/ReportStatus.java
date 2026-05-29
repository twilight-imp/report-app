package com.diplom.report_backend.domain.report.enums;


public enum ReportStatus {
    CREATED("Создан"),
    IN_PROGRESS("В процессе"),
    COMPLETED("Сформирован"),
    FAILED("Ошибка");

    private final String displayNameRu;

    ReportStatus(String displayNameRu) {
        this.displayNameRu = displayNameRu;
    }

    public String displayNameRu() {
        return displayNameRu;
    }
}
