package com.diplom.report_backend.adapters.outbound;

import com.diplom.report_backend.adapters.outbound.reportfile.ReportDocumentRenderer;
import com.diplom.report_backend.application.report.port.ReportFilePort;
import com.diplom.report_backend.domain.report.model.ReportAggregate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@ConditionalOnProperty(name = "storage.type", havingValue = "local", matchIfMissing = true)
public class LocalReportFileAdapter implements ReportFilePort {

    private final ReportDocumentRenderer documentRenderer;

    public LocalReportFileAdapter(ReportDocumentRenderer documentRenderer) {
        this.documentRenderer = documentRenderer;
    }

    @Override
    public FileArtifact buildAndStore(ReportAggregate aggregate) {
        ReportDocumentRenderer.RenderedReportFile rendered = documentRenderer.render(aggregate);
        Path storageRoot = Paths.get("storage");
        Path filePath = storageRoot.resolve(rendered.storageKey());
        try {
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, rendered.content());
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to write report file", exception);
        }
        return new FileArtifact(
                rendered.storageKey(),
                rendered.fileName(),
                rendered.mimeType(),
                rendered.content().length
        );
    }

    @Override
    public FileContent load(String storageKey) {
        Path filePath = Paths.get("storage").resolve(storageKey);
        try {
            return new FileContent(Files.readAllBytes(filePath));
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read report file", exception);
        }
    }
}
