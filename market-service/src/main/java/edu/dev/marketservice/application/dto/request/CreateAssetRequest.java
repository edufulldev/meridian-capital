package edu.dev.marketservice.application.dto.request;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.enums.Currency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAssetRequest(

        @NotBlank
        @Size(max = 20)
        String ticker,

        @NotBlank
        @Size(max = 150)
        String name,

        @NotNull
        AssetType assetType,

        @NotBlank
        @Size(max = 30)
        String exchange,

        @NotNull
        Currency currency
) {
}
