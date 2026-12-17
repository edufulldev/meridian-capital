package edu.dev.orderservice.application.mapper;

import edu.dev.orderservice.application.dto.response.OrderResponse;
import edu.dev.orderservice.domain.model.Order;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toResponse(Order order);

    List<OrderResponse> toResponseList(List<Order> orders);
}
