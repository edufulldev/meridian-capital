package edu.dev.orderservice.infrastructure.persistence.adapter;

import edu.dev.orderservice.application.event.OrderEvent;
import edu.dev.orderservice.application.port.ProcessedEventStore;
import edu.dev.orderservice.infrastructure.persistence.repository.ProcessedEventJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProcessedEventStoreAdapter implements ProcessedEventStore {

    private final ProcessedEventJpaRepository repository;

    @Override
    public boolean registerIfAbsent(OrderEvent event) {

        return repository.registerIfAbsent(
                event.eventId().toString(),
                event.orderId().toString(),
                event.eventType().name()
        ) == 1;
    }
}
