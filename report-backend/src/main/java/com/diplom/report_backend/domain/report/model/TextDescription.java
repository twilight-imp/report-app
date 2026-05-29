package com.diplom.report_backend.domain.report.model;
import java.util.UUID;

public record TextDescription(
        UUID chartTemplateId,
        String llmModel,
        String content
) {
}
