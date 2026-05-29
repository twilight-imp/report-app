package com.diplom.report_backend.config;

import com.diplom.report_backend.adapters.inbound.rest.report.dto.CreateReportRequest;
import com.diplom.report_backend.application.exception.ValidationException;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class ReportUserResolver {

    private static final String DEV_EXTERNAL_ID = "analyst-demo";
    private static final String DEV_DISPLAY_NAME = "Аналитик";

    private final Environment environment;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    public ReportUserResolver(
            Environment environment,
            AuthenticatedUserResolver authenticatedUserResolver
    ) {
        this.environment = environment;
        this.authenticatedUserResolver = authenticatedUserResolver;
    }

    public ResolvedReportAuthor resolveCurrentAuthor() {
        if (SecurityConfig.isKeycloakProfile(environment)) {
            AuthenticatedUser user = authenticatedUserResolver.currentUser()
                    .orElseThrow(() -> new ValidationException("Требуется аутентификация"));
            return new ResolvedReportAuthor(user.externalId(), user.displayName());
        }
        return new ResolvedReportAuthor(DEV_EXTERNAL_ID, DEV_DISPLAY_NAME);
    }

    public ResolvedReportAuthor resolveForCreate(CreateReportRequest request) {
        if (SecurityConfig.isKeycloakProfile(environment)) {
            AuthenticatedUser user = authenticatedUserResolver.currentUser()
                    .orElseThrow(() -> new ValidationException("Требуется аутентификация"));
            return new ResolvedReportAuthor(user.externalId(), user.displayName());
        }
        String externalId = blankToNull(request.createdByExternalId());
        String displayName = blankToNull(request.createdByDisplayName());
        if (externalId == null) {
            externalId = DEV_EXTERNAL_ID;
        }
        if (displayName == null) {
            displayName = DEV_DISPLAY_NAME;
        }
        return new ResolvedReportAuthor(externalId, displayName);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record ResolvedReportAuthor(String externalId, String displayName) {
    }
}
