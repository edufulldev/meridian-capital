package edu.dev.orderservice.infrastructure.persistence.repository;

import edu.dev.orderservice.domain.enums.OutboxStatus;
import edu.dev.orderservice.infrastructure.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxJpaRepository extends JpaRepository<OutboxEventEntity, String> {

    List<OutboxEventEntity>
    findTop50ByStatusOrderByCreatedAtAscIdAsc(OutboxStatus status);

    long countByStatus(OutboxStatus status);
}
