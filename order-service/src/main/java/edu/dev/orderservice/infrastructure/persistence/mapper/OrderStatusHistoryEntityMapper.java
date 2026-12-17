package edu.dev.orderservice.infrastructure.persistence.mapper;

import edu.dev.orderservice.domain.model.OrderStatusHistory;
import edu.dev.orderservice.infrastructure.persistence.entity.OrderStatusHistoryEntity;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface OrderStatusHistoryEntityMapper {

    OrderStatusHistoryEntity toEntity(OrderStatusHistory history);

    default OrderStatusHistory toDomain(OrderStatusHistoryEntity entity) {

        if (entity == null) {
            return null;
        }

        return OrderStatusHistory.restore(
                UUID.fromString(entity.getId()),
                UUID.fromString(entity.getOrderId()),
                entity.getPreviousStatus(),
                entity.getNewStatus(),
                entity.getReason(),
                entity.getCreatedAt()
        );
    }
    List<OrderStatusHistory> toDomainList(List<OrderStatusHistoryEntity> entities);
}
