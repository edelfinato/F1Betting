package it.elia.f1betting.service;

import it.elia.f1betting.service.bet.BetDBService;
import it.elia.f1betting.service.bet.exception.InsufficientFundsException;
import it.elia.f1betting.service.exception.InvalidDriverException;
import it.elia.f1betting.service.exception.InvalidSessionException;
import it.elia.f1betting.service.exception.InvalidUserException;
import it.elia.f1betting.persistence.entity.*;
import it.elia.f1betting.persistence.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class BetDBServiceTests {

    @Autowired
    private BetDBService betDBService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private SessionDriverRepository sessionDriverRepository;

    private UserEntity testUser;
    private SessionEntity testSession;
    private DriverEntity testDriver;

    @BeforeEach
    void setUp() {
        // Create test user
        testUser = UserEntity.builder()
                .name("Test User")
                .balance(new BigDecimal("100.0"))
                .build();
        testUser = userRepository.save(testUser);

        // Create test session (event)
        testSession = SessionEntity.builder()
                .sessionName("Test Race")
                .externalSessionKey(1000L)
                .provider("openf1")
                .sessionType("race")
                .country("Test Country")
                .year(2024)
                .status(SessionEntity.Status.ACTIVE)
                .build();
        testSession = sessionRepository.save(testSession);

        // Create test driver
        testDriver = DriverEntity.builder()
                .name("Test Driver")
                .build();
        testDriver = driverRepository.save(testDriver);

        // Associate driver with session
        SessionDriverId sessionDriverId = SessionDriverId.of(testSession.getId(), testDriver.getId());
        SessionDriverEntity sessionDriver = SessionDriverEntity.builder()
                .id(sessionDriverId)
                .session(testSession)
                .driver(testDriver)
                .odds(150)
                .build();
        sessionDriverRepository.save(sessionDriver);
    }

    @Test
    void placeBet_validInputs_succeeds() {
        // Act
        BetEntity bet = betDBService.placeBet(
                testUser.getId(),
                testSession.getId(),
                testDriver.getId(),
                new BigDecimal("50.0")
        );

        // Assert
        assertThat(bet).isNotNull();
        assertThat(bet.getUserId()).isEqualTo(testUser.getId());
        assertThat(bet.getSessionId()).isEqualTo(testSession.getId());
        assertThat(bet.getDriverId()).isEqualTo(testDriver.getId());
        assertThat(bet.getAmount()).isEqualTo(new BigDecimal("50.0"));
        assertThat(bet.getStatus()).isEqualTo(BetEntity.Status.ACTIVE);

        // Verify user balance is updated
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getBalance()).isEqualTo(new BigDecimal("50.0")); // 100 - 50 = 50
    }

    @Test
    void placeBet_insufficientFunds_throwsException() {
        // Act & Assert
        assertThrows(InsufficientFundsException.class, () -> {
            betDBService.placeBet(
                    testUser.getId(),
                    testSession.getId(),
                    testDriver.getId(),
                    new BigDecimal("150.0") // More than available balance
            );
        });

        // Verify balance hasn't changed
        UserEntity unchangedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(unchangedUser.getBalance()).isEqualTo(new BigDecimal("100.0"));
    }

    @Test
    void placeBet_invalidEvent_throwsException() {
        // Act & Assert
        assertThrows(InvalidSessionException.class, () -> {
            betDBService.placeBet(
                    testUser.getId(),
                    999999L, // Non-existent event ID
                    testDriver.getId(),
                    BigDecimal.valueOf(50.0)
            );
        });
    }

    @Test
    void placeBet_invalidDriver_throwsException() {
        // Act & Assert
        assertThrows(InvalidDriverException.class, () -> {
            betDBService.placeBet(
                    testUser.getId(),
                    testSession.getId(),
                    999999L, // Non-existent driver ID
                    BigDecimal.valueOf(50.0)
            );
        });
    }

    @Test
    void placeBet_driverNotInEvent_throwsException() {
        // Create another driver not associated with the session
        final var anotherDriver = driverRepository.save(DriverEntity.builder()
                .name("Another Driver")
                .build());

        // Act & Assert
        assertThrows(InvalidDriverException.class, () -> {
            betDBService.placeBet(
                    testUser.getId(),
                    testSession.getId(),
                    anotherDriver.getId(), // Driver not associated with event
                    BigDecimal.valueOf(50.0)
            );
        });
    }

    @Test
    void placeBet_zeroAmount_throwsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            betDBService.placeBet(
                    testUser.getId(),
                    testSession.getId(),
                    testDriver.getId(),
                    BigDecimal.ZERO// Zero amount
            );
        });
    }

    @Test
    void placeBet_negativeAmount_throwsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            betDBService.placeBet(
                    testUser.getId(),
                    testSession.getId(),
                    testDriver.getId(),
                    BigDecimal.valueOf(-10.0) // Negative amount
            );
        });
    }

    @Test
    void placeBet_invalidUser_throwsException() {
        // Act & Assert
        assertThrows(InvalidUserException.class, () -> {
            betDBService.placeBet(
                    999999L, // Non-existent user ID
                    testSession.getId(),
                    testDriver.getId(),
                    BigDecimal.valueOf(50.0)
            );
        });
    }
}