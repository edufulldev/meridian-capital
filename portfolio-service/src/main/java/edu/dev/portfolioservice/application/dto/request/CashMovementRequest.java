package edu.dev.portfolioservice.application.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CashMovementRequest(

        @NotNull(message = "Valor é obrigatório")
        @Positive(message = "Valor deve ser maior que zero")
        @Digits(
                integer = 17,
                fraction = 2,
                message = "Valor financeiro inválido"
        )
        BigDecimal amount,

        UUID referenceId,

        @Size(max = 255, message = "Descrição deve possuir até 255 caracteres")
        String description
) {
}
