package edu.dev.orderservice.infrastructure.messaging;

import edu.dev.orderservice.application.event.OrderEvent;
import edu.dev.orderservice.application.port.OrderEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public KafkaOrderEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${meridian.kafka.topics.order-events}")
            String topic) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @Override
    public CompletableFuture<Void> publish(OrderEvent event) {

        try {

            String key = event.orderId().toString();
            String payload = objectMapper.writeValueAsString(event);

            return kafkaTemplate.send(topic, key, payload)
                    .whenComplete((result, exception) -> {

                        if (exception != null) {
                            log.error(
                                    "Falha ao publicar evento. eventId={}, orderId={}",
                                    event.eventId(),
                                    event.orderId(),
                                    exception
                            );
                        } else {
                            log.info(
                                    "Evento publicado. eventId={}, type={}, topic={}, partition={}, offset={}",
                                    event.eventId(),
                                    event.eventType(),
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset()
                            );
                        }
                    })
                    .thenAccept(result -> {});
        }catch (Exception exception) {
            log.error(
                    "Erro ao preparar publicação do evento. eventId={}",
                    event.eventId(),
                    exception
            );
            return CompletableFuture.failedFuture(exception);
        }
    }
}
