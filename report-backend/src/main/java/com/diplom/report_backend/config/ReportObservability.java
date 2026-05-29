package com.diplom.report_backend.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;


@Component
public class ReportObservability {

    private final MeterRegistry meterRegistry;

    public ReportObservability(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public Timer.Sample startGeneration() {
        return Timer.start(meterRegistry);
    }

    public void recordGenerationSuccess(Timer.Sample sample) {
        sample.stop(Timer.builder("report.generation.duration")
                .description("Длительность фоновой генерации отчёта")
                .tag("outcome", "success")
                .register(meterRegistry));
        meterRegistry.counter("report.generation.total", "outcome", "success").increment();
    }
    public void recordGenerationFailure(Timer.Sample sample) {
        sample.stop(Timer.builder("report.generation.duration")
                .description("Длительность фоновой генерации отчёта")
                .tag("outcome", "failure")
                .register(meterRegistry));
        meterRegistry.counter("report.generation.total", "outcome", "failure").increment();
    }
    public void recordStaleRecovered(int count) {
        if (count > 0) {
            meterRegistry.counter("report.stale.recovered").increment(count);
        }
    }
}

