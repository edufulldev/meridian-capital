package edu.dev.orderservice.infrastructure.scheduler;

import edu.dev.orderservice.application.event.OrderEvent;
import edu.dev.orderservice.application.port.OrderEventPublisher;
import edu.dev.orderservice.domain.enums.OutboxStatus;
import edu.dev.orderservice.infrastructure.persistence.entity.OutboxEventEntity;
import edu.dev.orderservice.infrastructure.persistence.repository.OutboxJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxSchedule {

    private static final int MAX_ATTEMPTS = 5;

    private final OutboxJpaRepository repository;
    private final OrderEventPublisher publisher;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "${meridian.outbox.fixed-delay:5000}")
    public void publishPendingEvents() {

        List<OutboxEventEntity> events =
                repository.findTop50ByStatusOrderByCreatedAtAscIdAsc(
                        OutboxStatus.PENDING
                );

        for (OutboxEventEntity entity : events) {

            if (!publishEvent(entity)) {
                break;
            }
        }
    }

    private boolean publishEvent(OutboxEventEntity entity) {
        try {
            OrderEvent event = objectMapper.readValue(entity.getPayload(), OrderEvent.class);

            publisher.publish(event).get(15, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();
            return false;
        } catch (Exception exception) {

            registerFailure(entity, exception);
            return false;
        }

        entity.setStatus(OutboxStatus.PUBLISHED);
        entity.setPublishedAt(
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        entity.setLastError(null);

        repository.save(entity);

        log.info("Outbox publicado com sucesso. eventId={}", entity.getId());

        return true;
    }

    private void registerFailure(OutboxEventEntity entity, Exception exception) {

        int attempts = entity.getAttempts() + 1;
        entity.setAttempts(attempts);
        String error = exception.toString();

        entity.setLastError(error.substring(0, Math.min(error.length(), 1000)));

        if (attempts >= MAX_ATTEMPTS) {
            entity.setStatus(OutboxStatus.FAILED);
        }
        repository.save(entity);

        log.error(
                "Falha no Outbox. eventId={}, attempts={}, status={}",
                entity.getId(),
                attempts,
                entity.getStatus(),
                exception
        );
    }
}
