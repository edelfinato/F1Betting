package it.elia.f1betting.controller;

import it.elia.f1betting.controller.model.PlaceBetRequest;
import it.elia.f1betting.persistence.entity.BetEntity;
import it.elia.f1betting.service.bet.BetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bets")
@RequiredArgsConstructor
@Validated
public class BetController {

    private final BetService betDBService;

    @PostMapping
    public BetEntity placeBet(@Valid @RequestBody PlaceBetRequest request) {
            return betDBService.placeBet(
                request.getUserId(),
                request.getSessionId(),
                request.getDriverId(),
                request.getAmount()
            );
    }
}