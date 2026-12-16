package edu.dev.portfolioservice;

import edu.dev.portfolioservice.application.dto.request.CreatePortfolioRequest;
import edu.dev.portfolioservice.application.port.InvestorGateway;
import edu.dev.portfolioservice.application.port.MarketGateway;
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

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PositionIntegrationTest {

    private static final String BASE_URL =
            "/api/v1/positions/portfolio/";

    private static final String CASH_URL =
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
    private UUID assetId;

    @BeforeEach
    void setUp() throws Exception {

        var investorId = UUID.randomUUID();
        assetId = UUID.randomUUID();

        when(investorGateway.findById(investorId))
                .thenReturn(new InvestorGateway.InvestorData(
                        investorId,
                        "ACTIVE"
                ));

        when(marketGateway.findAssetById(assetId))
                .thenReturn(new MarketGateway.MarketAsset(
                        assetId,
                        "PETR4",
                        "BRL",
                        true
                ));

        portfolioId = portfolioService.create(
                new CreatePortfolioRequest(investorId)
        ).id();

        cashMovement("deposit", "10000.00");
    }

    @Test
    void shouldSettleBuy() throws Exception {

        cashMovement("reserve", "3500.00");

        mockMvc.perform(post(BASE_URL + portfolioId + "/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderRequest("100", "35.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("PETR4"))
                .andExpect(jsonPath("$.quantity").value(100))
                .andExpect(jsonPath("$.averagePrice").value(35))
                .andExpect(jsonPath("$.investedValue").value(3500));

        assertBalance(6500, 0);
    }

    @Test
    void shouldCalculateAveragePrice() throws Exception {

        buy("100", "35.00", "3500.00");
        buy("100", "40.00", "4000.00");

        mockMvc.perform(get(
                        BASE_URL + portfolioId + "/asset/" + assetId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(200))
                .andExpect(jsonPath("$.averagePrice").value(37.5))
                .andExpect(jsonPath("$.investedValue").value(7500));

        assertBalance(2500, 0);
    }

    @Test
    void shouldSettleSell() throws Exception {

        buy("100", "35.00", "3500.00");

        mockMvc.perform(post(BASE_URL + portfolioId + "/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderRequest("50", "40.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(50))
                .andExpect(jsonPath("$.averagePrice").value(35))
                .andExpect(jsonPath("$.investedValue").value(1750));

        assertBalance(8500, 0);
    }

    @Test
    void shouldRejectInsufficientQuantity() throws Exception {

        buy("100", "35.00", "3500.00");

        mockMvc.perform(post(BASE_URL + portfolioId + "/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderRequest("150", "40.00")))
                .andExpect(status().isConflict());

        mockMvc.perform(get(
                        BASE_URL + portfolioId + "/asset/" + assetId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(100));

        assertBalance(6500, 0);
    }

    @Test
    void shouldRejectBuyWithoutReservation() throws Exception {

        mockMvc.perform(post(BASE_URL + portfolioId + "/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderRequest("100", "35.00")))
                .andExpect(status().isConflict());

        assertBalance(10000, 0);
    }

    @Test
    void shouldFindActivePositions() throws Exception {

        buy("100", "35.00", "3500.00");

        mockMvc.perform(get(BASE_URL + portfolioId + "/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ticker").value("PETR4"));
    }

    @Test
    void shouldCalculatePortfolioSummary() throws Exception {

        buy("100", "35.00", "3500.00");

        when(marketGateway.findLatestQuote("PETR4"))
                .thenReturn(new MarketGateway.MarketQuote(
                        assetId,
                        new BigDecimal("38.50"),
                        OffsetDateTime.now()
                ));

        mockMvc.perform(get(
                        "/api/v1/portfolios/" + portfolioId + "/summary"
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvestedValue").value(3500))
                .andExpect(jsonPath("$.totalMarketValue").value(3850))
                .andExpect(jsonPath("$.totalProfitLoss").value(350))
                .andExpect(jsonPath("$.totalProfitLossPercentage").value(10))
                .andExpect(jsonPath("$.totalEquity").value(10350))
                .andExpect(jsonPath("$.totalPositions").value(1));
    }

    private void buy(
            String quantity,
            String price,
            String amount
    ) throws Exception {

        cashMovement("reserve", amount);

        mockMvc.perform(post(BASE_URL + portfolioId + "/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderRequest(quantity, price)))
                .andExpect(status().isOk());
    }

    private void cashMovement(
            String operation,
            String amount
    ) throws Exception {

        var request = """
                {
                    "amount": %s,
                    "description": "Teste de integração"
                }
                """.formatted(amount);

        mockMvc.perform(post(
                        CASH_URL + portfolioId + "/" + operation
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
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
                .andExpect(jsonPath("$.availableBalance").value(available))
                .andExpect(jsonPath("$.reservedBalance").value(reserved));
    }

    private String orderRequest(
            String quantity,
            String price
    ) {
        return """
                {
                    "orderId": "%s",
                    "assetId": "%s",
                    "quantity": %s,
                    "price": %s
                }
                """.formatted(
                UUID.randomUUID(),
                assetId,
                quantity,
                price
        );
    }
}