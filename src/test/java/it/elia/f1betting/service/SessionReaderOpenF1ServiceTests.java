package it.elia.f1betting.service;

import it.elia.f1betting.controller.model.SessionDriver;
import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.openf1.client.OpenF1Client;
import it.elia.f1betting.openf1.model.OpenF1DriverDto;
import it.elia.f1betting.openf1.model.OpenF1SessionDto;
import it.elia.f1betting.openf1.service.SessionReaderOpenF1Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@SpringBootTest
class SessionReaderOpenF1ServiceTests {

    @MockitoBean
    private OpenF1Client testOpenF1Client;
    @Autowired
    private SessionReaderOpenF1Service sessionServiceOpenF1;
    
    // Test data
    private OpenF1SessionDto bahrainSession;
    private OpenF1SessionDto monzaSession;
    private OpenF1DriverDto verstappenDriver;
    private OpenF1DriverDto hamiltonDriver;
    private OpenF1DriverDto leclercDriver;

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
        Mockito.reset(testOpenF1Client);

        // Create test session data
        bahrainSession = Mockito.mock(OpenF1SessionDto.class);
        Mockito.when(bahrainSession.getSessionKey()).thenReturn(1001L);
        Mockito.when(bahrainSession.getSessionName()).thenReturn("Qualifying Bahrain");
        Mockito.when(bahrainSession.getSessionType()).thenReturn("qualifying");
        Mockito.when(bahrainSession.getCountry()).thenReturn("Bahrain");
        Mockito.when(bahrainSession.getYear()).thenReturn(2024);

        monzaSession = Mockito.mock(OpenF1SessionDto.class);
        Mockito.when(monzaSession.getSessionKey()).thenReturn(1002L);
        Mockito.when(monzaSession.getSessionName()).thenReturn("Race Monza");
        Mockito.when(monzaSession.getSessionType()).thenReturn("race");
        Mockito.when(monzaSession.getCountry()).thenReturn("Italy");
        Mockito.when(monzaSession.getYear()).thenReturn(2023);

        // Create test driver data
        verstappenDriver = Mockito.mock(OpenF1DriverDto.class);
        Mockito.when(verstappenDriver.getDriverNumber()).thenReturn(1);
        Mockito.when(verstappenDriver.getFullName()).thenReturn("Max Verstappen");

        hamiltonDriver = Mockito.mock(OpenF1DriverDto.class);
        Mockito.when(hamiltonDriver.getDriverNumber()).thenReturn(44);
        Mockito.when(hamiltonDriver.getFullName()).thenReturn("Lewis Hamilton");

        leclercDriver = Mockito.mock(OpenF1DriverDto.class);
        Mockito.when(leclercDriver.getDriverNumber()).thenReturn(16);
        Mockito.when(leclercDriver.getFullName()).thenReturn("Charles Leclerc");
    }

    @Test
    void testListSessions_noFilters_returnsAllSessions() {
        // Set up mock behavior for this test
        Mockito.when(testOpenF1Client.getSessions(null, null, null))
            .thenReturn(Arrays.asList(bahrainSession, monzaSession));
        
        // Mock behavior for driver data for each session
        Mockito.when(testOpenF1Client.getDriversBySession(1001L))
            .thenReturn(Arrays.asList(verstappenDriver, hamiltonDriver));
        Mockito.when(testOpenF1Client.getDriversBySession(1002L))
            .thenReturn(Collections.singletonList(leclercDriver));
        
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions(null, null, null);
        
        // Verify mock interactions
        Mockito.verify(testOpenF1Client).getSessions(null, null, null);
        Mockito.verify(testOpenF1Client).getDriversBySession(1001L);
        Mockito.verify(testOpenF1Client).getDriversBySession(1002L);
        
        assertThat(results).hasSize(2);
        
        // Verify first session details
        SessionResponse bahrain = results.stream()
            .filter(e -> e.getId().equals(1001L))
            .findFirst()
            .orElseThrow();
            
        assertThat(bahrain.getName()).isEqualTo("Qualifying Bahrain");
        assertThat(bahrain.getType()).isEqualTo("qualifying");
        assertThat(bahrain.getCountry()).isEqualTo("Bahrain");
        assertThat(bahrain.getYear()).isEqualTo(2024);
        assertThat(bahrain.getDrivers()).hasSize(2);
        
        assertThat(bahrain.getDrivers())
            .extracting(SessionDriver::getFullName)
            .containsExactlyInAnyOrder("Max Verstappen", "Lewis Hamilton");
            
        assertThat(bahrain.getDrivers())
            .extracting(SessionDriver::getDriverId)
            .containsExactlyInAnyOrder(1, 44);
            
        // Verify second session details
        SessionResponse monza = results.stream()
            .filter(e -> e.getId().equals(1002L))
            .findFirst()
            .orElseThrow();
            
        assertThat(monza.getName()).isEqualTo("Race Monza");
        assertThat(monza.getType()).isEqualTo("race");
        assertThat(monza.getCountry()).isEqualTo("Italy");
        assertThat(monza.getYear()).isEqualTo(2023);
        assertThat(monza.getDrivers()).hasSize(1);
        
        assertThat(monza.getDrivers().get(0).getFullName()).isEqualTo("Charles Leclerc");
        assertThat(monza.getDrivers().get(0).getDriverId()).isEqualTo(16);
    }

    @Test
    void testListSessions_filterBySessionType() {
        // Set up mock behavior for this test
        Mockito.when(testOpenF1Client.getSessions(eq("qualifying"), eq(null), eq(null)))
            .thenReturn(Collections.singletonList(bahrainSession));
        
        // Mock behavior for driver data
        Mockito.when(testOpenF1Client.getDriversBySession(1001L))
            .thenReturn(Arrays.asList(verstappenDriver, hamiltonDriver));
        
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions("qualifying", null, null);
        
        // Verify mock interactions
        Mockito.verify(testOpenF1Client).getSessions(eq("qualifying"), eq(null), eq(null));
        Mockito.verify(testOpenF1Client).getDriversBySession(1001L);
        
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Qualifying Bahrain");
        assertThat(results.get(0).getType()).isEqualTo("qualifying");
    }

    @Test
    void testListSessions_filterByYear() {
        // Set up mock behavior for this test
        Mockito.when(testOpenF1Client.getSessions(eq(null), eq(2024), eq(null)))
            .thenReturn(Collections.singletonList(bahrainSession));
        
        // Mock behavior for driver data
        Mockito.when(testOpenF1Client.getDriversBySession(1001L))
            .thenReturn(Arrays.asList(verstappenDriver, hamiltonDriver));
        
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions(null, 2024, null);
        
        // Verify mock interactions
        Mockito.verify(testOpenF1Client).getSessions(eq(null), eq(2024), eq(null));
        Mockito.verify(testOpenF1Client).getDriversBySession(1001L);
        
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Qualifying Bahrain");
        assertThat(results.get(0).getYear()).isEqualTo(2024);
    }

    @Test
    void testListSessions_filterByCountry() {
        // Set up mock behavior for this test
        Mockito.when(testOpenF1Client.getSessions(eq(null), eq(null), eq("Bahrain")))
            .thenReturn(Collections.singletonList(bahrainSession));
        
        // Mock behavior for driver data
        Mockito.when(testOpenF1Client.getDriversBySession(1001L))
            .thenReturn(Arrays.asList(verstappenDriver, hamiltonDriver));
        
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions(null, null, "Bahrain");
        
        // Verify mock interactions
        Mockito.verify(testOpenF1Client).getSessions(eq(null), eq(null), eq("Bahrain"));
        Mockito.verify(testOpenF1Client).getDriversBySession(1001L);
        
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Qualifying Bahrain");
        assertThat(results.get(0).getCountry()).isEqualTo("Bahrain");
    }

    @Test
    void testListSessions_combinedFilters() {
        // Set up mock behavior for this test
        Mockito.when(testOpenF1Client.getSessions(eq("qualifying"), eq(2024), eq("Bahrain")))
            .thenReturn(Collections.singletonList(bahrainSession));
        
        // Mock behavior for driver data
        Mockito.when(testOpenF1Client.getDriversBySession(1001L))
            .thenReturn(Arrays.asList(verstappenDriver, hamiltonDriver));
        
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions("qualifying", 2024, "Bahrain");
        
        // Verify mock interactions
        Mockito.verify(testOpenF1Client).getSessions(eq("qualifying"), eq(2024), eq("Bahrain"));
        Mockito.verify(testOpenF1Client).getDriversBySession(1001L);
        
        assertThat(results).hasSize(1);
        SessionResponse session = results.get(0);
        assertThat(session.getName()).isEqualTo("Qualifying Bahrain");
        assertThat(session.getType()).isEqualTo("qualifying");
        assertThat(session.getCountry()).isEqualTo("Bahrain");
        assertThat(session.getYear()).isEqualTo(2024);
    }

    @Test
    void testListSessions_noMatchingSessions_returnsEmptyList() {
        // Set up mock behavior for this test - empty list when country doesn't exist
        Mockito.when(testOpenF1Client.getSessions(eq(null), eq(null), eq("NonExistentCountry")))
            .thenReturn(Collections.emptyList());
        
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions(null, null, "NonExistentCountry");
        
        // Verify mock interactions
        Mockito.verify(testOpenF1Client).getSessions(eq(null), eq(null), eq("NonExistentCountry"));
        // No driver data should be fetched for non-existent sessions
        Mockito.verify(testOpenF1Client, Mockito.never()).getDriversBySession(any());
        
        assertThat(results).isEmpty();
    }

    @Test
    void testDriverMarketOdds_areWithinExpectedRange() {
        // Set up mock behavior for this test
        Mockito.when(testOpenF1Client.getSessions(null, null, null))
            .thenReturn(Arrays.asList(bahrainSession, monzaSession));
        
        // Mock behavior for driver data for each session
        Mockito.when(testOpenF1Client.getDriversBySession(1001L))
            .thenReturn(Arrays.asList(verstappenDriver, hamiltonDriver));
        Mockito.when(testOpenF1Client.getDriversBySession(1002L))
            .thenReturn(Collections.singletonList(leclercDriver));
        
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions(null, null, null);
        
        // Verify mock interactions
        Mockito.verify(testOpenF1Client).getSessions(null, null, null);
        Mockito.verify(testOpenF1Client).getDriversBySession(1001L);
        Mockito.verify(testOpenF1Client).getDriversBySession(1002L);
        
        // Get all driver markets from all sessions
        List<SessionDriver> allDriverMarkets = results.stream()
            .flatMap(session -> session.getDrivers().stream())
            .toList();
            
        // Verify odds are within expected range (2-4)
        assertThat(allDriverMarkets)
            .extracting(SessionDriver::getOdds)
            .allSatisfy(odds -> {
                assertThat(odds).isGreaterThanOrEqualTo(2);
                assertThat(odds).isLessThanOrEqualTo(4);
            });
    }
}