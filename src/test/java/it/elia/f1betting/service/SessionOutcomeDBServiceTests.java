package it.elia.f1betting.service;

import it.elia.f1betting.persistence.entity.*;
import it.elia.f1betting.persistence.repository.*;
import it.elia.f1betting.service.exception.InvalidDriverException;
import it.elia.f1betting.service.exception.InvalidSessionException;
import it.elia.f1betting.service.session.SessionOutcomeDBService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionOutcomeDBServiceTests {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private BetRepository betRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SessionDriverRepository sessionDriverRepository;

    @InjectMocks
    private SessionOutcomeDBService sessionOutcomeDBService;

    private SessionEntity testSession;
    private SessionDriverEntity testSessionDriver;
    private BetEntity testWinningBet;
    private BetEntity testLosingBet;
    private UserEntity testUser;

    @BeforeEach
    void setUp() {
        // Setup test session
        testSession = SessionEntity.builder()
                .id(1L)
                .externalSessionKey(101L)
                .provider("F1")
                .sessionName("Spanish Grand Prix")
                .sessionType("Race")
                .country("Spain")
                .year(2024)
                .status(SessionEntity.Status.ACTIVE)
                .build();

        // Setup test driver-session relationship with odds
        testSessionDriver = SessionDriverEntity.builder()
                .id(SessionDriverId.of(1L, 2L))
                .driver(DriverEntity.builder().id(2L).name("Driver 2").build())
                .session(SessionEntity.builder().id(1L).build())
                .odds(3)
                .build();

        // Setup test user
        testUser = UserEntity.builder()
                .id(1L)
                .name("Test User")
                .balance(new BigDecimal("100.00"))
                .build();

        // Setup test bets
        testWinningBet = BetEntity.builder()
                .id(1L)
                .userId(1L)
                .sessionId(1L)
                .driverId(2L) // Winning driver
                .amount(new BigDecimal("10.00"))
                .timestamp(LocalDateTime.now())
                .status(BetEntity.Status.ACTIVE)
                .build();

        testLosingBet = BetEntity.builder()
                .id(2L)
                .userId(1L)
                .sessionId(1L)
                .driverId(3L) // Different driver
                .amount(new BigDecimal("5.00"))
                .timestamp(LocalDateTime.now())
                .status(BetEntity.Status.ACTIVE)
                .build();
    }

    @Test
    void processSessionOutcome_shouldProcessBetsAndUpdateUserBalance() {
        // Setup
        Mockito.reset(userRepository);
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(sessionDriverRepository.findById(any())).thenReturn(Optional.of(testSessionDriver));
        when(betRepository.findBySessionIdAndStatus(1L, BetEntity.Status.ACTIVE)).thenReturn(List.of(testWinningBet,testLosingBet));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Execute
        sessionOutcomeDBService.processSessionOutcome(1L, 2L);

        // Verify
        verify(sessionRepository).save(testSession);
        assertEquals(SessionEntity.Status.TERMINATED, testSession.getStatus());

        verify(betRepository, times(2)).save(any(BetEntity.class));
        assertEquals(BetEntity.Status.COMPLETE, testWinningBet.getStatus());
        assertEquals(BetEntity.Status.COMPLETE, testLosingBet.getStatus());

        verify(userRepository, times(1)).save(any(UserEntity.class));
        // Original balance: 100, bet amount: 10, odds: 3, prize: 10 * 3 = 30
        // Expected final balance: 100 + 30 = 130
        assertEquals(new BigDecimal("130.00"), testUser.getBalance());
    }

    @Test
    void processSessionOutcome_withNonExistentSession_shouldThrowException() {
        when(sessionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(InvalidSessionException.class, () -> {
            sessionOutcomeDBService.processSessionOutcome(999L, 1L);
        });

        verify(sessionRepository, never()).save(any());
        verify(betRepository, never()).findBySessionIdAndStatus(anyLong(), any());
    }

    @Test
    void processSessionOutcome_withCompletedSession_shouldThrowException() {
        testSession.setStatus(SessionEntity.Status.TERMINATED);
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));

        assertThrows(InvalidSessionException.class, () -> {
            sessionOutcomeDBService.processSessionOutcome(1L, 2L);
        });

        verify(sessionRepository, never()).save(any());
        verify(betRepository, never()).findBySessionIdAndStatus(anyLong(), any());
    }

    @Test
    void processSessionOutcome_withDriverNotInSession_shouldThrowException() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(sessionDriverRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(InvalidDriverException.class, () -> {
            sessionOutcomeDBService.processSessionOutcome(1L, 999L);
        });

        verify(sessionRepository, never()).save(any());
        verify(betRepository, never()).findBySessionIdAndStatus(anyLong(), any());
    }

    @Test
    void processSessionOutcome_withNoBets_shouldJustUpdateSessionStatus() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(sessionDriverRepository.findById(any())).thenReturn(Optional.of(testSessionDriver));
        when(betRepository.findBySessionIdAndStatus(1L,  BetEntity.Status.ACTIVE)).thenReturn(List.of());

        sessionOutcomeDBService.processSessionOutcome(1L, 2L);

        verify(sessionRepository).save(testSession);
        assertEquals(SessionEntity.Status.TERMINATED, testSession.getStatus());
        verify(userRepository, never()).findById(anyLong());
        verify(userRepository, never()).save(any());
    }
}