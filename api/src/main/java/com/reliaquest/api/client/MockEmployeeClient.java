package com.reliaquest.api.client;

import com.reliaquest.api.config.EmployeeApiProperties;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.MockEmployee;
import com.reliaquest.api.model.ServerResponse;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.RecoveryCallback;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class MockEmployeeClient {

    private final RestTemplate restTemplate;
    private final RetryTemplate retryTemplate;
    private final EmployeeApiProperties employeeApiProperties;

    public List<MockEmployee> getAllEmployees() {
        log.debug("Calling server module: {}", employeeApiProperties.getBaseUrl());
        
        // Recovery callback - only called if all retries fail
        RecoveryCallback<List<MockEmployee>> recoveryCallback = context -> {
            Throwable lastThrowable = context.getLastThrowable();
            if (lastThrowable instanceof HttpClientErrorException) {
                HttpClientErrorException httpException = (HttpClientErrorException) lastThrowable;
                if (httpException.getStatusCode().value() == 429) {
                    log.error("Rate limit exceeded after {} retries. Server module is rate limiting. Please wait 30-90 seconds.", 
                        context.getRetryCount() + 1);
                } else {
                    log.error("HTTP error after {} retries: Status {} - {}", 
                        context.getRetryCount() + 1, httpException.getStatusCode(), httpException.getMessage());
                }
            } else if (lastThrowable instanceof org.springframework.web.client.ResourceAccessException) {
                log.error("Connection error after {} retries: Cannot connect to server module. Error: {}", 
                    context.getRetryCount() + 1, lastThrowable.getMessage());
            } else {
                log.error("Error after {} retries: {} - {}", 
                    context.getRetryCount() + 1,
                    lastThrowable != null ? lastThrowable.getClass().getSimpleName() : "Unknown",
                    lastThrowable != null ? lastThrowable.getMessage() : "No exception details");
            }
            return List.of();
        };
        
        try {

            return retryTemplate.execute(context -> {
                //  log retry attempts
                if (context.getRetryCount() > 0) {
                    log.info("Retrying request (attempt {} of {})", 
                        context.getRetryCount() + 1, 
                        employeeApiProperties.getRetry().getMaxAttempts());
                }
                
                try {
                    ResponseEntity<ServerResponse<MockEmployee[]>> response = restTemplate.exchange(
                            employeeApiProperties.getBaseUrl(),
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<ServerResponse<MockEmployee[]>>() {});
                    
                    if (response.getBody() == null || response.getBody().getData() == null) {
                        log.warn("Server module returned empty data");
                        return List.<MockEmployee>of();
                    }
                    
                    if (response.getBody().getData().length == 0) {
                        return List.<MockEmployee>of();
                    }
                    
                    // Only log success message on first attempt or after retries
                    if (context.getRetryCount() == 0) {
                        log.debug("Successfully received {} employees from server module (first attempt)", 
                            response.getBody().getData().length);
                    } else {
                        log.info("Successfully received {} employees from server module (after {} retries)", 
                            response.getBody().getData().length, context.getRetryCount());
                    }
                    return Arrays.asList(response.getBody().getData());
                    
                } catch (Exception e) {
                    if (context.getRetryCount() == 0) {
                        log.debug("Exception on first attempt: {} - {}", 
                            e.getClass().getSimpleName(), e.getMessage());
                    } else {
                        log.warn("Exception on retry attempt {}: {} - {}", 
                            context.getRetryCount() + 1,
                            e.getClass().getSimpleName(), e.getMessage());
                    }
                    throw e;
                }
            }, recoveryCallback);
        } catch (Exception e) {
            log.error("Unexpected error in getAllEmployees: {} - {}", 
                e.getClass().getSimpleName(), e.getMessage(), e);
            return List.of();
        }
    }

    public MockEmployee getEmployeeById(UUID id) {
        String url = employeeApiProperties.getBaseUrl() + "/" + id;
        log.debug("Calling server module: {}", url);

        RecoveryCallback<MockEmployee> recoveryCallback = context -> {
            Throwable lastThrowable = context.getLastThrowable();
            if (lastThrowable instanceof HttpClientErrorException.NotFound) {
                log.debug("Employee not found after retries: {}", id);
                return null;
            }
            log.error("Error fetching employee by id after {} retries: {} - {}", 
                context.getRetryCount() + 1, id,
                lastThrowable != null ? lastThrowable.getMessage() : "Unknown error");
            return null;
        };

        try {
            return retryTemplate.execute(context -> {
                if (context.getRetryCount() > 0) {
                    log.info("Retrying getEmployeeById (attempt {} of {})", 
                        context.getRetryCount() + 1, employeeApiProperties.getRetry().getMaxAttempts());
                }

                try {
                    ResponseEntity<ServerResponse<MockEmployee>> response = restTemplate.exchange(
                            url, HttpMethod.GET, null, new ParameterizedTypeReference<ServerResponse<MockEmployee>>() {});
                    if (response.getBody() != null) {
                        return response.getBody().getData();
                    }
                    return null;
                } catch (HttpClientErrorException.NotFound e) {
                    // Don't retry on 404 - employee doesn't exist
                    log.debug("Employee not found: {}", id);
                    throw e;
                }
            }, recoveryCallback);
        } catch (HttpClientErrorException.NotFound e) {
            log.debug("Employee not found: {}", id);
            return null;
        } catch (Exception e) {
            log.error("Unexpected error in getEmployeeById: {} - {}", id, e.getMessage(), e);
            return null;
        }
    }

    public MockEmployee createEmployee(CreateEmployeeInput input) {
        log.debug("Creating employee via server module: {}", employeeApiProperties.getBaseUrl());

        RecoveryCallback<MockEmployee> recoveryCallback = context -> {
            Throwable lastThrowable = context.getLastThrowable();
            log.error("Error creating employee after {} retries: {} - {}", 
                context.getRetryCount() + 1,
                lastThrowable != null ? lastThrowable.getClass().getSimpleName() : "Unknown",
                lastThrowable != null ? lastThrowable.getMessage() : "No exception details");
            throw new RuntimeException("Failed to create employee after retries", lastThrowable);
        };

        try {
            return retryTemplate.execute(context -> {
                if (context.getRetryCount() > 0) {
                    log.info("Retrying createEmployee (attempt {} of {})", 
                        context.getRetryCount() + 1, employeeApiProperties.getRetry().getMaxAttempts());
                }

                try {
                    ResponseEntity<ServerResponse<MockEmployee>> response = restTemplate.exchange(
                            employeeApiProperties.getBaseUrl(),
                            HttpMethod.POST,
                            new HttpEntity<>(input),
                            new ParameterizedTypeReference<ServerResponse<MockEmployee>>() {});
                    if (response.getBody() != null && response.getBody().getData() != null) {
                        if (context.getRetryCount() == 0) {
                            log.debug("Successfully created employee (first attempt)");
                        } else {
                            log.info("Successfully created employee (after {} retries)", context.getRetryCount());
                        }
                        return response.getBody().getData();
                    }
                    throw new RuntimeException("Failed to create employee - no data in response");
                } catch (Exception e) {
                    if (context.getRetryCount() == 0) {
                        log.debug("Exception on first attempt: {} - {}", 
                            e.getClass().getSimpleName(), e.getMessage());
                    } else {
                        log.warn("Exception on retry attempt {}: {} - {}", 
                            context.getRetryCount() + 1, e.getClass().getSimpleName(), e.getMessage());
                    }
                    throw e;
                }
            }, recoveryCallback);
        } catch (RuntimeException e) {
            // Re-throw RuntimeException from recovery callback
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error in createEmployee: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            throw new RuntimeException("Failed to create employee", e);
        }
    }

    public boolean deleteEmployeeByName(String name) {
        log.debug("Deleting employee via server module: {} (name in body: {})", 
            employeeApiProperties.getBaseUrl(), name);

        RecoveryCallback<Boolean> recoveryCallback = context -> {
            Throwable lastThrowable = context.getLastThrowable();
            log.error("Error deleting employee after {} retries: {} - {}", 
                context.getRetryCount() + 1, name,
                lastThrowable != null ? lastThrowable.getMessage() : "Unknown error");
            return false;
        };

        try {
            return retryTemplate.execute(context -> {
                if (context.getRetryCount() > 0) {
                    log.info("Retrying deleteEmployeeByName (attempt {} of {})", 
                        context.getRetryCount() + 1, employeeApiProperties.getRetry().getMaxAttempts());
                }

                try {
                    DeleteEmployeeInput input = new DeleteEmployeeInput();
                    input.setName(name);
                    ResponseEntity<ServerResponse<Boolean>> response = restTemplate.exchange(
                            employeeApiProperties.getBaseUrl(),
                            HttpMethod.DELETE,
                            new HttpEntity<>(input),
                            new ParameterizedTypeReference<ServerResponse<Boolean>>() {});
                    if (response.getBody() != null) {
                        boolean deleted = Boolean.TRUE.equals(response.getBody().getData());
                        if (deleted && context.getRetryCount() > 0) {
                            log.info("Successfully deleted employee (after {} retries)", context.getRetryCount());
                        }
                        return deleted;
                    }
                    return false;
                } catch (Exception e) {
                    if (context.getRetryCount() == 0) {
                        log.debug("Exception on first attempt: {} - {}", 
                            e.getClass().getSimpleName(), e.getMessage());
                    } else {
                        log.warn("Exception on retry attempt {}: {} - {}", 
                            context.getRetryCount() + 1, e.getClass().getSimpleName(), e.getMessage());
                    }
                    throw e;
                }
            }, recoveryCallback);
        } catch (Exception e) {
            log.error("Unexpected error in deleteEmployeeByName: {} - {}", name, e.getMessage(), e);
            return false;
        }
    }
}
