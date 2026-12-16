package edu.dev.portfolioservice.presentation.controller;

import edu.dev.portfolioservice.application.dto.request.CashMovementRequest;
import edu.dev.portfolioservice.application.dto.response.CashTransactionResponse;
import edu.dev.portfolioservice.application.service.CashTransactionService;
import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cash-transactions")
@RequiredArgsConstructor
public class CashTransactionController {

    private final CashTransactionService service;

    @PostMapping("/portfolio/{portfolioId}/deposit")
    public ResponseEntity<CashTransactionResponse> deposit(
            @PathVariable UUID portfolioId,
            @Valid @RequestBody CashMovementRequest request
    ) {
        return created(service.deposit(portfolioId, request));
    }

    @PostMapping("/portfolio/{portfolioId}/withdraw")
    public ResponseEntity<CashTransactionResponse> withdraw(
            @PathVariable UUID portfolioId,
            @Valid @RequestBody CashMovementRequest request
    ) {
        return created(service.withdraw(portfolioId, request));
    }

    @PostMapping("/portfolio/{portfolioId}/reserve")
    public ResponseEntity<CashTransactionResponse> reserve(
            @PathVariable UUID portfolioId,
            @Valid @RequestBody CashMovementRequest request
    ) {
        return created(service.reserve(portfolioId, request));
    }

    @PostMapping("/portfolio/{portfolioId}/release")
    public ResponseEntity<CashTransactionResponse> release(
            @PathVariable UUID portfolioId,
            @Valid @RequestBody CashMovementRequest request
    ) {
        return created(service.release(portfolioId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CashTransactionResponse> findById(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/portfolio/{portfolioId}")
    public ResponseEntity<List<CashTransactionResponse>> findByPortfolioId(
            @PathVariable UUID portfolioId
    ) {
        return ResponseEntity.ok(
                service.findByPortfolioId(portfolioId)
        );
    }

    @GetMapping("/portfolio/{portfolioId}/type/{type}")
    public ResponseEntity<List<CashTransactionResponse>> findByType(
            @PathVariable UUID portfolioId,
            @PathVariable CashTransactionType type
    ) {
        return ResponseEntity.ok(
                service.findByType(portfolioId, type)
        );
    }

    @GetMapping("/portfolio/{portfolioId}/period")
    public ResponseEntity<List<CashTransactionResponse>> findByPeriod(
            @PathVariable UUID portfolioId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime start,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime end
    ) {
        return ResponseEntity.ok(
                service.findByPeriod(portfolioId, start, end)
        );
    }

    @GetMapping("/reference/{referenceId}")
    public ResponseEntity<List<CashTransactionResponse>> findByReferenceId(
            @PathVariable UUID referenceId
    ) {
        return ResponseEntity.ok(
                service.findByReferenceId(referenceId)
        );
    }

    private ResponseEntity<CashTransactionResponse> created(
            CashTransactionResponse response
    ) {
        var location = URI.create(
                "/api/v1/cash-transactions/" + response.id()
        );

        return ResponseEntity.created(location).body(response);
    }
}