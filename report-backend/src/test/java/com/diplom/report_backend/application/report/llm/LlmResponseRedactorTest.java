package com.diplom.report_backend.application.report.llm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LlmResponseRedactorTest {

    @Test
    void redactsEmailPhoneAndUrl() {
        String raw = "Свяжитесь user@company.ru или +7 (903) 123-45-67, см. https://example.com/x";
        String out = LlmResponseRedactor.redact(raw);
        assertFalse(out.contains("user@company"));
        assertFalse(out.contains("903"));
        assertFalse(out.contains("example.com"));
        assertTrue(out.contains("[email]"));
        assertTrue(out.contains("[телефон]"));
        assertTrue(out.contains("[ссылка]"));
    }
}
