package edu.dev.orderservice.presentation.controller;

import edu.dev.orderservice.application.dto.request.CreateOrderRequest;
import edu.dev.orderservice.application.dto.response.OrderResponse;
import edu.dev.orderservice.application.dto.response.OrderStatisticsResponse;
import edu.dev.orderservice.application.dto.response.OrderStatusHistoryResponse;
import edu.dev.orderservice.application.service.OrderService;
import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Gerenciamento de ordens financeiras")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Criar ordem financeira")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {

        OrderResponse response = orderService.create(request);

        URI location = URI.create("/api/v1/orders/" + response.id());

        return ResponseEntity.created(location).body(response);
    }

    @PatchMapping("/{id}/execute")
    @Operation(summary = "Executar ordem financeira")
    public ResponseEntity<OrderResponse> execute(@PathVariable UUID id) {

        return ResponseEntity.ok(orderService.execute(id));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancelar ordem financeira")
    public ResponseEntity<OrderResponse> cancel(@PathVariable UUID id) {

        return ResponseEntity.ok(orderService.cancel(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar ordem por ID")
    public ResponseEntity<OrderResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(orderService.findById(id));
    }

    @GetMapping
    @Operation(summary = "Listar todas as ordens")
    public ResponseEntity<List<OrderResponse>> findAll() {

        return ResponseEntity.ok(orderService.findAll());
    }

    @GetMapping("/investor/{investorId}")
    @Operation(summary = "Consultar ordens por investidor")
    public ResponseEntity<List<OrderResponse>> findByInvestorId(@PathVariable UUID investorId) {

        return ResponseEntity.ok(orderService.findByInvestorId(investorId));
    }

    @GetMapping("/portfolio/{portfolioId}")
    @Operation(summary = "Consultar ordens por carteira")
    public ResponseEntity<List<OrderResponse>> findByPortfolioId(@PathVariable UUID portfolioId) {

        return ResponseEntity.ok(orderService.findByPortfolioId(portfolioId));
    }

    @GetMapping("/asset/{assetId}")
    @Operation(summary = "Consultar ordens por ativo")
    public ResponseEntity<List<OrderResponse>> findByAssetId(@PathVariable UUID assetId) {

        return ResponseEntity.ok(orderService.findByAssetId(assetId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Consultar ordens por status")
    public ResponseEntity<List<OrderResponse>> findByStatus(@PathVariable OrderStatus status) {

        return ResponseEntity.ok(orderService.findByStatus(status));
    }

    @GetMapping("/type/{orderType}")
    @Operation(summary = "Consultar ordens por tipo")
    public ResponseEntity<List<OrderResponse>> findByOrderType(@PathVariable OrderType orderType) {

        return ResponseEntity.ok(orderService.findByOrderType(orderType));
    }

    @GetMapping("/ticker/{ticker}")
    @Operation(summary = "Consultar ordens por ticker")
    public ResponseEntity<List<OrderResponse>> findByTicker(@PathVariable String ticker) {

        return ResponseEntity.ok(orderService.findByTicker(ticker));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Consultar histórico da ordem")
    public ResponseEntity<List<OrderStatusHistoryResponse>> findHistory(@PathVariable UUID id) {

        return ResponseEntity.ok(orderService.findHistory(id));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Consultar estatísticas das ordens")
    public ResponseEntity<OrderStatisticsResponse> statistics() {

        return ResponseEntity.ok(orderService.statistics());
    }
}
