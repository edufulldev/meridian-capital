package edu.dev.orderservice.infrastructure.persistence.repository;

import edu.dev.orderservice.infrastructure.persistence.entity.OrderStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderStatusHistoryJpaRepository extends JpaRepository<OrderStatusHistoryEntity, String> {

    Optional<OrderStatusHistoryEntity> findById(String id);

    List<OrderStatusHistoryEntity> findByOrderIdOrderByCreatedAtAsc(String orderId);
}
