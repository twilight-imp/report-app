package com.diplom.report_backend.adapters.outbound.reportfile;

import com.diplom.report_backend.domain.report.model.ReportAggregate;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.DATE_FORMATTER;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_BODY_CONTENT_TOP;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_BODY_CONTENT_WIDTH;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_BODY_FONT_SIZE;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_BODY_MARGIN_LEFT;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_CAPTION_FONT_SIZE;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_CHART_IMAGE_HEIGHT;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_CHART_IMAGE_WIDTH;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_FIGURE_CAPTION_GAP;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_GAP_CAPTION_TO_DESCRIPTION;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_GAP_DESCRIPTION_TO_NEXT_FIGURE;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_LINE_LEADING;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_MARGIN_BOTTOM;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_MARGIN_TOP;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_PAGE_NUMBER_FONT_SIZE;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_SECTION_GAP;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_TITLE_CENTER_FONT_SIZE;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_TITLE_HEADER_FONT_SIZE;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_TITLE_HEADER_LINE_HEIGHT;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_TITLE_LINES_AFTER_HEADER;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.TITLE_PAGE_ORG_KIND;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.TITLE_PAGE_ORG_NAME;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.pdfFigureOnlyHeight;

@Component
public class PdfReportBuilder {

    private final ChartImageRenderer chartImageRenderer;
    private final PdfFontLoader fontLoader;
    private final PdfTextLayout textLayout;

    public PdfReportBuilder(ChartImageRenderer chartImageRenderer, PdfFontLoader fontLoader, PdfTextLayout textLayout) {
        this.chartImageRenderer = chartImageRenderer;
        this.fontLoader = fontLoader;
        this.textLayout = textLayout;
    }

    public byte[] build(ReportAggregate aggregate) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDFont titleFont = fontLoader.loadBodyFont(document, true);
            PDFont bodyFont = fontLoader.loadBodyFont(document, false);

            PDPage titlePage = new PDPage(PDRectangle.A4);
            document.addPage(titlePage);
            try (PDPageContentStream stream = new PDPageContentStream(document, titlePage)) {
                drawTitlePage(stream, titleFont, aggregate);
            }

            List<ReportSection> sections = ReportSection.fromAggregate(aggregate);
            PDFont captionFont = fontLoader.loadCaptionFont(document);
            PdfBodyCanvas canvas = new PdfBodyCanvas(document, bodyFont, captionFont);
            try {
                for (int i = 0; i < sections.size(); i++) {
                    ReportSection section = sections.get(i);
                    String cleanChartTitle = ReportContentUtils.stripDatasetSuffix(section.chart().title());
                    String figureCaption = "Рисунок " + (i + 1) + " - " + cleanChartTitle;
                    String normalizedDescription = ReportContentUtils.normalizeDescription(
                            section.description().content(), section.chart().title(), cleanChartTitle);

                    float imageTop = canvas.allocateFigureTop(pdfFigureOnlyHeight());
                    BufferedImage image = chartImageRenderer.render(section.chart(), section.template());
                    var pdImage = LosslessFactory.createFromImage(document, image);
                    float imgBottom = imageTop - PDF_CHART_IMAGE_HEIGHT;
                    canvas.stream().drawImage(
                            pdImage,
                            PDF_BODY_MARGIN_LEFT,
                            imgBottom,
                            PDF_CHART_IMAGE_WIDTH,
                            PDF_CHART_IMAGE_HEIGHT);

                    float y = imgBottom - PDF_FIGURE_CAPTION_GAP;
                    y = textLayout.drawCenteredText(
                            canvas.stream(),
                            canvas.captionFont(),
                            PDF_CAPTION_FONT_SIZE,
                            figureCaption,
                            PDF_BODY_MARGIN_LEFT,
                            y,
                            PDF_BODY_CONTENT_WIDTH);
                    canvas.markFigureBottom(y);

                    float yAfterDescription = canvas.drawDescriptionBelow(
                            ReportContentUtils.truncateForPdf(normalizedDescription, 700),
                            y - PDF_GAP_CAPTION_TO_DESCRIPTION);
                    canvas.finishSection(yAfterDescription);
                }
            } finally {
                canvas.close();
            }

            addPageNumbers(document, bodyFont);
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to render PDF report", exception);
        }
    }

    private void drawTitlePage(PDPageContentStream stream, PDFont titleFont, ReportAggregate aggregate)
            throws IOException {
        float margin = PDF_BODY_MARGIN_LEFT;
        float contentW = PDRectangle.A4.getWidth() - 2f * margin;
        float pageH = PDRectangle.A4.getHeight();
        float y = pageH - PDF_MARGIN_TOP;

        y = textLayout.drawCenteredText(stream, titleFont, PDF_TITLE_HEADER_FONT_SIZE, TITLE_PAGE_ORG_KIND, margin, y, contentW);
        y -= 6f;
        y = textLayout.drawCenteredWrappedText(
                stream, titleFont, PDF_TITLE_HEADER_FONT_SIZE, TITLE_PAGE_ORG_NAME, margin, y, contentW, 8);
        y -= PDF_TITLE_LINES_AFTER_HEADER * PDF_TITLE_HEADER_LINE_HEIGHT;

        String quotedTitle = ReportContentUtils.titlePageQuotedReportName(aggregate.reportName());
        y = textLayout.drawCenteredWrappedText(stream, titleFont, PDF_TITLE_CENTER_FONT_SIZE, quotedTitle, margin, y, contentW, 4);
        y -= 14f;
        String periodLine = "за период с "
                + DATE_FORMATTER.format(aggregate.periodFrom())
                + " по "
                + DATE_FORMATTER.format(aggregate.periodTo());
        textLayout.drawCenteredWrappedText(stream, titleFont, PDF_TITLE_CENTER_FONT_SIZE, periodLine, margin, y, contentW, 3);
    }

    private void addPageNumbers(PDDocument document, PDFont font) throws IOException {
        for (int pageIndex = 1; pageIndex < document.getNumberOfPages(); pageIndex++) {
            int displayNumber = pageIndex + 1;
            PDPage page = document.getPage(pageIndex);
            try (PDPageContentStream stream = new PDPageContentStream(
                    document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                String label = String.valueOf(displayNumber);
                float width = textLayout.textWidth(font, PDF_PAGE_NUMBER_FONT_SIZE, label);
                float x = (PDRectangle.A4.getWidth() - width) / 2f;
                stream.beginText();
                stream.setFont(font, PDF_PAGE_NUMBER_FONT_SIZE);
                stream.newLineAtOffset(x, 28f);
                stream.showText(label);
                stream.endText();
            }
        }
    }

    private final class PdfBodyCanvas {
        private final PDDocument document;
        private final PDFont bodyFont;
        private final PDFont captionFont;
        private PDPageContentStream stream;
        private float figureStackBottom = Float.NaN;
        private float contentBottomY = Float.NaN;

        private PdfBodyCanvas(PDDocument document, PDFont bodyFont, PDFont captionFont) {
            this.document = document;
            this.bodyFont = bodyFont;
            this.captionFont = captionFont;
        }

        private PDFont captionFont() {
            return captionFont;
        }

        private PDPageContentStream stream() throws IOException {
            if (stream == null) {
                openPage();
            }
            return stream;
        }

        private float allocateFigureTop(float figureHeight) throws IOException {
            if (stream == null) {
                openPage();
                return PDF_BODY_CONTENT_TOP;
            }
            float referenceTop;
            if (!Float.isNaN(contentBottomY)) {
                referenceTop = contentBottomY - PDF_GAP_DESCRIPTION_TO_NEXT_FIGURE;
            } else if (!Float.isNaN(figureStackBottom)) {
                referenceTop = figureStackBottom - PDF_SECTION_GAP;
            } else {
                referenceTop = PDF_BODY_CONTENT_TOP;
            }
            if (referenceTop - figureHeight >= PDF_MARGIN_BOTTOM) {
                return referenceTop;
            }
            openPage();
            return PDF_BODY_CONTENT_TOP;
        }

        private void markFigureBottom(float yAfterCaption) {
            figureStackBottom = yAfterCaption;
        }

        private void finishSection(float yAfterDescription) {
            contentBottomY = yAfterDescription;
            figureStackBottom = Float.NaN;
        }

        private float drawDescriptionBelow(String text, float yStart) throws IOException {
            List<String> lines = textLayout.wrapParagraphLines(
                    bodyFont,
                    PDF_BODY_FONT_SIZE,
                    text,
                    PDF_BODY_CONTENT_WIDTH,
                    18f,
                    Integer.MAX_VALUE);
            float y = yStart;
            float lineHeight = PDF_BODY_FONT_SIZE + PDF_LINE_LEADING;
            for (int i = 0; i < lines.size(); i++) {
                if (y - lineHeight < PDF_MARGIN_BOTTOM) {
                    openPage();
                    y = PDF_BODY_CONTENT_TOP;
                }
                String line = lines.get(i);
                boolean lastLine = i == lines.size() - 1;
                float indent = i == 0 ? 18f : 0f;
                int spaces = textLayout.countSpaces(line);
                float lineWidth = textLayout.textWidth(bodyFont, PDF_BODY_FONT_SIZE, line);
                float usableWidth = PDF_BODY_CONTENT_WIDTH - indent;
                float extra = usableWidth - lineWidth;

                stream.beginText();
                stream.setFont(bodyFont, PDF_BODY_FONT_SIZE);
                stream.newLineAtOffset(PDF_BODY_MARGIN_LEFT + indent, y);
                if (!lastLine && spaces > 0 && extra > 0) {
                    stream.setWordSpacing(extra / spaces);
                } else {
                    stream.setWordSpacing(0);
                }
                stream.showText(line);
                stream.setWordSpacing(0);
                stream.endText();
                y -= lineHeight;
            }
            return y;
        }

        private void openPage() throws IOException {
            if (stream != null) {
                stream.close();
            }
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            stream = new PDPageContentStream(document, page);
            figureStackBottom = Float.NaN;
            contentBottomY = Float.NaN;
        }

        private void close() throws IOException {
            if (stream != null) {
                stream.close();
            }
        }
    }
}
