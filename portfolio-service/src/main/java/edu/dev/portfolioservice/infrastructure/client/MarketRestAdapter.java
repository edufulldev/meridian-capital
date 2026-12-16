package edu.dev.portfolioservice.infrastructure.client;

import edu.dev.portfolioservice.application.port.MarketGateway;
import edu.dev.portfolioservice.domain.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class MarketRestAdapter implements MarketGateway {

    private final RestClient restClient;

    public MarketRestAdapter( @Qualifier("marketRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public MarketAsset findAssetById(UUID assetId) {

        try {
            var asset = restClient.get()
                    .uri("/api/v1/assets/{id}", assetId)
                    .retrieve()
                    .body(MarketAsset.class);

            if (asset == null) {
                throw new IllegalStateException(
                        "Resposta vazia do Market Service");
            }
            return asset;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException(
                    "Ativo não encontrado: " + assetId  );
        }
    }

    @Override
    public MarketQuote findLatestQuote(String ticker) {

        try {
            var quote = restClient.get()
                    .uri("/api/v1/quotes/latest/{ticker}", ticker)
                    .retrieve()
                    .body(MarketQuote.class);

            if (quote == null) {
                throw new IllegalStateException(
                        "Resposta vazia do Market Service");
            }
            return quote;
        } catch (HttpClientErrorException.NotFound exception) {

            throw new ResourceNotFoundException(
                    "Cotação não encontrada: " + ticker);
        }
    }
}
