package com.diplom.report_backend.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfiguration {

    private static final String APP_PREFIX = "spring.datasource.";
    private static final String ANALYTICS_PREFIX = "analytics.datasource.";

    @Bean
    @Primary
    public DataSource dataSource(Environment env) {
        return hikariFrom(env, APP_PREFIX);
    }

    @Bean(name = "analyticsDataSource")
    public DataSource analyticsDataSource(Environment env) {
        return hikariFrom(env, ANALYTICS_PREFIX);
    }

    @Bean(name = "analyticsJdbcTemplate")
    public JdbcTemplate analyticsJdbcTemplate(
            @Qualifier("analyticsDataSource") DataSource analyticsDataSource
    ) {
        return new JdbcTemplate(analyticsDataSource);
    }

    private static HikariDataSource hikariFrom(Environment env, String prefix) {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(env.getRequiredProperty(prefix + "url"));
        ds.setUsername(env.getRequiredProperty(prefix + "username"));
        ds.setPassword(env.getRequiredProperty(prefix + "password"));
        ds.setDriverClassName(env.getRequiredProperty(prefix + "driver-class-name"));
        return ds;
    }
}


