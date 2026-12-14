package edu.fulldev.meridian_capital.presentation.controller;

import edu.fulldev.meridian_capital.application.dto.request.CreateInvestorRequest;
import edu.fulldev.meridian_capital.application.dto.request.UpdateInvestorRequest;
import edu.fulldev.meridian_capital.application.dto.response.InvestorResponse;
import edu.fulldev.meridian_capital.application.service.InvestorService;
import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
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
@RequestMapping("/api/v1/investors")
@RequiredArgsConstructor
@Tag(name = "Investidores", description = "Gerenciamento de investidores da Meridian Capital")
public class InvestorController {

    private final InvestorService service;

    @PostMapping
    public ResponseEntity<InvestorResponse> create(@Valid @RequestBody CreateInvestorRequest request) {

        InvestorResponse response = service.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvestorResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<InvestorResponse>> findAll() {

        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<InvestorResponse>> findByStatus(
            @PathVariable InvestorStatus status) {

        return ResponseEntity.ok(service.findByStatus(status));
    }

    @GetMapping("/risk-profile/{riskProfile}")
    public ResponseEntity<List<InvestorResponse>> findByRiskProfile(
            @PathVariable RiskProfile riskProfile) {

        return ResponseEntity.ok(service.findByRiskProfile(riskProfile));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InvestorResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateInvestorRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<InvestorResponse> activate(@PathVariable UUID id) {

        return ResponseEntity.ok(service.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<InvestorResponse> deactivate(@PathVariable UUID id) {

        return ResponseEntity.ok(service.deactivate(id));
    }

    @PatchMapping("/{id}/block")
    public ResponseEntity<InvestorResponse> block(@PathVariable UUID id) {

        return ResponseEntity.ok(service.block(id));
    }

    @PatchMapping("/{id}/unblock")
    public ResponseEntity<InvestorResponse> unblock(@PathVariable UUID id) {

        return ResponseEntity.ok(service.unblock(id));
    }
}
