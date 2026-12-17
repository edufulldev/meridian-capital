package edu.dev.orderservice.application.service;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import edu.dev.orderservice.domain.model.Order;
import edu.dev.orderservice.domain.model.OrderStatusHistory;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderRepository;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderTransactionService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;

    @Transactional
    public Order create(Order order) {

        Order savedOrder = orderRepository.save(order);

        registerHistory(
                savedOrder,
                null,
                "Ordem criada com sucesso");

        return savedOrder;
    }

    @Transactional
    public Order validate(UUID orderId) {

        Order order = findById(orderId);
        OrderStatus previousStatus = order.getStatus();

        order.validate();

        return saveTransition(
                order,
                previousStatus,
                "Ordem validada com sucesso");
    }

    @Transactional
    public Order startProcessing(UUID orderId) {

        Order order = findById(orderId);
        OrderStatus previousStatus = order.getStatus();

        order.startProcessing();

        return saveTransition(order, previousStatus, "Processamento iniciado");
    }

    @Transactional
    public Order execute(UUID orderId) {

        Order order = findById(orderId);
        OrderStatus previousStatus = order.getStatus();

        order.execute();

        return saveTransition(order, previousStatus, "Ordem executada com sucesso");
    }

    @Transactional
    public Order cancel(UUID orderId) {

        Order order = findById(orderId);
        OrderStatus previousStatus = order.getStatus();

        order.cancel();

        return saveTransition(order, previousStatus, "Ordem cancelada");
    }

    @Transactional
    public Order reject(UUID orderId, String reason) {

        Order order = findById(orderId);
        OrderStatus previousStatus = order.getStatus();

        order.reject(reason);

        return saveTransition(order, previousStatus, reason);
    }

    @Transactional
    public Order fail(UUID orderId, String reason) {

        Order order = findById(orderId);
        OrderStatus previousStatus = order.getStatus();

        order.fail(reason);

        return saveTransition(order, previousStatus, reason);
    }

    public Order findById(UUID orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ordem não encontrada: " + orderId));
    }

    private Order saveTransition(
            Order order,
            OrderStatus previousStatus,
            String reason) {

        Order savedOrder = orderRepository.save(order);

        registerHistory(savedOrder, previousStatus, reason);

        return savedOrder;
    }

    private void registerHistory(
            Order order,
            OrderStatus previousStatus,
            String reason) {

        OrderStatusHistory history =
                OrderStatusHistory.create(
                        order.getId(),
                        previousStatus,
                        order.getStatus(),
                        reason);

        historyRepository.save(history);
    }
}
