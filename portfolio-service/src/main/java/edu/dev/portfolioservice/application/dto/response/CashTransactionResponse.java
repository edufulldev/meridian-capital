package edu.dev.portfolioservice.application.dto.response;

import edu.dev.portfolioservice.domain.enums.CashTransactionType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CashTransactionResponse(

        UUID id,
        UUID portfolioId,
        CashTransactionType transactionType,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        BigDecimal reservedBefore,
        BigDecimal reservedAfter,
        UUID referenceId,
        String description,
        OffsetDateTime createdAt
) {
}
