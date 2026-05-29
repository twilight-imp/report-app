package com.diplom.report_backend.adapters.outbound;

import com.diplom.report_backend.adapters.outbound.reportfile.ReportDocumentRenderer;
import com.diplom.report_backend.application.report.port.ReportFilePort;
import com.diplom.report_backend.config.StorageProperties;
import com.diplom.report_backend.domain.report.model.ReportAggregate;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

@Component
@ConditionalOnProperty(name = "storage.type", havingValue = "minio")
public class ReportFileMinioAdapter implements ReportFilePort {

    private final MinioClient minioClient;
    private final StorageProperties storageProperties;
    private final ReportDocumentRenderer documentRenderer;

    public ReportFileMinioAdapter(
            MinioClient minioClient,
            StorageProperties storageProperties,
            ReportDocumentRenderer documentRenderer
    ) {
        this.minioClient = minioClient;
        this.storageProperties = storageProperties;
        this.documentRenderer = documentRenderer;
    }

    @Override
    public FileArtifact buildAndStore(ReportAggregate aggregate) {
        ReportDocumentRenderer.RenderedReportFile rendered = documentRenderer.render(aggregate);
        byte[] bytes = rendered.content();
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(storageProperties.getMinio().getBucket())
                            .object(rendered.storageKey())
                            .contentType(rendered.mimeType())
                            .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                            .build()
            );
            return new FileArtifact(
                    rendered.storageKey(),
                    rendered.fileName(),
                    rendered.mimeType(),
                    bytes.length
            );
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to store report file in MinIO", exception);
        }
    }

    @Override
    public FileContent load(String storageKey) {
        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(storageProperties.getMinio().getBucket())
                        .object(storageKey)
                        .build()
        );
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            stream.transferTo(output);
            return new FileContent(output.toByteArray());
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load report file from MinIO", exception);
        }
    }
}
