package edu.dev.portfolioservice;

import edu.dev.portfolioservice.application.port.InvestorGateway;
import edu.dev.portfolioservice.application.port.MarketGateway;
import edu.dev.portfolioservice.application.dto.request.CreatePortfolioRequest;
import edu.dev.portfolioservice.application.service.PortfolioService;
import org.junit.jupiter.api.BeforeEach;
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
class CashTransactionIntegrationTest {

    private static final String BASE_URL =
            "/api/v1/cash-transactions/portfolio/";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PortfolioService portfolioService;

    @MockitoBean
    private InvestorGateway investorGateway;

    @MockitoBean
    private MarketGateway marketGateway;

    private UUID portfolioId;

    @BeforeEach
    void setUp() {

        var investorId = UUID.randomUUID();

        when(investorGateway.findById(investorId))
                .thenReturn(new InvestorGateway.InvestorData(
                        investorId,
                        "ACTIVE"
                ));

        portfolioId = portfolioService.create(
                new CreatePortfolioRequest(investorId)
        ).id();
    }

    @Test
    void shouldDeposit() throws Exception {

        mockMvc.perform(post(BASE_URL + portfolioId + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("1000.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType")
                        .value("DEPOSIT"))
                .andExpect(jsonPath("$.balanceBefore").value(0))
                .andExpect(jsonPath("$.balanceAfter").value(1000));

        assertBalance(1000, 0);
    }

    @Test
    void shouldWithdraw() throws Exception {

        deposit("1000.00");

        mockMvc.perform(post(BASE_URL + portfolioId + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("300.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType")
                        .value("WITHDRAWAL"))
                .andExpect(jsonPath("$.balanceAfter").value(700));

        assertBalance(700, 0);
    }

    @Test
    void shouldRejectInsufficientBalance() throws Exception {

        deposit("100.00");

        mockMvc.perform(post(BASE_URL + portfolioId + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("500.00")))
                .andExpect(status().isConflict());

        assertBalance(100, 0);
    }

    @Test
    void shouldReserveBalance() throws Exception {

        deposit("1000.00");

        mockMvc.perform(post(BASE_URL + portfolioId + "/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("400.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType")
                        .value("RESERVATION"))
                .andExpect(jsonPath("$.balanceAfter").value(600))
                .andExpect(jsonPath("$.reservedAfter").value(400));

        assertBalance(600, 400);
    }

    @Test
    void shouldReleaseBalance() throws Exception {

        deposit("1000.00");

        mockMvc.perform(post(BASE_URL + portfolioId + "/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("400.00")))
                .andExpect(status().isCreated());

        mockMvc.perform(post(BASE_URL + portfolioId + "/release")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("200.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType")
                        .value("RELEASE"))
                .andExpect(jsonPath("$.balanceAfter").value(800))
                .andExpect(jsonPath("$.reservedAfter").value(200));

        assertBalance(800, 200);
    }

    @Test
    void shouldRejectInvalidAmount() throws Exception {

        mockMvc.perform(post(BASE_URL + portfolioId + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request("-100.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());

        assertBalance(0, 0);
    }

    @Test
    void shouldFindTransactionHistory() throws Exception {

        deposit("1000.00");
        deposit("500.00");

        mockMvc.perform(get(BASE_URL + portfolioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    private void deposit(String amount) throws Exception {

        mockMvc.perform(post(BASE_URL + portfolioId + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(amount)))
                .andExpect(status().isCreated());
    }

    private void assertBalance(
            int available,
            int reserved
    ) throws Exception {

        mockMvc.perform(get(
                        "/api/v1/portfolios/{id}",
                        portfolioId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableBalance")
                        .value(available))
                .andExpect(jsonPath("$.reservedBalance")
                        .value(reserved));
    }

    private String request(String amount) {

        return """
                {
                    "amount": %s,
                    "description": "Teste de integração"
                }
                """.formatted(amount);
    }
}