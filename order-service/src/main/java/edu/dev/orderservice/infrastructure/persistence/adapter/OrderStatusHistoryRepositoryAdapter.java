package edu.dev.orderservice.infrastructure.persistence.adapter;

import edu.dev.orderservice.domain.model.OrderStatusHistory;
import edu.dev.orderservice.infrastructure.persistence.mapper.OrderStatusHistoryEntityMapper;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderStatusHistoryJpaRepository;
import edu.dev.orderservice.infrastructure.persistence.repository.OrderStatusHistoryRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderStatusHistoryRepositoryAdapter implements OrderStatusHistoryRepository {

    private final OrderStatusHistoryJpaRepository repository;
    private final OrderStatusHistoryEntityMapper mapper;
    private final EntityManager entityManager;

    @Override
    public OrderStatusHistory save(OrderStatusHistory history) {

        var entity = mapper.toEntity(history);
        entityManager.persist(entity);

        return mapper.toDomain(entity);
    }

    @Override
    public Optional<OrderStatusHistory> findById(UUID id) {

        return repository.findById(id.toString())
                .map(mapper::toDomain);
    }

    @Override
    public List<OrderStatusHistory> findByOrderId(UUID orderId) {

        return mapper.toDomainList(
                repository.findByOrderIdOrderByCreatedAtAsc(
                        orderId.toString()));
    }
}
