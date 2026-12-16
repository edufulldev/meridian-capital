package edu.dev.portfolioservice.application.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreatePortfolioRequest(

        @NotNull(message = "Investidor é obrigatório")
        UUID investorId

) {
}
