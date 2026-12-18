package edu.dev.orderservice.infrastructure.persistence.adapter;

import edu.dev.orderservice.application.event.OrderEvent;
import edu.dev.orderservice.application.port.OutboxEventStore;
import edu.dev.orderservice.domain.enums.OutboxStatus;
import edu.dev.orderservice.infrastructure.persistence.entity.OutboxEventEntity;
import edu.dev.orderservice.infrastructure.persistence.repository.OutboxJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Repository
@RequiredArgsConstructor
public class OutboxEventStoreAdapter implements OutboxEventStore {

    private final OutboxJpaRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void save(OrderEvent event) {

        String payload = objectMapper.writeValueAsString(event);

        OutboxEventEntity entity = OutboxEventEntity.builder()
                .id(event.eventId().toString())
                .aggregateId(event.orderId().toString())
                .eventType(event.eventType().name())
                .payload(payload)
                .status(OutboxStatus.PENDING)
                .attempts(0)
                .createdAt(event.occurredAt())
                .build();

        repository.save(entity);

        log.info(
                "Evento registrado no Outbox. eventId={}, type={}, orderId={}",
                event.eventId(),
                event.eventType(),
                event.orderId()
        );
    }
}
