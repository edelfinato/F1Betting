package it.elia.f1betting.service.session;

public interface SessionOutcomeService {

    void processSessionOutcome(Long sessionId, Long winningDriverId);
}
