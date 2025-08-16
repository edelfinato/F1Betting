package it.elia.f1betting.service.bet;

import it.elia.f1betting.persistence.entity.BetEntity;
import it.elia.f1betting.persistence.entity.SessionDriverId;
import it.elia.f1betting.persistence.entity.SessionEntity;
import it.elia.f1betting.persistence.entity.UserEntity;
import it.elia.f1betting.persistence.repository.BetRepository;
import it.elia.f1betting.persistence.repository.SessionDriverRepository;
import it.elia.f1betting.persistence.repository.SessionRepository;
import it.elia.f1betting.persistence.repository.UserRepository;
import it.elia.f1betting.service.bet.exception.InsufficientFundsException;
import it.elia.f1betting.service.exception.InvalidDriverException;
import it.elia.f1betting.service.exception.InvalidSessionException;
import it.elia.f1betting.service.exception.InvalidUserException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BetDBService implements BetService {

    private final UserRepository userRepository;
    private final BetRepository betRepository;
    private final SessionDriverRepository sessionDriverRepository;
    private final SessionRepository sessionRepository;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    @Override
    public BetEntity placeBet(Long userId, Long sessionId, Long driverId, BigDecimal amount) {
        // Validate amount is greater than zero
        if (BigDecimal.ZERO.compareTo(amount) >= 0) {
            throw new IllegalArgumentException("Bet amount must be greater than zero");
        }

        // Find user
        final UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidUserException("User not found with ID: " + userId));

        // check if session is active
        sessionRepository.findById(sessionId)
                .filter(session -> SessionEntity.Status.ACTIVE.equals(session.getStatus()))
                .orElseThrow(() -> new InvalidSessionException("Session not found with ID: " + sessionId + " or is not active"));

        // Check if user has sufficient balance
        if (user.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Current balance: " + user.getBalance());
        }

        // Validate that driver participated in event
        sessionDriverRepository.findById(SessionDriverId.of(sessionId, driverId))
                .orElseThrow(() -> new InvalidDriverException("Driver " + driverId + " did not participate in event " + sessionId));


        // Deduct amount from user's balance
        user.setBalance(user.getBalance().subtract(amount));
        userRepository.save(user);

        // Create and save bet
        BetEntity bet = BetEntity.builder()
                .userId(userId)
                .sessionId(sessionId)
                .driverId(driverId)
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .status(BetEntity.Status.ACTIVE)
                .build();

        return betRepository.save(bet);
    }
}