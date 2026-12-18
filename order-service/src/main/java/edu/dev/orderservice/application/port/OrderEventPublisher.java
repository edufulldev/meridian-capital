package edu.dev.orderservice.application.port;

import edu.dev.orderservice.application.event.OrderEvent;

import java.util.concurrent.CompletableFuture;

public interface OrderEventPublisher {

    CompletableFuture<Void> publish(OrderEvent event);
}
