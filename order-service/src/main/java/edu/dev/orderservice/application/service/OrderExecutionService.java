package edu.dev.orderservice.application.service;

import edu.dev.orderservice.application.port.PortfolioGateway;
import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.exception.ConflictException;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import edu.dev.orderservice.domain.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderExecutionService {

    private final OrderTransactionService transactionService;
    private final OrderValidationService validationService;
    private final PortfolioGateway portfolioGateway;

    public Order execute(UUID orderId) {

        Order order = transactionService.findById(orderId);

        if (order.getStatus() != OrderStatus.VALIDATED) {
            throw new ConflictException("Somente ordens validadas podem ser executadas");
        }
        try {

            validationService.validateFinancialResources(order);

        } catch (ConflictException | ResourceNotFoundException ex) {

            return transactionService.reject(orderId, ex.getMessage());
        }
        order = transactionService.startProcessing(orderId);

        log.info(
                "Iniciando processamento da ordem: {} - {}",
                order.getId(),
                order.getOrderType());

        try {

            if (order.isBuy()) {
                executeBuy(order);
            } else {
                executeSell(order);
            }

        } catch (RestClientException ex) {

            log.error(
                    "Saga interrompida. orderId={}, portfolioId={}, "
                            + "orderType={}, status=PROCESSING. "
                            + "Reconciliação financeira necessária.",
                    order.getId(),
                    order.getPortfolioId(),
                    order.getOrderType(),
                    ex
            );

            throw ex;
        }

        Order executedOrder = transactionService.execute(orderId);

        log.info("Ordem executada com sucesso: {}", orderId);

        return executedOrder;
    }

    private void executeBuy(Order order) {

        var reservation = new PortfolioGateway.CashMovementData(
                order.getTotalAmount(),
                order.getId(),
                "Reserva para compra de " + order.getTicker()
        );

        portfolioGateway.reserve(order.getPortfolioId(), reservation);

        log.info(
                "Saldo reservado para ordem {}: {}",
                order.getId(),
                order.getTotalAmount());

        var settlement = new PortfolioGateway.SettlementData(
                order.getId(),
                order.getAssetId(),
                order.getQuantity(),
                order.getUnitPrice()
        );

        portfolioGateway.settleBuy(
                order.getPortfolioId(),
                settlement);
    }
    private void executeSell(Order order) {

        var settlement = new PortfolioGateway.SettlementData(
                order.getId(),
                order.getAssetId(),
                order.getQuantity(),
                order.getUnitPrice()
        );

        portfolioGateway.settleSell(order.getPortfolioId(), settlement);
    }
}
