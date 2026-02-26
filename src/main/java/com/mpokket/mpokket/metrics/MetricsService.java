package com.mpokket.mpokket.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final MeterRegistry registry;

    public void incrementTotal() {
        registry.counter("total_requests").increment();
    }

    public void incrementSuccess() {
        registry.counter("success_count").increment();
    }

    public void incrementFailure() {
        registry.counter("failure_count").increment();
    }

    public void recordLatency(long durationMs) {
        registry.timer("request_latency_ms")
                .record(durationMs, TimeUnit.MILLISECONDS);
    }
}