package edu.dev.orderservice.infrastructure.persistence.mapper;

import edu.dev.orderservice.domain.model.Order;
import edu.dev.orderservice.infrastructure.persistence.entity.OrderEntity;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface OrderEntityMapper {

    OrderEntity toEntity(Order order);

    default Order toDomain(OrderEntity entity) {

        if (entity == null) {
            return null;
        }

        return Order.restore(
                UUID.fromString(entity.getId()),
                UUID.fromString(entity.getInvestorId()),
                UUID.fromString(entity.getPortfolioId()),
                UUID.fromString(entity.getAssetId()),
                entity.getTicker(),
                entity.getOrderType(),
                entity.getStatus(),
                entity.getQuantity(),
                entity.getUnitPrice(),
                entity.getTotalAmount(),
                entity.getFailureReason(),
                entity.getVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getExecutedAt()
        );
    }
    List<Order> toDomainList(List<OrderEntity> entities);
}
