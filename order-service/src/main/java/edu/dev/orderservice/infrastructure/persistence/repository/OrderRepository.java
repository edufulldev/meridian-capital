package edu.dev.orderservice.infrastructure.persistence.repository;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.domain.model.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Order save(Order order);
    Optional<Order> findById(UUID id);

    List<Order> findAll();
    List<Order> findByInvestorId(UUID investorId);
    List<Order> findByPortfolioId(UUID portfolioId);
    List<Order> findByAssetId(UUID assetId);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByOrderType(OrderType orderType);
    List<Order> findByTicker(String ticker);

    long countByStatus(OrderStatus status);
}
