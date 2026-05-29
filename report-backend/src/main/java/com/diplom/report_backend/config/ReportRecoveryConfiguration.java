package com.diplom.report_backend.config;

import com.diplom.report_backend.application.report.ReportStaleRecoverySettings;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ReportStaleRecoverySettings.class)
public class ReportRecoveryConfiguration {

    @Bean
    com.diplom.report_backend.domain.report.service.ReportFactory reportFactory() {
        return new com.diplom.report_backend.domain.report.service.ReportFactory();
    }

    @Bean
    com.diplom.report_backend.domain.report.service.ReportGenerationDomainService reportGenerationDomainService() {
        return new com.diplom.report_backend.domain.report.service.ReportGenerationDomainService();
    }
}
