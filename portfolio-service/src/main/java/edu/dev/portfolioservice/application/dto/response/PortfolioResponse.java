package edu.dev.portfolioservice.application.dto.response;

import edu.dev.portfolioservice.domain.enums.Currency;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PortfolioResponse(

        UUID id,
        UUID investorId,
        BigDecimal availableBalance,
        BigDecimal reservedBalance,
        BigDecimal totalBalance,
        Currency currency,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
