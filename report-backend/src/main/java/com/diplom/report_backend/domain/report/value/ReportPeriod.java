package com.diplom.report_backend.domain.report.value;

import com.diplom.report_backend.domain.report.exception.ReportDomainException;

import java.time.LocalDate;
import java.util.Objects;

public final class ReportPeriod {
    private final LocalDate from;
    private final LocalDate to;

    private ReportPeriod(LocalDate from, LocalDate to) {
        this.from = from;
        this.to = to;
    }

    public static ReportPeriod of(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ReportDomainException("periodFrom and periodTo are required");
        }
        if (from.isAfter(to)) {
            throw new ReportDomainException("periodFrom must be <= periodTo");
        }
        return new ReportPeriod(from, to);
    }

    public LocalDate from() {
        return from;
    }

    public LocalDate to() {
        return to;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ReportPeriod that)) {
            return false;
        }
        return Objects.equals(from, that.from) && Objects.equals(to, that.to);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }
}
