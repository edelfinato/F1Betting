package it.elia.f1betting.service.bet;

import it.elia.f1betting.persistence.entity.BetEntity;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

public interface BetService {
    @Transactional(isolation = Isolation.SERIALIZABLE)
    BetEntity placeBet(Long userId, Long sessionId, Long driverId, BigDecimal amount);
}
