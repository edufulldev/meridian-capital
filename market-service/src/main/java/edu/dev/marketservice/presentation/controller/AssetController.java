package edu.dev.marketservice.presentation.controller;

import edu.dev.marketservice.application.dto.request.CreateAssetRequest;
import edu.dev.marketservice.application.dto.request.UpdateAssetRequest;
import edu.dev.marketservice.application.dto.response.AssetResponse;
import edu.dev.marketservice.application.service.AssetService;
import edu.dev.marketservice.domain.enums.AssetType;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
@Tag(name = "Ativos", description = "Gerenciamento de ativos financeiros")
public class AssetController {

    private final AssetService service;

    @PostMapping
    public ResponseEntity<AssetResponse> create(@Valid @RequestBody CreateAssetRequest request) {

        AssetResponse response = service.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AssetResponse>> findAll() {

        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/ticker/{ticker}")
    public ResponseEntity<AssetResponse> findByTicker(@PathVariable String ticker) {

        return ResponseEntity.ok(service.findByTicker(ticker));
    }

    @GetMapping("/type/{assetType}")
    public ResponseEntity<List<AssetResponse>> findByType(@PathVariable AssetType assetType) {

        return ResponseEntity.ok(service.findByAssetType(assetType));
    }

    @GetMapping("/status")
    public ResponseEntity<List<AssetResponse>> findByActive(@RequestParam boolean active) {

        return ResponseEntity.ok(service.findByActive(active));
    }

    @GetMapping("/search")
    public ResponseEntity<List<AssetResponse>> search(@RequestParam String name) {

        return ResponseEntity.ok(service.searchByName(name));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetResponse> update(
            @PathVariable UUID id, @Valid @RequestBody UpdateAssetRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<AssetResponse> activate(@PathVariable UUID id) {

        return ResponseEntity.ok(service.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<AssetResponse> deactivate(
            @PathVariable UUID id) {

        return ResponseEntity.ok(service.deactivate(id));
    }
}
