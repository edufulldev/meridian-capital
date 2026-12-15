package edu.dev.marketservice.presentation.controller;

import edu.dev.marketservice.application.dto.request.CreateQuoteRequest;
import edu.dev.marketservice.application.dto.response.QuoteResponse;
import edu.dev.marketservice.application.dto.response.QuoteVariationResponse;
import edu.dev.marketservice.application.service.QuoteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quotes")
@RequiredArgsConstructor
@Tag(name = "Cotações", description = "Gerenciamento de cotações financeiras")
public class QuoteController {

    private final QuoteService service;

    @PostMapping
    public ResponseEntity<QuoteResponse> create(@Valid @RequestBody CreateQuoteRequest request) {

        QuoteResponse response = service.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuoteResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/latest/{ticker}")
    public ResponseEntity<QuoteResponse> findLatest(@PathVariable String ticker) {

        return ResponseEntity.ok(service.findLatestByTicker(ticker));
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<QuoteResponse>> findHistory(@PathVariable UUID assetId) {

        return ResponseEntity.ok(service.findHistory(assetId));
    }

    @GetMapping("/asset/{assetId}/period")
    public ResponseEntity<List<QuoteResponse>> findByPeriod(@PathVariable UUID assetId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime start,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime end) {

        return ResponseEntity.ok(service.findByPeriod(assetId, start, end));
    }

    @GetMapping("/variation/{ticker}")
    public ResponseEntity<QuoteVariationResponse> variation(@PathVariable String ticker) {

        return ResponseEntity.ok(service.calculateVariation(ticker));
    }

}
