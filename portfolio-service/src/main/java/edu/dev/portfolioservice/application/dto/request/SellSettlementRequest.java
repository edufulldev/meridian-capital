package edu.dev.portfolioservice.application.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record SellSettlementRequest(

        @NotNull(message = "Ordem é obrigatória")
        UUID orderId,

        @NotNull(message = "Ativo é obrigatório")
        UUID assetId,

        @NotNull(message = "Quantidade é obrigatória")
        @Positive(message = "Quantidade deve ser maior que zero")
        @Digits(integer = 11, fraction = 8)
        BigDecimal quantity,

        @NotNull(message = "Preço é obrigatório")
        @Positive(message = "Preço deve ser maior que zero")
        @Digits(integer = 11, fraction = 8)
        BigDecimal price
) {
}
