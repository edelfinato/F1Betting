package it.elia.f1betting.controller;

import it.elia.f1betting.controller.model.SessionOutcomeRequest;
import it.elia.f1betting.service.session.SessionOutcomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for handling F1 session outcomes
 */
@RestController
@RequestMapping("/session-outcomes")
@RequiredArgsConstructor
@Slf4j
@Validated
public class SessionOutcomeController {

    private final SessionOutcomeService sessionOutcomeDBService;

    /**
     * Endpoint to receive the outcome of a completed F1 session
     * 
     * @param request containing the session ID and winning driver ID
     * @return a response with 200 OK status if successful
     */
    @PostMapping
    public ResponseEntity<Void> processSessionOutcome(@Valid @RequestBody SessionOutcomeRequest request) {
        log.info("Received session outcome for session ID: {} with winning driver ID: {}", 
                request.getSessionId(), request.getWinningDriverId());
        
        sessionOutcomeDBService.processSessionOutcome(request.getSessionId(), request.getWinningDriverId());
        
        return ResponseEntity.ok().build();
    }
}