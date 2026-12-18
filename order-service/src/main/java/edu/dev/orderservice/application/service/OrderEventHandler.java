package edu.dev.orderservice.application.service;

import edu.dev.orderservice.application.event.OrderEvent;
import edu.dev.orderservice.application.port.ProcessedEventStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventHandler {

    private final ProcessedEventStore processedEventStore;

    @Transactional
    public void handle(OrderEvent event) {

        if (event == null
                || event.eventId() == null
                || event.orderId() == null
                || event.eventType() == null
                || !Integer.valueOf(1).equals(event.eventVersion())) {

            throw new IllegalArgumentException("Evento financeiro inválido ou versão não suportada");
        }

        if (!processedEventStore.registerIfAbsent(event)) {

            log.warn("Evento duplicado ignorado. eventId={}, orderId={}",
                    event.eventId(),
                    event.orderId());

            return;
        }

        switch (event.eventType()) {

            case ORDER_CREATED -> log.info("Ordem criada. orderId={}", event.orderId());
            case ORDER_EXECUTED -> log.info("Ordem executada. orderId={}, amount={}",
                    event.orderId(),
                    event.totalAmount());
            case ORDER_CANCELLED -> log.info("Ordem cancelada. orderId={}", event.orderId());
            case ORDER_REJECTED -> log.warn(
                    "Ordem rejeitada. orderId={}, reason={}",
                    event.orderId(), event.failureReason());
        }
    }
}