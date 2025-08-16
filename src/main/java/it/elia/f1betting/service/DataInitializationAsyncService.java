package it.elia.f1betting.service;

import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.persistence.entity.DriverEntity;
import it.elia.f1betting.service.session.SessionReaderService;
import it.elia.f1betting.service.session.SessionWriterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service responsible for initializing the database with F1 data at application startup.
 * It fetches data from the OpenF1 API for 4 countries and populates the Session and Driver tables.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataInitializationAsyncService {

    private final SessionReaderService sessionReaderOpenF1Service;
    private final SessionWriterService sessionDBService;

    private static final List<String> COUNTRIES = List.of(
            "Italy", 
            "United Kingdom", 
            "Spain", 
            "Monaco"
    );

    /**
     * Initializes the database with F1 data when the application starts.
     * This method is triggered automatically when Spring Boot's ApplicationReadyEvent is fired.
     */
    @Async
    public void initializeData() {
        log.info("Starting database initialization with F1 data for countries: {}", COUNTRIES);
        
        // Create a map to track drivers to avoid duplicates
        Map<Integer, DriverEntity> driverMap = new ConcurrentHashMap<>();

        // Create list to store all CompletableFuture objects
        List<CompletableFuture<Boolean>> futures = new ArrayList<>();

        // Process each country
        for (String country : COUNTRIES) {
            futures.add(getAndStore(country, driverMap));
        }

        try {
            final List<Boolean> allResults = getAllResults(futures);
            log.info("Database initialization completed successfully " + allResults);
        } catch (Exception e) {
            log.error("Error during database initialization: {}", e.getMessage(), e);
        }
    }

    public static <T> List<T> getAllResults(List<CompletableFuture<T>> futures) {
        // Wait for all to complete
        CompletableFuture<Void> allDoneFuture = CompletableFuture
                .allOf(futures.toArray(new CompletableFuture[0]));

        // Join all and collect results
        return allDoneFuture.thenApply(v ->
                futures.stream()
                        .map(CompletableFuture::join) // no checked exceptions
                        .toList()
        ).join();
    }


    @Async
    protected CompletableFuture<Boolean> getAndStore(final String country, final Map<Integer, DriverEntity> driverMap) {
        log.info("Fetching data for country: {}", country);
        List<SessionResponse> sessions = sessionReaderOpenF1Service.listSessions(null, null, country);
        return sessionDBService.storeSessions(sessions, driverMap).thenApply(v -> true);
    }
}