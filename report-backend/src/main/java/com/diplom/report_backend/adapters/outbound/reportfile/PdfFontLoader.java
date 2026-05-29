package com.diplom.report_backend.adapters.outbound.reportfile;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Component
public class PdfFontLoader {

    public PDFont loadBodyFont(PDDocument document, boolean bold) {
        List<Path> candidates = bold
                ? List.of(Paths.get("C:/Windows/Fonts/arialbd.ttf"), Paths.get("C:/Windows/Fonts/timesbd.ttf"))
                : List.of(Paths.get("C:/Windows/Fonts/arial.ttf"), Paths.get("C:/Windows/Fonts/times.ttf"));

        for (Path candidate : candidates) {
            if (!Files.exists(candidate)) {
                continue;
            }
            try {
                return PDType0Font.load(document, candidate.toFile());
            } catch (IOException ignored) {

            }
        }

        return bold
                ? new PDType1Font(org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName.HELVETICA_BOLD)
                : new PDType1Font(org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName.HELVETICA);
    }

    public PDFont loadCaptionFont(PDDocument document) {
        List<Path> candidates = List.of(
                Paths.get("C:/Windows/Fonts/ariali.ttf"),
                Paths.get("C:/Windows/Fonts/timesi.ttf"),
                Paths.get("C:/Windows/Fonts/Arial Italic.ttf"));
        for (Path candidate : candidates) {
            if (!Files.exists(candidate)) {
                continue;
            }
            try {
                return PDType0Font.load(document, candidate.toFile());
            } catch (IOException ignored) {

            }
        }
        return loadBodyFont(document, false);
    }
}
