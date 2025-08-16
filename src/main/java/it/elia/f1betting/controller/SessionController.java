package it.elia.f1betting.controller;

import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.service.session.SessionReaderService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sessions")
@Validated
@RequiredArgsConstructor
public class SessionController {

    private final SessionReaderService sessionDBService;

    /**
     * GET /sessions
     * Query parameters (optional):
     * - sessionType: e.g. "Race", "Qualifying", "Practice"
     * - year: e.g. 2024
     * - country: e.g. "Italy"
     *
     * Example: /sessions?sessionType=Race&year=2024&country=Italy
     */
    @GetMapping
    public ResponseEntity<List<SessionResponse>> listSessions(
            @RequestParam(value = "sessionType", required = false) String sessionType,
            @RequestParam(value = "year", required = false) @Min(2000) @Max(2100) Integer year,
            @RequestParam(value = "country", required = false) String country
    ) {
        return ResponseEntity.ok(sessionDBService.listSessions(sessionType, year, country));
    }
}