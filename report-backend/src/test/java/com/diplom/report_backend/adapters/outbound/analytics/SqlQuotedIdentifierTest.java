package com.diplom.report_backend.adapters.outbound.analytics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqlQuotedIdentifierTest {

    @Test
    void quotesCyrillicColumnWithComma() {
        assertEquals("\"ВСЕГО, фак\"", SqlQuotedIdentifier.quote("ВСЕГО, фак"));
    }

    @Test
    void rejectsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> SqlQuotedIdentifier.validate("  "));
    }
}
