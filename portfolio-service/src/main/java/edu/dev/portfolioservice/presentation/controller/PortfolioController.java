package edu.dev.portfolioservice.presentation.controller;

import edu.dev.portfolioservice.application.dto.request.CreatePortfolioRequest;
import edu.dev.portfolioservice.application.dto.response.PortfolioResponse;
import edu.dev.portfolioservice.application.dto.response.PortfolioSummaryResponse;
import edu.dev.portfolioservice.application.service.PortfolioService;
import edu.dev.portfolioservice.application.service.PortfolioValuationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolios")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final PortfolioValuationService valuationService;

    @PostMapping
    public ResponseEntity<PortfolioResponse> create(
            @Valid @RequestBody CreatePortfolioRequest request
    ) {
        var response = portfolioService.create(request);
        var location = URI.create("/api/v1/portfolios/" + response.id());

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PortfolioResponse>> findAll() {

        return ResponseEntity.ok(portfolioService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PortfolioResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(portfolioService.findById(id));
    }

    @GetMapping("/investor/{investorId}")
    public ResponseEntity<PortfolioResponse> findByInvestorId(@PathVariable UUID investorId
    ) {
        return ResponseEntity.ok(portfolioService.findByInvestorId(investorId));
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<PortfolioSummaryResponse> calculateSummary(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(valuationService.calculateSummary(id));
    }
}
