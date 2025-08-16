package it.elia.f1betting.service.session;

import it.elia.f1betting.controller.model.SessionDriver;
import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.persistence.entity.DriverEntity;
import it.elia.f1betting.persistence.entity.SessionDriverEntity;
import it.elia.f1betting.persistence.entity.SessionDriverId;
import it.elia.f1betting.persistence.entity.SessionEntity;
import it.elia.f1betting.persistence.repository.DriverRepository;
import it.elia.f1betting.persistence.repository.SessionDriverRepository;
import it.elia.f1betting.persistence.repository.SessionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class SessionDBService implements SessionReaderService, SessionWriterService {

    private final SessionRepository sessionRepository;
    private final SessionDriverRepository sessionDriverRepository;
    private final DriverRepository driverRepository;

    @Override
    public List<SessionResponse> listSessions(String sessionType, Integer year, String country) {

        Specification<SessionEntity> spec = Specification.allOf();

        if (sessionType != null && !sessionType.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("sessionType"), sessionType));
        }
        if (country != null && !country.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("country"), country));
        }
        if (year != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("year"), year));
        }

        List<SessionEntity> sessions = sessionRepository.findAll(spec);

        List<SessionResponse> responses = new ArrayList<>();
        for (SessionEntity session : sessions) {
            List<SessionDriverEntity> markets = sessionDriverRepository.findBySession(session);
            List<SessionDriver> driverMarket = markets.stream()
                    .map(sd -> SessionDriver.builder()
                            .driverId(sd.getDriver() != null && sd.getDriver().getId() != null ? sd.getDriver().getId().intValue() : null)
                            .fullName(sd.getDriver() != null ? sd.getDriver().getName() : null)
                            .odds(sd.getOdds())
                            .build())
                    .collect(Collectors.toList());

            Integer derivedYear = session.getYear();

            SessionResponse resp = SessionResponse.builder()
                    .id(session.getId())
                    .externalId(session.getExternalSessionKey())
                    .name(session.getSessionName())
                    .type(session.getSessionType())
                    .country(session.getCountry())
                    .year(derivedYear)
                    .drivers(driverMarket)
                    .build();
            responses.add(resp);
        }
        return responses;
    }

    @Async
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CompletableFuture<Void> storeSessions(final List<SessionResponse> sessions, final Map<Integer, DriverEntity> driverMap) {
        for (SessionResponse session : sessions) {
            // Create and save session entity
            SessionEntity sessionEntity = createSessionEntity(session);
            sessionRepository.save(sessionEntity);

            log.info("Saved session: {} ({}, {})",
                    sessionEntity.getSessionName(),
                    sessionEntity.getCountry(),
                    sessionEntity.getExternalSessionKey());

            // Process drivers for this session
            for (SessionDriver driverMarket : session.getDrivers()) {
                // Get or create driver entity
                DriverEntity driverEntity = driverMap.computeIfAbsent(
                        driverMarket.getDriverId(),
                        id -> createDriverEntity(id, driverMarket.getFullName())
                );

                // Save driver if new
                if (!driverRepository.existsByExternalSessionKey(driverEntity.getExternalSessionKey())) {
                    driverRepository.save(driverEntity);
                    log.info("Saved driver: {} ({})", driverEntity.getName(), driverEntity.getId());
                }

                // Create and save session-driver relationship
                SessionDriverEntity sessionDriverEntity = createSessionDriverEntity(
                        sessionEntity,
                        driverEntity,
                        driverMarket.getOdds()
                );
                sessionDriverRepository.save(sessionDriverEntity);
            }
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Creates a SessionEntity from a SessionResponse.
     */
    private SessionEntity createSessionEntity(SessionResponse session) {
        // Extract year from the session data or set current year if not available
        int year = Calendar.getInstance().get(Calendar.YEAR);

        return SessionEntity.builder()
                .externalSessionKey(Long.valueOf(session.getId()))
                .provider("OpenF1")
                .sessionName(session.getName())
                .sessionType(session.getType())
                .country(session.getCountry())
                .year(year)
                .status(SessionEntity.Status.ACTIVE)
                .build();
    }

    /**
     * Creates a DriverEntity from driver information.
     */
    private DriverEntity createDriverEntity(Integer driverId, String fullName) {
        return DriverEntity.builder()
                .name(fullName)
                .externalSessionKey(driverId.longValue()) // Set to appropriate value if available
                .provider("OpenF1")
                .build();
    }

    /**
     * Creates a SessionDriverEntity linking a session and driver with odds.
     */
    private SessionDriverEntity createSessionDriverEntity(SessionEntity session, DriverEntity driver, Integer odds) {
        SessionDriverId id = SessionDriverId.of(session.getId(), driver.getId());

        return SessionDriverEntity.builder()
                .id(id)
                .session(session)
                .driver(driver)
                .odds(odds)
                .build();
    }
}