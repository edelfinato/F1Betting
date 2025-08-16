package it.elia.f1betting.controller.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for receiving F1 session outcome information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionOutcomeRequest {
    
    /**
     * The ID of the session that has finished
     */
    @NotNull
    private Long sessionId;
    
    /**
     * The ID of the driver who won the session
     */
    @NotNull
    private Long winningDriverId;
}