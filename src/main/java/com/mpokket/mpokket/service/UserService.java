package com.mpokket.mpokket.service;

import com.mpokket.mpokket.dto.UserRequest;
import com.mpokket.mpokket.entity.IdempotencyRecord;
import com.mpokket.mpokket.entity.User;
import com.mpokket.mpokket.exception.UserNotFoundException;
import com.mpokket.mpokket.metrics.MetricsService;
import com.mpokket.mpokket.repository.IdempotencyRepository;
import com.mpokket.mpokket.repository.UserRepository;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final IdempotencyRepository idempotencyRepository;
    private final MetricsService metricsService;

    @Retry(name = "dbRetry")
    @CircuitBreaker(name = "dbCircuitBreaker", fallbackMethod = "fallbackCreate")
    public User createUser(UserRequest request, String idempotencyKey) {

        long start = System.currentTimeMillis();
        metricsService.incrementTotal();

        try {

            // 🔹 Check idempotency record first
            IdempotencyRecord record =
                    idempotencyRepository.findById(idempotencyKey).orElse(null);

            if (record != null) {
                User existing = userRepository.findById(record.getUserId())
                        .orElseThrow(() ->
                                new UserNotFoundException(record.getUserId()));

                metricsService.incrementSuccess();
                metricsService.recordLatency(System.currentTimeMillis() - start);
                return existing;
            }

            // 🔹 Create new user
            User user = User.builder()
                    .userId(request.getUserId())
                    .name(request.getName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .createdAt(Instant.now())
                    .build();

            userRepository.save(user);

            // 🔹 Save idempotency record
            idempotencyRepository.save(
                    IdempotencyRecord.builder()
                            .idempotencyKey(idempotencyKey)
                            .userId(user.getUserId())
                            .build()
            );

            metricsService.incrementSuccess();
            metricsService.recordLatency(System.currentTimeMillis() - start);

            return user;

        } catch (Exception e) {

            metricsService.incrementFailure();
            metricsService.recordLatency(System.currentTimeMillis() - start);

            throw e; // 🔹 GlobalExceptionHandler will handle response
        }
    }

    // 🔹 Circuit breaker fallback
    public User fallbackCreate(UserRequest request,
                               String idempotencyKey,
                               Throwable t) {
        throw new RuntimeException("Database unavailable. Please retry later.");
    }

    // 🔹 GET user
    public User getUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}