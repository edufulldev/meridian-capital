package edu.dev.portfolioservice.infrastructure.client;

import edu.dev.portfolioservice.application.port.InvestorGateway;
import edu.dev.portfolioservice.domain.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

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
            var investor = restClient.get()
                    .uri("/api/v1/investors/{id}", investorId)
                    .retrieve()
                    .body(InvestorData.class);

            if (investor == null) {
                throw new IllegalStateException(
                        "Resposta vazia do Investor Service");
            }

            return investor;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException(
                    "Investidor não encontrado: " + investorId);
        }
    }
}
