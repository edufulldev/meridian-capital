package edu.dev.orderservice.infrastructure.persistence.repository;

import edu.dev.orderservice.infrastructure.persistence.entity.ProcessedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessedEventJpaRepository
        extends JpaRepository<ProcessedEventEntity, String> {

    @Modifying
    @Query(value = """
            INSERT /*+ IGNORE_ROW_ON_DUPKEY_INDEX(PROCESSED_EVENTS (EVENT_ID)) */
            INTO PROCESSED_EVENTS (
                EVENT_ID,
                ORDER_ID,
                EVENT_TYPE,
                PROCESSED_AT
            )
            VALUES (
                :eventId,
                :orderId,
                :eventType,
                SYSTIMESTAMP
            )
            """, nativeQuery = true)
    int registerIfAbsent(
            @Param("eventId") String eventId,
            @Param("orderId") String orderId,
            @Param("eventType") String eventType
    );
}