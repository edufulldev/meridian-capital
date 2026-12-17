package edu.dev.orderservice.infrastructure.persistence.adapter;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.domain.model.Order;
import edu.dev.orderservice.infrastructure.persistence.mapper.OrderEntityMapper;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderJpaRepository;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository repository;
    private final OrderEntityMapper mapper;

    @Override
    public Order save(Order order) {

        var entity = mapper.toEntity(order);
        var savedEntity = repository.saveAndFlush(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Order> findById(UUID id) {

        return repository.findById(id.toString()).map(mapper::toDomain);
    }

    @Override
    public List<Order> findAll() {

        return mapper.toDomainList(
                repository.findAllByOrderByCreatedAtDesc());
    }

    @Override
    public List<Order> findByInvestorId(UUID investorId) {

        return mapper.toDomainList(
                repository.findByInvestorIdOrderByCreatedAtDesc(
                        investorId.toString()));
    }

    @Override
    public List<Order> findByPortfolioId(UUID portfolioId) {

        return mapper.toDomainList(
                repository.findByPortfolioIdOrderByCreatedAtDesc(
                        portfolioId.toString()));
    }

    @Override
    public List<Order> findByAssetId(UUID assetId) {

        return mapper.toDomainList(
                repository.findByAssetIdOrderByCreatedAtDesc(
                        assetId.toString()));
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {

        return mapper.toDomainList(
                repository.findByStatusOrderByCreatedAtDesc(status));
    }

    @Override
    public List<Order> findByOrderType(OrderType orderType) {

        return mapper.toDomainList(
                repository.findByOrderTypeOrderByCreatedAtDesc(
                        orderType));
    }

    @Override
    public List<Order> findByTicker(String ticker) {

        return mapper.toDomainList(
                repository.findByTickerOrderByCreatedAtDesc(ticker));
    }

    @Override
    public long countByStatus(OrderStatus status) {

        return repository.countByStatus(status);
    }
}
