package it.elia.f1betting.service.session;

import it.elia.f1betting.persistence.entity.BetEntity;
import it.elia.f1betting.persistence.entity.SessionDriverEntity;
import it.elia.f1betting.persistence.entity.SessionDriverId;
import it.elia.f1betting.persistence.entity.SessionEntity;
import it.elia.f1betting.persistence.entity.UserEntity;
import it.elia.f1betting.persistence.repository.BetRepository;
import it.elia.f1betting.persistence.repository.SessionDriverRepository;
import it.elia.f1betting.persistence.repository.SessionRepository;
import it.elia.f1betting.persistence.repository.UserRepository;
import it.elia.f1betting.service.exception.InvalidSessionException;
import it.elia.f1betting.service.exception.InvalidDriverException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service for handling F1 session outcomes and processing related bets
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SessionOutcomeDBService implements SessionOutcomeService {

    private final SessionRepository sessionRepository;
    private final BetRepository betRepository;
    private final UserRepository userRepository;
    private final SessionDriverRepository sessionDriverRepository;

    /**
     * Records the outcome of an F1 session, processes bets, and distributes prizes to winners
     *
     * @param sessionId         The ID of the session that has finished
     * @param winningDriverId The ID of the driver who won the session
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    @Override
    public void processSessionOutcome(Long sessionId, Long winningDriverId) {
        // Find and update session status
        SessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new InvalidSessionException("Session not found with ID: " + sessionId));

        // Verify the session is not already terminated
        if (SessionEntity.Status.TERMINATED.equals(session.getStatus())) {
            throw new InvalidSessionException("Session is already terminated: " + sessionId);
        }

        // Verify the driver participated in the session
        final SessionDriverEntity sessionDriverEntity = sessionDriverRepository.findById(SessionDriverId.of(sessionId, winningDriverId))
                .orElseThrow(() -> new InvalidDriverException("Driver " + winningDriverId + " did not participate in session " + sessionId));


        // Update session status to terminated
        session.setStatus(SessionEntity.Status.TERMINATED);
        sessionRepository.save(session);

        // Process all bets for this session
        processSessionBets(sessionDriverEntity);
    }

    /**
     * Process all bets for a session
     *
     */
    private void processSessionBets(final SessionDriverEntity sessionDriverEntity) {
        final Long sessionId = sessionDriverEntity.getSession().getId();
        final Long winningDriverId = sessionDriverEntity.getDriver().getId();
        // Find all active bets for the session
        List<BetEntity> sessionBets = betRepository.findBySessionIdAndStatus(sessionId, BetEntity.Status.ACTIVE);

        if (sessionBets.isEmpty()) {
            log.info("No active bets found for session: {}", sessionId);
            return;
        }

        Integer winningOdds = sessionDriverEntity.getOdds();

        // Process winning and losing bets
        for (BetEntity bet : sessionBets) {
            // Mark bet as complete
            bet.setStatus(BetEntity.Status.COMPLETE);

            if(bet.getDriverId().equals(winningDriverId)) {
                // Calculate prize amount based on odds and bet amount
                BigDecimal prizeAmount = calculatePrize(bet.getAmount(), winningOdds);

                // Update user balance
                UserEntity user = userRepository.findById(bet.getUserId())
                        .orElseThrow(() -> new IllegalStateException("User not found for bet: " + bet.getId()));

                user.setBalance(user.getBalance().add(prizeAmount));
                userRepository.save(user);

                log.info("User {} won {} for bet {}", user.getId(), prizeAmount, bet.getId());
            }

            // Save updated bet status
            betRepository.save(bet);
        }
    }

    /**
     * Calculate prize amount based on bet amount and odds
     *
     * @param betAmount The amount bet
     * @param odds      The odds for the bet
     * @return The calculated prize amount
     */
    private BigDecimal calculatePrize(BigDecimal betAmount, Integer odds) {
        // Convert odds to decimal format and multiply by bet amount
        // For example, odds of 3 means 3x the bet amount is returned
        BigDecimal oddsDecimal = BigDecimal.valueOf(odds);
        return betAmount.multiply(oddsDecimal);
    }
}