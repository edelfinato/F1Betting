package it.elia.f1betting.service;

import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.persistence.entity.DriverEntity;
import it.elia.f1betting.persistence.entity.SessionDriverEntity;
import it.elia.f1betting.persistence.entity.SessionDriverId;
import it.elia.f1betting.persistence.entity.SessionEntity;
import it.elia.f1betting.persistence.repository.DriverRepository;
import it.elia.f1betting.persistence.repository.SessionDriverRepository;
import it.elia.f1betting.persistence.repository.SessionRepository;
import it.elia.f1betting.service.session.SessionDBService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SessionDBServiceTests {

    @Autowired
    private SessionDBService sessionServiceDB;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private SessionDriverRepository sessionDriverRepository;


    @BeforeEach
    void setUp() {
        // Clean in FK order
        sessionDriverRepository.deleteAll();
        sessionRepository.deleteAll();
        driverRepository.deleteAll();

        // Drivers
        DriverEntity max = DriverEntity.builder().name("Max Verstappen").externalSessionKey(null).provider("openf1").build();
        DriverEntity lewis = DriverEntity.builder().name("Lewis Hamilton").externalSessionKey(null).provider("openf1").build();
        DriverEntity charles = DriverEntity.builder().name("Charles Leclerc").externalSessionKey(null).provider("openf1").build();
        max = driverRepository.save(max);
        lewis = driverRepository.save(lewis);
        charles = driverRepository.save(charles);

        // Sessions
        SessionEntity sA = SessionEntity.builder()
                .externalSessionKey(1001L)
                .provider("openf1")
                .sessionName("Qualifying Bahrain")
                .sessionType("qualifying")
                .country("Bahrain")
                .year(2024)
                .status(SessionEntity.Status.ACTIVE)
                .build();
        SessionEntity sB = SessionEntity.builder()
                .externalSessionKey(null)
                .provider(null)
                .sessionName("Race Monza")
                .sessionType("race")
                .country("Italy")
                .year(2023)
                .status(SessionEntity.Status.ACTIVE)
                .build();
        SessionEntity sC = SessionEntity.builder()
                .externalSessionKey(1002L)
                .provider("openf1")
                .sessionName("FP1 Monza")
                .sessionType("practice")
                .country("Italy")
                .year(2024)
                .status(SessionEntity.Status.ACTIVE
                )
                .build();
        SessionEntity sD = SessionEntity.builder()
                .externalSessionKey(null)
                .provider("openf1")
                .sessionName("Race Bahrain")
                .sessionType("race")
                .country("Bahrain")
                .year(2024)
                .status(SessionEntity.Status.ACTIVE)
                .build();
        SessionEntity sE = SessionEntity.builder()
                .externalSessionKey(1003L)
                .provider("openf1")
                .sessionName("FP2 Monza")
                .sessionType("practice")
                .country("Italy")
                .year(null)
                .status(SessionEntity.Status.ACTIVE)
                .build();

        sA = sessionRepository.save(sA);
        sB = sessionRepository.save(sB);
        sC = sessionRepository.save(sC);
        sD = sessionRepository.save(sD);
        sE = sessionRepository.save(sE);

        // Session-Driver odds
        // For A (10): Max 150, Lewis 200
        sessionDriverRepository.save(SessionDriverEntity.builder()
                .id(SessionDriverId.of(sA.getId(), max.getId()))
                .session(sA)
                .driver(max)
                .odds(150)
                .build());
        sessionDriverRepository.save(SessionDriverEntity.builder()
                .id(SessionDriverId.of(sA.getId(), lewis.getId()))
                .session(sA)
                .driver(lewis)
                .odds(200)
                .build());

        // For B (11): Lewis 180
        sessionDriverRepository.save(SessionDriverEntity.builder()
                .id(SessionDriverId.of(sB.getId(), lewis.getId()))
                .session(sB)
                .driver(lewis)
                .odds(180)
                .build());

        // For C (12): Charles 220
        sessionDriverRepository.save(SessionDriverEntity.builder()
                .id(SessionDriverId.of(sC.getId(), charles.getId()))
                .session(sC)
                .driver(charles)
                .odds(220)
                .build());

        // For D (13): none -> empty market

        // For E (14): Charles 250
        sessionDriverRepository.save(SessionDriverEntity.builder()
                .id(SessionDriverId.of(sE.getId(), charles.getId()))
                .session(sE)
                .driver(charles)
                .odds(250)
                .build());
    }

    @Test
    void testListSessions_noFilters_returnsAllAndDriverMarkets() {
        List<SessionResponse> list = sessionServiceDB.listSessions(null, null, null);
        // Expect 5 sessions loaded from our setup
        assertThat(list).hasSize(5);

        // Sort by sessionKey for deterministic assertions
        list.sort(Comparator.comparing(SessionResponse::getId));

        // Verify a session with external_session_key uses it as sessionKey
        SessionResponse qualifying = list.stream().filter(sessionResponse -> sessionResponse.getName().equals("Qualifying Bahrain")).toList().getFirst();
        assertThat(qualifying).isNotNull();
        assertThat(qualifying.getName()).isEqualTo("Qualifying Bahrain");
        assertThat(qualifying.getType()).isEqualTo("qualifying");
        assertThat(qualifying.getCountry()).isEqualTo("Bahrain");
        assertThat(qualifying.getYear()).isEqualTo(2024);
        assertThat(qualifying.getDrivers()).hasSize(2);
        assertThat(qualifying.getDrivers())
            .extracting(d -> d.getFullName())
            .containsExactlyInAnyOrder("Max Verstappen", "Lewis Hamilton");
        assertThat(qualifying.getDrivers())
            .extracting(d -> d.getOdds())
            .containsExactlyInAnyOrder(150, 200);

        // Verify a session without external_session_key falls back to id
        SessionResponse raceMonza = list.stream().filter(sessionResponse -> sessionResponse.getName().equals("Race Monza")).toList().getFirst();;
        assertThat(raceMonza).isNotNull();
        assertThat(raceMonza.getName()).isEqualTo("Race Monza");
        assertThat(raceMonza.getType()).isEqualTo("race");
        assertThat(raceMonza.getCountry()).isEqualTo("Italy");
        assertThat(raceMonza.getYear()).isEqualTo(2023);
        assertThat(raceMonza.getDrivers()).hasSize(1);
        assertThat(raceMonza.getDrivers().get(0).getFullName()).isEqualTo("Lewis Hamilton");
        assertThat(raceMonza.getDrivers().get(0).getOdds()).isEqualTo(180);

        // Verify empty driver market supported (session 13 has none)
        SessionResponse raceBahrain = list.stream().filter(sessionResponse -> sessionResponse.getName().equals("Race Bahrain")).toList().getFirst();
        assertThat(raceBahrain).isNotNull();
        assertThat(raceBahrain.getDrivers()).isEmpty();
    }

    @Test
    void testListSessions_filterBySessionType_race() {
        List<SessionResponse> list = sessionServiceDB.listSessions("race", null, null);
        assertThat(list).extracting(SessionResponse::getName)
                .containsExactlyInAnyOrder("Race Monza", "Race Bahrain");
    }

    @Test
    void testListSessions_filterByCountry_italy() {
        List<SessionResponse> list = sessionServiceDB.listSessions(null, null, "Italy");
        assertThat(list).extracting(SessionResponse::getName)
                .containsExactlyInAnyOrder("Race Monza", "FP1 Monza", "FP2 Monza");
    }

    @Test
    void testListSessions_yearFilter_2024() {
        List<SessionResponse> list = sessionServiceDB.listSessions(null, 2024, null);
        // Expect sessions with year=2024 but exclude null year
        assertThat(list).extracting(SessionResponse::getName)
                .containsExactlyInAnyOrder("FP1 Monza", "Qualifying Bahrain", "Race Bahrain");
        assertThat(list).allMatch(e -> e.getYear() == 2024);
    }

    @Test
    void testListSessions_combinedFilters_year_country_type() {
        List<SessionResponse> list = sessionServiceDB.listSessions("race", 2024, "Bahrain");
        assertThat(list).hasSize(1);
        SessionResponse resp = list.get(0);
        assertThat(resp.getName()).isEqualTo("Race Bahrain");
        assertThat(resp.getCountry()).isEqualTo("Bahrain");
        assertThat(resp.getType()).isEqualTo("race");
        assertThat(resp.getYear()).isEqualTo(2024);
    }

    @Test
    void testListSessions_yearFilter_excludesNullYear() {
        // When year is filtered, session with null year should be excluded
        List<SessionResponse> list = sessionServiceDB.listSessions(null, 2024, null);
        assertThat(list).extracting(SessionResponse::getName)
                .doesNotContain("FP2 Monza");

        // Without year filter, FP2 Monza appears with year null
        List<SessionResponse> all = sessionServiceDB.listSessions(null, null, null);
        SessionResponse fp2 = all.stream().filter(e -> e.getName().equals("FP2 Monza")).findFirst().orElse(null);
        assertThat(fp2).isNotNull();
        assertThat(fp2.getYear()).isNull();
    }
    
    @Test
    void testListSessions_noData_returnsEmptyList() {
        // Clean in FK order
        sessionDriverRepository.deleteAll();
        sessionRepository.deleteAll();
        driverRepository.deleteAll();
        
        // Test with no filters
        List<SessionResponse> listNoFilters = sessionServiceDB.listSessions(null, null, null);
        assertThat(listNoFilters).isEmpty();
        
        // Test with filters
        List<SessionResponse> listWithTypeFilter = sessionServiceDB.listSessions("race", null, null);
        assertThat(listWithTypeFilter).isEmpty();
        
        List<SessionResponse> listWithYearFilter = sessionServiceDB.listSessions(null, 2024, null);
        assertThat(listWithYearFilter).isEmpty();
        
        List<SessionResponse> listWithCountryFilter = sessionServiceDB.listSessions(null, null, "Italy");
        assertThat(listWithCountryFilter).isEmpty();
        
        // Test with combined filters
        List<SessionResponse> listWithCombinedFilters = sessionServiceDB.listSessions("race", 2024, "Bahrain");
        assertThat(listWithCombinedFilters).isEmpty();
    }
}