package edu.dev.orderservice.application.service;

import edu.dev.orderservice.application.dto.request.CreateOrderRequest;
import edu.dev.orderservice.application.dto.response.OrderResponse;
import edu.dev.orderservice.application.dto.response.OrderStatisticsResponse;
import edu.dev.orderservice.application.dto.response.OrderStatusHistoryResponse;
import edu.dev.orderservice.application.mapper.OrderMapper;
import edu.dev.orderservice.application.mapper.OrderStatusHistoryMapper;
import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.domain.exception.ConflictException;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import edu.dev.orderservice.domain.model.Order;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderRepository;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;

    private final OrderMapper orderMapper;
    private final OrderStatusHistoryMapper historyMapper;

    private final OrderValidationService validationService;
    private final OrderTransactionService transactionService;
    private final OrderExecutionService executionService;

    public OrderResponse create(CreateOrderRequest request) {

        Order order = validationService.prepareOrder(request);
        order = transactionService.create(order);

        try {

            validationService.validateFinancialResources(order);

        } catch (ConflictException | ResourceNotFoundException ex) {

            Order rejectedOrder = transactionService.reject(
                    order.getId(),
                    ex.getMessage());

            return orderMapper.toResponse(rejectedOrder);
        }
        Order validatedOrder = transactionService.validate(
                order.getId());

        return orderMapper.toResponse(validatedOrder);
    }

    public OrderResponse execute(UUID orderId) {

        return orderMapper.toResponse(executionService.execute(orderId));
    }

    public OrderResponse cancel(UUID orderId) {

        return orderMapper.toResponse(transactionService.cancel(orderId));
    }

    public OrderResponse findById(UUID orderId) {

        return orderMapper.toResponse(transactionService.findById(orderId));
    }

    public List<OrderResponse> findAll() {

        return orderMapper.toResponseList(orderRepository.findAll());
    }

    public List<OrderResponse> findByInvestorId(UUID investorId) {

        return orderMapper.toResponseList(orderRepository.findByInvestorId(investorId));
    }

    public List<OrderResponse> findByPortfolioId(UUID portfolioId) {

        return orderMapper.toResponseList(orderRepository.findByPortfolioId(portfolioId));
    }

    public List<OrderResponse> findByAssetId(UUID assetId) {

        return orderMapper.toResponseList(orderRepository.findByAssetId(assetId));
    }

    public List<OrderResponse> findByStatus(OrderStatus status) {

        return orderMapper.toResponseList(orderRepository.findByStatus(status));
    }

    public List<OrderResponse> findByOrderType(OrderType orderType) {

        return orderMapper.toResponseList(orderRepository.findByOrderType(orderType));
    }

    public List<OrderResponse> findByTicker(String ticker) {

        return orderMapper.toResponseList(
                orderRepository.findByTicker(ticker.trim().toUpperCase(Locale.ROOT)));
    }

    public List<OrderStatusHistoryResponse> findHistory(UUID orderId) {

        transactionService.findById(orderId);

        return historyMapper.toResponseList(historyRepository.findByOrderId(orderId));
    }

    public OrderStatisticsResponse statistics() {

        long pending = orderRepository.countByStatus(OrderStatus.PENDING);
        long validated = orderRepository.countByStatus(OrderStatus.VALIDATED);
        long processing = orderRepository.countByStatus(OrderStatus.PROCESSING);
        long executed = orderRepository.countByStatus(OrderStatus.EXECUTED);
        long cancelled = orderRepository.countByStatus(OrderStatus.CANCELLED);
        long rejected = orderRepository.countByStatus(OrderStatus.REJECTED);
        long failed = orderRepository.countByStatus(OrderStatus.FAILED);

        long total = pending + validated + processing
                + executed + cancelled + rejected + failed;
        return new OrderStatisticsResponse(
                total,
                pending,
                validated,
                processing,
                executed,
                cancelled,
                rejected,
                failed);

    }
}
