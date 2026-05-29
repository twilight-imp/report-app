package com.diplom.report_backend.config;


public record AuthenticatedUser(
        String externalId,
        String username,
        String displayName
) {
}
