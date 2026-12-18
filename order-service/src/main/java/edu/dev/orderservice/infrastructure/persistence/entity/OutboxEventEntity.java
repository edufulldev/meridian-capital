package edu.dev.orderservice.infrastructure.persistence.entity;

import edu.dev.orderservice.domain.enums.OutboxStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "OUTBOX_EVENTS")
public class OutboxEventEntity {

    @Id
    @Column(name = "ID", length = 36, nullable = false)
    private String id;

    @Column(name = "AGGREGATE_ID", length = 36, nullable = false)
    private String aggregateId;

    @Column(name = "EVENT_TYPE", length = 50, nullable = false)
    private String eventType;

    @Lob
    @Column(name = "PAYLOAD", nullable = false)
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 20, nullable = false)
    private OutboxStatus status;

    @Column(name = "ATTEMPTS", nullable = false)
    private Integer attempts;

    @Column(name = "LAST_ERROR", length = 1000)
    private String lastError;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "PUBLISHED_AT")
    private OffsetDateTime publishedAt;
}
