package it.elia.f1betting.service;

import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.openf1.service.SessionReaderOpenF1Service;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@SpringBootTest
class SessionReaderOpenF1ServiceTests2 {

    @Autowired
    private SessionReaderOpenF1Service sessionServiceOpenF1;
    

    @Test
    void testListSessions_noFilters_returnsAllSessions() {
        // Call the service method
        List<SessionResponse> results = sessionServiceOpenF1.listSessions(null, 2024, "Spain");

        
        assertThat(results).hasSize(5);

    }
}