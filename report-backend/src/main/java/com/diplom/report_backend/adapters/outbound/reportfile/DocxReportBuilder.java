package com.diplom.report_backend.adapters.outbound.reportfile;

import com.diplom.report_backend.domain.report.model.ReportAggregate;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STFldCharType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STHdrFtr;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.DATE_FORMATTER;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.DOCX_CHART_HEIGHT_EMU;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.DOCX_CHART_WIDTH_EMU;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.DOCX_PAGE_NUMBER_FONT_POINTS;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.DOCX_TITLE_CENTER_FONT_POINTS;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.DOCX_TITLE_HEADER_FONT_POINTS;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.PDF_TITLE_LINES_AFTER_HEADER;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.TITLE_PAGE_ORG_KIND;
import static com.diplom.report_backend.adapters.outbound.reportfile.ReportStyles.TITLE_PAGE_ORG_NAME;

@Component
public class DocxReportBuilder {

    private final ChartImageRenderer chartImageRenderer;

    public DocxReportBuilder(ChartImageRenderer chartImageRenderer) {
        this.chartImageRenderer = chartImageRenderer;
    }

    public byte[] build(ReportAggregate aggregate) {
        try (XWPFDocument docx = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            addTitlePage(docx, aggregate);
            addBodyPageBreak(docx);

            List<ReportSection> sections = ReportSection.fromAggregate(aggregate);
            for (int i = 0; i < sections.size(); i++) {
                ReportSection section = sections.get(i);
                String cleanChartTitle = ReportContentUtils.stripDatasetSuffix(section.chart().title());
                String figureCaption = "Рисунок " + (i + 1) + " - " + cleanChartTitle;
                String normalizedDescription = ReportContentUtils.normalizeDescription(
                        section.description().content(), section.chart().title(), cleanChartTitle);
                byte[] imageBytes = chartImageRenderer.toPngBytes(
                        chartImageRenderer.render(section.chart(), section.template()));

                XWPFParagraph imageParagraph = docx.createParagraph();
                XWPFRun imageRun = imageParagraph.createRun();
                imageRun.addPicture(
                        new ByteArrayInputStream(imageBytes),
                        XWPFDocument.PICTURE_TYPE_PNG,
                        "chart.png",
                        DOCX_CHART_WIDTH_EMU,
                        DOCX_CHART_HEIGHT_EMU);
                imageParagraph.setAlignment(ParagraphAlignment.CENTER);
                imageParagraph.setKeepNext(true);

                XWPFParagraph caption = docx.createParagraph();
                caption.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun captionRun = caption.createRun();
                captionRun.setItalic(true);
                captionRun.setText(figureCaption);

                addBlankLine(docx);

                XWPFParagraph description = docx.createParagraph();
                description.setAlignment(ParagraphAlignment.BOTH);
                description.setIndentationFirstLine(360);
                XWPFRun descriptionRun = description.createRun();
                descriptionRun.setText(normalizedDescription);

                if (i < sections.size() - 1) {
                    addBlankLine(docx);
                    addBlankLine(docx);
                }
            }

            addPageNumbers(docx);
            docx.write(output);
            return output.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to render DOCX report", exception);
        }
    }

    private void addTitlePage(XWPFDocument docx, ReportAggregate aggregate) {
        addCenteredParagraph(docx, TITLE_PAGE_ORG_KIND, true, DOCX_TITLE_HEADER_FONT_POINTS);
        addCenteredParagraph(docx, TITLE_PAGE_ORG_NAME, true, DOCX_TITLE_HEADER_FONT_POINTS);
        for (int i = 0; i < PDF_TITLE_LINES_AFTER_HEADER; i++) {
            addBlankLine(docx);
        }
        addCenteredParagraph(
                docx,
                ReportContentUtils.titlePageQuotedReportName(aggregate.reportName()),
                true,
                DOCX_TITLE_CENTER_FONT_POINTS
        );
        String periodLine = "за период с "
                + DATE_FORMATTER.format(aggregate.periodFrom())
                + " по "
                + DATE_FORMATTER.format(aggregate.periodTo());
        addCenteredParagraph(docx, periodLine, true, DOCX_TITLE_CENTER_FONT_POINTS);
    }

    private void addBodyPageBreak(XWPFDocument docx) {
        XWPFParagraph paragraph = docx.createParagraph();
        paragraph.createRun().addBreak(BreakType.PAGE);
    }

    private void addCenteredParagraph(XWPFDocument docx, String text, boolean bold, int fontSizePoints) {
        XWPFParagraph paragraph = docx.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = paragraph.createRun();
        run.setBold(bold);
        run.setFontSize(fontSizePoints);
        run.setText(text == null ? "" : text);
    }

    private void addBlankLine(XWPFDocument docx) {
        docx.createParagraph();
    }

    private void addPageNumbers(XWPFDocument docx) {
        CTSectPr sectPr = docx.getDocument().getBody().isSetSectPr()
                ? docx.getDocument().getBody().getSectPr()
                : docx.getDocument().getBody().addNewSectPr();
        org.apache.poi.xwpf.model.XWPFHeaderFooterPolicy policy =
                new org.apache.poi.xwpf.model.XWPFHeaderFooterPolicy(docx, sectPr);
        try {
            org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP footerCtp =
                    org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP.Factory.newInstance();
            XWPFParagraph footerParagraph = new XWPFParagraph(footerCtp, docx);
            footerParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun pageRun = footerParagraph.createRun();
            pageRun.setFontSize(DOCX_PAGE_NUMBER_FONT_POINTS);
            pageRun.getCTR().addNewFldChar().setFldCharType(STFldCharType.BEGIN);
            pageRun.getCTR().addNewInstrText().setStringValue("PAGE");
            pageRun.getCTR().addNewFldChar().setFldCharType(STFldCharType.END);
            policy.createFooter(STHdrFtr.DEFAULT, new XWPFParagraph[]{footerParagraph});
            sectPr.addNewTitlePg();
        } catch (Exception exception) {

        }
    }
}
