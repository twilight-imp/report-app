package com.diplom.report_backend.adapters.outbound.reportfile;

import java.time.format.DateTimeFormatter;


public final class ReportStyles {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static final float PDF_MARGIN_BOTTOM = 50f;
    public static final float PDF_MARGIN_TOP = 50f;
    public static final float PDF_SECTION_GAP = 16f;
    public static final float PDF_GAP_CAPTION_TO_DESCRIPTION = 22f;
    public static final float PDF_BODY_CONTENT_TOP = 772f;
    public static final float PDF_BODY_MARGIN_LEFT = 50f;
    public static final float PDF_BODY_CONTENT_WIDTH = 500f;
    public static final float PDF_CHART_IMAGE_HEIGHT = 220f;
    public static final float PDF_CHART_IMAGE_WIDTH = 500f;
    public static final float PDF_FIGURE_CAPTION_GAP = 16f;
    public static final float PDF_CAPTION_FONT_SIZE = 11f;
    public static final float PDF_BODY_FONT_SIZE = 11f;
    public static final float PDF_LINE_LEADING = 4f;
    public static final float PDF_GAP_DESCRIPTION_TO_NEXT_FIGURE =
            2f * (PDF_BODY_FONT_SIZE + PDF_LINE_LEADING);
    public static final float PDF_PAGE_NUMBER_FONT_SIZE = 12f;
    public static final float PDF_TITLE_HEADER_FONT_SIZE = 14f;
    public static final float PDF_TITLE_CENTER_FONT_SIZE = 18f;
    public static final float PDF_TITLE_HEADER_LINE_HEIGHT = 20f;
    public static final int PDF_TITLE_LINES_AFTER_HEADER = 6;

    public static final int DOCX_CHART_WIDTH_EMU = (int) org.apache.poi.util.Units.toEMU(480);
    public static final int DOCX_CHART_HEIGHT_EMU = (int) org.apache.poi.util.Units.toEMU(220);


    public static final int DOCX_TITLE_HEADER_FONT_POINTS = 14;
    public static final int DOCX_TITLE_CENTER_FONT_POINTS = 18;
    public static final int DOCX_PAGE_NUMBER_FONT_POINTS = 12;

    public static final String TITLE_PAGE_ORG_KIND = "Акционерное общество";
    public static final String TITLE_PAGE_ORG_NAME =
            "«Научно-исследовательский и проектно \u2013 конструкторский институт информатизации, автоматизации и связи на железнодорожном транспорте»";

    private ReportStyles() {
    }

    public static float pdfFigureOnlyHeight() {
        return PDF_CHART_IMAGE_HEIGHT
                + PDF_FIGURE_CAPTION_GAP
                + (PDF_CAPTION_FONT_SIZE + PDF_LINE_LEADING);
    }
}
