package edu.dev.orderservice.infrastructure.messaging;

import edu.dev.orderservice.application.event.OrderEvent;
import edu.dev.orderservice.application.service.OrderEventHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaOrderEventConsumer {

    private final ObjectMapper objectMapper;
    private final OrderEventHandler eventHandler;

    @KafkaListener(
            topics = "${meridian.kafka.topics.order-events}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(ConsumerRecord<String, String> record) {

        log.info(
                "Mensagem recebida. topic={}, partition={}, offset={}, key={}",
                record.topic(),
                record.partition(),
                record.offset(),
                record.key()
        );

        OrderEvent event = objectMapper.readValue(record.value(), OrderEvent.class);

        eventHandler.handle(event);

        log.info(
                "Evento processado. eventId={}, type={}, orderId={}",
                event.eventId(),
                event.eventType(),
                event.orderId()
        );
    }
}
