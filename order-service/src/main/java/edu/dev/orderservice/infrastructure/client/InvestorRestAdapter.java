package edu.dev.orderservice.infrastructure.client;

import edu.dev.orderservice.application.port.InvestorGateway;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class InvestorRestAdapter implements InvestorGateway {

    private final RestClient restClient;

    public InvestorRestAdapter(@Qualifier("investorRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public InvestorData findById(UUID investorId) {

        try {
            InvestorData investor = restClient.get()
                    .uri("/api/v1/investors/{id}", investorId)
                    .retrieve()
                    .body(InvestorData.class);

            if (investor == null) {
                throw new RestClientException("Resposta vazia do Investor Service");
            }
            return investor;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException(
                    "Investidor não encontrado: " + investorId);
        }
    }
}
