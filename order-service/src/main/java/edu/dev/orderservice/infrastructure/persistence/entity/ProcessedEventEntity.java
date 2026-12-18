package edu.dev.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Immutable
@Table(name = "PROCESSED_EVENTS")
public class ProcessedEventEntity {

    @Id
    @Column(name = "EVENT_ID", length = 36, nullable = false)
    private String eventId;

    @Column(name = "ORDER_ID", length = 36, nullable = false)
    private String orderId;

    @Column(name = "EVENT_TYPE", length = 50, nullable = false)
    private String eventType;

    @Column(name = "PROCESSED_AT", nullable = false)
    private OffsetDateTime processedAt;
}
