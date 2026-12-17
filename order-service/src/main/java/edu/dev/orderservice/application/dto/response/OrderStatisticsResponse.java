package edu.dev.orderservice.application.dto.response;

public record OrderStatisticsResponse(

        long totalOrders,
        long pendingOrders,
        long validatedOrders,
        long processingOrders,
        long executedOrders,
        long cancelledOrders,
        long rejectedOrders,
        long failedOrders
) {
}
