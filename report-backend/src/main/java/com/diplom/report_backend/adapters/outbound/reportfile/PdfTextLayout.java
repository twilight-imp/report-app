package com.diplom.report_backend.adapters.outbound.reportfile;

import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class PdfTextLayout {

    public float drawCenteredText(
            PDPageContentStream stream,
            PDFont font,
            float fontSize,
            String text,
            float x,
            float y,
            float maxWidth
    ) throws IOException {
        float width = textWidth(font, fontSize, text);
        float drawX = x + Math.max(0, (maxWidth - width) / 2f);
        stream.beginText();
        stream.setFont(font, fontSize);
        stream.newLineAtOffset(drawX, y);
        stream.showText(text);
        stream.endText();
        return y - (fontSize + 4);
    }

    public float drawCenteredWrappedText(
            PDPageContentStream stream,
            PDFont font,
            float fontSize,
            String text,
            float marginLeft,
            float yStart,
            float contentWidth,
            int maxLines
    ) throws IOException {
        List<String> lines = wrapTextToWidth(font, fontSize, text == null ? "" : text, contentWidth, maxLines);
        float y = yStart;
        for (String line : lines) {
            float width = textWidth(font, fontSize, line);
            float drawX = marginLeft + Math.max(0, (contentWidth - width) / 2f);
            stream.beginText();
            stream.setFont(font, fontSize);
            stream.newLineAtOffset(drawX, y);
            stream.showText(line);
            stream.endText();
            y -= (fontSize + 4);
        }
        return y;
    }

    public List<String> wrapParagraphLines(
            PDFont font,
            float fontSize,
            String text,
            float maxWidth,
            float firstLineIndent,
            int maxLines
    ) throws IOException {
        String normalized = text.replace('\n', ' ').trim();
        if (normalized.isBlank()) {
            return List.of("");
        }
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : normalized.split("\\s+")) {
            boolean firstLine = lines.isEmpty();
            float limit = firstLine ? maxWidth - firstLineIndent : maxWidth;
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (textWidth(font, fontSize, candidate) <= limit) {
                current.setLength(0);
                current.append(candidate);
                continue;
            }
            if (!current.isEmpty()) {
                lines.add(current.toString());
                if (lines.size() == maxLines) {
                    lines.set(maxLines - 1, withEllipsis(lines.get(maxLines - 1)));
                    return lines;
                }
            }
            current.setLength(0);
            current.append(word);
        }
        if (!current.isEmpty() && lines.size() < maxLines) {
            lines.add(current.toString());
        }
        return lines;
    }

    public float textWidth(PDFont font, float fontSize, String value) throws IOException {
        return font.getStringWidth(value) / 1000f * fontSize;
    }

    public int countSpaces(String value) {
        int count = 0;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == ' ') {
                count++;
            }
        }
        return count;
    }

    private List<String> wrapTextToWidth(PDFont font, float fontSize, String text, float maxWidth, int maxLines)
            throws IOException {
        String normalized = text.replace('\n', ' ').trim();
        if (normalized.isBlank()) {
            return List.of("");
        }
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : normalized.split("\\s+")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (textWidth(font, fontSize, candidate) <= maxWidth) {
                current.setLength(0);
                current.append(candidate);
                continue;
            }

            if (!current.isEmpty()) {
                lines.add(current.toString());
                if (lines.size() == maxLines) {
                    lines.set(maxLines - 1, withEllipsis(lines.get(maxLines - 1)));
                    return lines;
                }
            }
            current.setLength(0);
            current.append(word);
        }

        if (!current.isEmpty() && lines.size() < maxLines) {
            lines.add(current.toString());
        }
        return lines;
    }

    private String withEllipsis(String value) {
        if (value.endsWith("...")) {
            return value;
        }
        return value + "...";
    }
}
