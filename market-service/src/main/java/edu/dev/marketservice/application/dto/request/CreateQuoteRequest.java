package edu.dev.marketservice.application.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateQuoteRequest(

        @NotNull
        UUID assetId,

        @NotNull
        @Positive
        @Digits(integer = 11, fraction = 8)
        BigDecimal price,

        @NotNull
        @PastOrPresent
        OffsetDateTime quotedAt
) {
}
