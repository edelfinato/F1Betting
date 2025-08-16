package it.elia.f1betting.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Service responsible for initializing the database with F1 data at application startup.
 * It fetches data from the OpenF1 API for 4 countries and populates the Session and Driver tables.
 */
@Service
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializationService {
    private final DataInitializationAsyncService dataInitializationAsyncService;

    @EventListener(classes = {ApplicationReadyEvent.class})
    public void initializeOnStartup() {
        dataInitializationAsyncService.initializeData();
    }

}