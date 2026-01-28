package com.reliaquest.api.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Configuration
@EnableRetry
@RequiredArgsConstructor
public class RestClientConfig {

    private final EmployeeApiProperties employeeApiProperties;

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(employeeApiProperties.getTimeout().getConnect());
        factory.setReadTimeout(employeeApiProperties.getTimeout().getRead());

        return builder.requestFactory(() -> factory).build();
    }

    @Bean
    public RetryTemplate retryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();

        // Custom retry policy that retries on rate limiting (429) and connection errors
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy() {
            @Override
            public boolean canRetry(org.springframework.retry.RetryContext context) {
                Throwable lastThrowable = context.getLastThrowable();
                
                // If no exception yet, check if we have attempts remaining (initial check)
                if (lastThrowable == null) {
                    // This is the initial check before first attempt - allow if we have attempts left
                    return context.getRetryCount() < employeeApiProperties.getRetry().getMaxAttempts() - 1;
                }

                // We have an exception - check if we should retry based on exception type
                log.debug("Checking if can retry. Exception type: {}, Attempt: {}", 
                    lastThrowable.getClass().getSimpleName(), context.getRetryCount() + 1);

                // Retry on rate limiting (429) Too Many Requests
                if (lastThrowable instanceof HttpClientErrorException) {
                    HttpClientErrorException httpException = (HttpClientErrorException) lastThrowable;
                    if (httpException.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                        log.info("Rate limited (429) - will retry. Attempt: {} of {}", 
                            context.getRetryCount() + 1, employeeApiProperties.getRetry().getMaxAttempts());
                        return super.canRetry(context);
                    } else {
                        log.warn("HTTP error (not 429): Status {} - {}. Will not retry.", 
                            httpException.getStatusCode(), httpException.getMessage());
                        return false;
                    }
                }

                // Retry on connection errors (server not accessible, timeouts)
                if (lastThrowable instanceof org.springframework.web.client.ResourceAccessException) {
                    log.info("Connection error - will retry. Attempt: {} of {}, Error: {}", 
                        context.getRetryCount() + 1, 
                        employeeApiProperties.getRetry().getMaxAttempts(),
                        lastThrowable.getMessage());
                    return super.canRetry(context);
                }

                // Don't retry on other exceptions
                log.debug("Exception type {} is not retryable. Will not retry.", 
                    lastThrowable.getClass().getSimpleName());
                return false;
            }
        };
        retryPolicy.setMaxAttempts(employeeApiProperties.getRetry().getMaxAttempts());
        retryTemplate.setRetryPolicy(retryPolicy);

        // Exponential backoff: server rate limit is 30-90 seconds, so we wait longer between retries
        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(employeeApiProperties.getRetry().getInitialDelay());
        backOffPolicy.setMultiplier(employeeApiProperties.getRetry().getMultiplier());
        backOffPolicy.setMaxInterval(employeeApiProperties.getRetry().getMaxDelay());
        retryTemplate.setBackOffPolicy(backOffPolicy);

        return retryTemplate;
    }
}
