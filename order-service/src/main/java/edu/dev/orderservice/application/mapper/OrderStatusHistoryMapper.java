package edu.dev.orderservice.application.mapper;

import edu.dev.orderservice.application.dto.response.OrderStatusHistoryResponse;
import edu.dev.orderservice.domain.model.OrderStatusHistory;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderStatusHistoryMapper {

    OrderStatusHistoryResponse toResponse(
            OrderStatusHistory history);

    List<OrderStatusHistoryResponse> toResponseList(
            List<OrderStatusHistory> histories);
}
