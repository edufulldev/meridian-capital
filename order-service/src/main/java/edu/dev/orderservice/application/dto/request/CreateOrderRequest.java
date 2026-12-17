package edu.dev.orderservice.application.dto.request;

import edu.dev.orderservice.domain.enums.OrderType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderRequest(

        @NotNull(message = "Investidor é obrigatório")
        UUID investorId,

        @NotNull(message = "Ativo é obrigatório")
        UUID assetId,

        @NotNull(message = "Tipo da ordem é obrigatório")
        OrderType orderType,

        @NotNull(message = "Quantidade é obrigatória")
        @Positive(message = "Quantidade deve ser maior que zero")
        @Digits(integer = 11, fraction = 8)
        BigDecimal quantity
) {
}
