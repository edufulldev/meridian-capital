package edu.dev.orderservice.infrastructure.client;

import edu.dev.orderservice.application.port.PortfolioGateway;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class PortfolioRestAdapter implements PortfolioGateway {

    private final RestClient restClient;

    public PortfolioRestAdapter(
            @Qualifier("portfolioRestClient")
            RestClient restClient) {

        this.restClient = restClient;
    }

    @Override
    public PortfolioData findByInvestorId(UUID investorId) {

        try {

            PortfolioData portfolio = restClient.get()
                    .uri("/api/v1/portfolios/investor/{investorId}",
                            investorId)
                    .retrieve()
                    .body(PortfolioData.class);

            if (portfolio == null) {
                throw new RestClientException("Resposta vazia do Portfolio Service");
            }

            return portfolio;

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResourceNotFoundException(
                    "Carteira não encontrada para o investidor: "
                            + investorId);
        }
    }

    @Override
    public PositionData findPosition(UUID portfolioId, UUID assetId) {

        try {

            PositionData position = restClient.get()
                    .uri("/api/v1/positions/portfolio/{portfolioId}/asset/{assetId}",
                            portfolioId, assetId)
                    .retrieve()
                    .body(PositionData.class);

            if (position == null) {
                throw new RestClientException(  "Resposta vazia ao consultar posição");
            }

            return position;

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResourceNotFoundException(
                    "Posição não encontrada para o ativo: "
                            + assetId);
        }
    }

    @Override
    public void reserve(UUID portfolioId, CashMovementData request) {

        restClient.post()
                .uri("/api/v1/cash-transactions/portfolio/{portfolioId}/reserve",
                        portfolioId)
                .body(request)
                .retrieve()
                .toBodilessEntity();

    }

    @Override
    public void release(UUID portfolioId, CashMovementData request) {

        restClient.post()
                .uri("/api/v1/cash-transactions/portfolio/{portfolioId}/release",
                        portfolioId)
                .body(request)
                .retrieve()
                .toBodilessEntity();

    }

    @Override
    public void settleBuy(UUID portfolioId, SettlementData request) {

        restClient.post()
                .uri("/api/v1/positions/portfolio/{portfolioId}/buy",
                        portfolioId)
                .body(request)
                .retrieve()
                .toBodilessEntity();

    }

    @Override
    public void settleSell(UUID portfolioId, SettlementData request) {

        restClient.post()
                .uri("/api/v1/positions/portfolio/{portfolioId}/sell",
                        portfolioId)
                .body(request)
                .retrieve()
                .toBodilessEntity();

    }
}
