package edu.dev.orderservice.infrastructure.client;

import edu.dev.orderservice.application.port.MarketGateway;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class MarketRestAdapter implements MarketGateway {

    private final RestClient restClient;

    public MarketRestAdapter(
            @Qualifier("marketRestClient")
            RestClient restClient) {

        this.restClient = restClient;
    }

    @Override
    public MarketAsset findAssetById(UUID assetId) {

        try {
            MarketAsset asset = restClient.get()
                    .uri("/api/v1/assets/{id}", assetId)
                    .retrieve()
                    .body(MarketAsset.class);

            if (asset == null) {
                throw new RestClientException("Resposta vazia do Market Service");
            }
            return asset;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException(
                    "Ativo não encontrado: " + assetId);
        }
    }

    @Override
    public MarketQuote findLatestQuote(String ticker) {

        try {

            MarketQuote quote = restClient.get()
                    .uri("/api/v1/quotes/latest/{ticker}", ticker)
                    .retrieve()
                    .body(MarketQuote.class);

            if (quote == null) {
                throw new RestClientException("Cotação vazia retornada pelo Market Service");
            }

            return quote;

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResourceNotFoundException("Cotação não encontrada para: " + ticker);
        }
    }
}
