package edu.dev.orderservice.application.port;

import edu.dev.orderservice.application.event.OrderEvent;

public interface ProcessedEventStore {
    boolean registerIfAbsent(OrderEvent event);
}
