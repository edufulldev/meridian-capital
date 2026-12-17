package edu.dev.orderservice.infrastructure.persistence.repository;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, String> {

    List<OrderEntity> findAllByOrderByCreatedAtDesc();
    List<OrderEntity> findByInvestorIdOrderByCreatedAtDesc(String investorId);
    List<OrderEntity> findByPortfolioIdOrderByCreatedAtDesc(String portfolioId);
    List<OrderEntity> findByAssetIdOrderByCreatedAtDesc(String assetId);
    List<OrderEntity> findByStatusOrderByCreatedAtDesc(OrderStatus status);
    List<OrderEntity> findByOrderTypeOrderByCreatedAtDesc(OrderType orderType);
    List<OrderEntity> findByTickerOrderByCreatedAtDesc(String ticker);

    long countByStatus(OrderStatus status);
}
