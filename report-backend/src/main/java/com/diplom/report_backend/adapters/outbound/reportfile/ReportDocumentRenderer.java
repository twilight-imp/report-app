package com.diplom.report_backend.adapters.outbound.reportfile;

import com.diplom.report_backend.domain.report.model.ReportAggregate;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import org.springframework.stereotype.Component;

@Component
public class ReportDocumentRenderer {

    private final PdfReportBuilder pdfReportBuilder;
    private final DocxReportBuilder docxReportBuilder;

    public ReportDocumentRenderer(PdfReportBuilder pdfReportBuilder, DocxReportBuilder docxReportBuilder) {
        this.pdfReportBuilder = pdfReportBuilder;
        this.docxReportBuilder = docxReportBuilder;
    }

    public RenderedReportFile render(ReportAggregate aggregate) {
        ReportOutputFormat format = aggregate.outputFormat();
        String extension = format == ReportOutputFormat.DOCX ? "docx" : "pdf";
        String mimeType = format == ReportOutputFormat.DOCX
                ? "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                : "application/pdf";
        String fileName = aggregate.reportName().replaceAll("\\s+", "_") + "." + extension;
        String key = "reports/" + aggregate.id() + "/" + fileName;
        byte[] content = format == ReportOutputFormat.DOCX
                ? docxReportBuilder.build(aggregate)
                : pdfReportBuilder.build(aggregate);
        return new RenderedReportFile(key, fileName, mimeType, content);
    }

    public record RenderedReportFile(
            String storageKey,
            String fileName,
            String mimeType,
            byte[] content
    ) {
    }
}
