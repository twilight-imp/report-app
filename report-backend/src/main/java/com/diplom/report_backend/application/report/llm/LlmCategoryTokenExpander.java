package com.diplom.report_backend.application.report.llm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LlmCategoryTokenExpander {

    private LlmCategoryTokenExpander() {
    }

    public static String expand(String text, List<LlmCategorySlice> slices) {
        if (text == null || text.isBlank() || slices == null || slices.isEmpty()) {
            return text == null ? "" : text;
        }
        List<LlmCategorySlice> order = new ArrayList<>(slices);
        order.sort(Comparator.comparingInt(s -> -s.token().length()));
        String out = text;
        for (LlmCategorySlice s : order) {
            out = out.replace(s.token(), s.originalLabel());
        }
        return out;
    }
}
