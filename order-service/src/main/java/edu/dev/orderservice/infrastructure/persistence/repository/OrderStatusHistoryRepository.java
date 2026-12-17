package edu.dev.orderservice.infrastructure.persistence.repository;

import edu.dev.orderservice.domain.model.OrderStatusHistory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderStatusHistoryRepository {

    OrderStatusHistory save(OrderStatusHistory history);

    Optional<OrderStatusHistory> findById(UUID id);

    List<OrderStatusHistory> findByOrderId(UUID orderId);
}
