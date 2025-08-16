package it.elia.f1betting.openf1.client;

import it.elia.f1betting.openf1.model.OpenF1DriverDto;
import it.elia.f1betting.openf1.model.OpenF1SessionDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OpenF1Client {
    private final RestClient restClient;

    public OpenF1Client(RestClient restClient) {
        this.restClient = restClient;
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 10000)
    )
    public List<OpenF1SessionDto> getSessions(String sessionType, Integer year, String country) {
        log.debug("Fetching sessions with type={}, year={}, country={}", sessionType, year, country);
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        if (sessionType != null && !sessionType.isBlank()) params.add("session_type", sessionType);
        if (year != null) params.add("year", String.valueOf(year));
        if (country != null && !country.isBlank()) params.add("country_name", country);
        try {
            // The OpenF1 sessions endpoint
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/sessions").queryParams(params).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.warn("Rate limit exceeded when fetching sessions. Will retry. Error: {}", e.getMessage());
            throw e;
        }
    }
    
    @Recover
    public List<OpenF1SessionDto> recoverGetSessions(HttpClientErrorException.TooManyRequests e, String sessionType, Integer year, String country) {
        log.error("Failed to fetch sessions after multiple retries due to rate limiting: {}", e.getMessage());
        return Collections.emptyList();
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 10000)
    )
    public List<OpenF1DriverDto> getDriversBySession(Long sessionKey) {
        log.debug("Fetching drivers for session key={}", sessionKey);
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        if (sessionKey != null) params.add("session_key", String.valueOf(sessionKey));
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/drivers").queryParams(params).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.warn("Rate limit exceeded when fetching drivers for session {}. Will retry. Error: {}", sessionKey, e.getMessage());
            throw e;
        }
    }
    
    @Recover
    public List<OpenF1DriverDto> recoverGetDriversBySession(HttpClientErrorException.TooManyRequests e, Long sessionKey) {
        log.error("Failed to fetch drivers for session {} after multiple retries due to rate limiting: {}", sessionKey, e.getMessage());
        return Collections.emptyList();
    }
}
