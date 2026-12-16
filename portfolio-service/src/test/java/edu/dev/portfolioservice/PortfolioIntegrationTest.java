package edu.dev.portfolioservice;

import edu.dev.portfolioservice.application.port.InvestorGateway;
import edu.dev.portfolioservice.application.port.MarketGateway;
import edu.dev.portfolioservice.domain.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PortfolioIntegrationTest {

    private static final String BASE_URL = "/api/v1/portfolios";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvestorGateway investorGateway;

    @MockitoBean
    private MarketGateway marketGateway;

    @Test
    void shouldCreatePortfolio() throws Exception {

        var investorId = UUID.randomUUID();

        mockActiveInvestor(investorId);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(investorId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.investorId")
                        .value(investorId.toString()))
                .andExpect(jsonPath("$.availableBalance").value(0))
                .andExpect(jsonPath("$.reservedBalance").value(0))
                .andExpect(jsonPath("$.currency").value("BRL"));
    }

    @Test
    void shouldRejectDuplicatePortfolio() throws Exception {

        var investorId = UUID.randomUUID();

        mockActiveInvestor(investorId);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(investorId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(investorId)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectInactiveInvestor() throws Exception {

        var investorId = UUID.randomUUID();

        when(investorGateway.findById(investorId))
                .thenReturn(new InvestorGateway.InvestorData(
                        investorId,
                        "INACTIVE"
                ));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(investorId)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectInvestorNotFound() throws Exception {

        var investorId = UUID.randomUUID();

        when(investorGateway.findById(investorId))
                .thenThrow(new ResourceNotFoundException(
                        "Investidor não encontrado"
                ));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(investorId)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindPortfolioByInvestor() throws Exception {

        var investorId = UUID.randomUUID();

        mockActiveInvestor(investorId);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(investorId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get(
                        BASE_URL + "/investor/{investorId}",
                        investorId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.investorId")
                        .value(investorId.toString()));
    }

    @Test
    void shouldRejectPortfolioNotFound() throws Exception {

        mockMvc.perform(get(
                        BASE_URL + "/{id}",
                        UUID.randomUUID()
                ))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.investorId").exists());
    }

    private void mockActiveInvestor(UUID investorId) {

        when(investorGateway.findById(investorId))
                .thenReturn(new InvestorGateway.InvestorData(
                        investorId,
                        "ACTIVE"
                ));
    }

    private String createRequest(UUID investorId) {

        return """
                {
                    "investorId": "%s"
                }
                """.formatted(investorId);
    }
}