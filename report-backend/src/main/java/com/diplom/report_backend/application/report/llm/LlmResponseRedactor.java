package com.diplom.report_backend.application.report.llm;

import java.util.regex.Pattern;

public final class LlmResponseRedactor {

    private static final Pattern EMAIL = Pattern.compile(
            "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}",
            Pattern.CASE_INSENSITIVE
    );


    private static final Pattern PHONE_RU = Pattern.compile(
            "(?:\\+?7|8)[\\s(-]*\\d{3}[)\\s-]*\\d{3}[\\s-]*\\d{2}[\\s-]*\\d{2}"
    );

    private static final Pattern URL = Pattern.compile("https?://[^\\s]+", Pattern.CASE_INSENSITIVE);

    private LlmResponseRedactor() {
    }

    public static String redact(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String s = raw.trim();
        s = EMAIL.matcher(s).replaceAll("[email]");
        s = PHONE_RU.matcher(s).replaceAll("[телефон]");
        s = URL.matcher(s).replaceAll("[ссылка]");
        return s;
    }
}
