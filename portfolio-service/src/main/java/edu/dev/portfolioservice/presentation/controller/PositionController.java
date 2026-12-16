package edu.dev.portfolioservice.presentation.controller;

import edu.dev.portfolioservice.application.dto.request.BuySettlementRequest;
import edu.dev.portfolioservice.application.dto.request.SellSettlementRequest;
import edu.dev.portfolioservice.application.dto.response.PositionResponse;
import edu.dev.portfolioservice.application.service.PositionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/positions")
@RequiredArgsConstructor
public class PositionController {

    private final PositionService service;

    @PostMapping("/portfolio/{portfolioId}/buy")
    public ResponseEntity<PositionResponse> settleBuy(
            @PathVariable UUID portfolioId,
            @Valid @RequestBody BuySettlementRequest request
    ) {
        return ResponseEntity.ok(service.settleBuy(portfolioId, request));
    }

    @PostMapping("/portfolio/{portfolioId}/sell")
    public ResponseEntity<PositionResponse> settleSell(
            @PathVariable UUID portfolioId,
            @Valid @RequestBody SellSettlementRequest request
    ) {
        return ResponseEntity.ok(service.settleSell(portfolioId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PositionResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/portfolio/{portfolioId}")
    public ResponseEntity<List<PositionResponse>> findByPortfolioId(
            @PathVariable UUID portfolioId
    ) {
        return ResponseEntity.ok(service.findByPortfolioId(portfolioId));
    }

    @GetMapping("/portfolio/{portfolioId}/active")
    public ResponseEntity<List<PositionResponse>> findActivePositions(
            @PathVariable UUID portfolioId
    ) {
        return ResponseEntity.ok(service.findActivePositions(portfolioId));
    }

    @GetMapping("/portfolio/{portfolioId}/asset/{assetId}")
    public ResponseEntity<PositionResponse> findByPortfolioAndAsset(
            @PathVariable UUID portfolioId,
            @PathVariable UUID assetId
    ) {
        return ResponseEntity.ok(service.findByPortfolioAndAsset(portfolioId, assetId));
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<PositionResponse>> findByAssetId(
            @PathVariable UUID assetId
    ) {
        return ResponseEntity.ok(service.findByAssetId(assetId));
    }

}
