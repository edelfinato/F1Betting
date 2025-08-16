package it.elia.f1betting.openf1.service;

import it.elia.f1betting.controller.model.SessionDriver;
import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.openf1.client.OpenF1Client;
import it.elia.f1betting.openf1.model.OpenF1DriverDto;
import it.elia.f1betting.openf1.model.OpenF1SessionDto;
import it.elia.f1betting.service.session.SessionReaderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Implementation of SessionService that uses the OpenF1 API directly
 * through the OpenF1Client.
 */
@Service
@RequiredArgsConstructor
public class SessionReaderOpenF1Service implements SessionReaderService {

    private final OpenF1Client openF1Client;
    private final RandomGenerator randomGenerator = RandomGenerator.getDefault();

    @Override
    public List<SessionResponse> listSessions(String sessionType, Integer year, String country) {
        // Get sessions from OpenF1 API
        List<OpenF1SessionDto> sessions = openF1Client.getSessions(sessionType, year, country);
        
        // Convert each session to a SessionResponse
        List<SessionResponse> responses = new ArrayList<>();
        for (OpenF1SessionDto session : sessions) {
            // Get drivers for this session
            List<OpenF1DriverDto> drivers = openF1Client.getDriversBySession(session.getSessionKey());
            
            // Map to DriverMarketDto with random odds between 2-5
            List<SessionDriver> driverMarket = drivers.stream()
                    .map(this::mapToDriverMarketDto)
                    .toList();

            // Build and add the session response
            SessionResponse response = SessionResponse.builder()
                    .id(session.getSessionKey())
                    .externalId(session.getSessionKey())
                    .name(session.getSessionName())
                    .type(session.getSessionType())
                    .country(session.getCountry())
                    .year(session.getYear())
                    .drivers(driverMarket)
                    .build();
            
            responses.add(response);
        }
        
        return responses;
    }

    /**
     * Maps an OpenF1DriverDto to a DriverMarketDto with random odds
     */
    private SessionDriver mapToDriverMarketDto(OpenF1DriverDto driver) {
        final SessionDriver.SessionDriverBuilder builder = SessionDriver.builder();
        return builder
                .driverId(driver.getDriverNumber())
                .fullName(driver.getFullName())
                .odds(randomGenerator.nextInt(2,5))
                .build();
    }
}