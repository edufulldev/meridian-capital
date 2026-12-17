package edu.dev.orderservice.domain.integration;

import edu.dev.orderservice.TestcontainersConfiguration;
import edu.dev.orderservice.application.port.InvestorGateway;
import edu.dev.orderservice.application.port.MarketGateway;
import edu.dev.orderservice.application.port.PortfolioGateway;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderCreationIntegrationTest {

    private static final String BASE_URL = "/api/v1/orders";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvestorGateway investorGateway;

    @MockitoBean
    private MarketGateway marketGateway;

    @MockitoBean
    private PortfolioGateway portfolioGateway;

    private UUID investorId;
    private UUID assetId;
    private UUID portfolioId;

    @BeforeEach
    void setUp() {

        investorId = UUID.randomUUID();
        assetId = UUID.randomUUID();
        portfolioId = UUID.randomUUID();

        when(investorGateway.findById(investorId))
                .thenReturn(new InvestorGateway.InvestorData(
                        investorId,
                        "ACTIVE",
                        "MODERATE"));

        when(marketGateway.findAssetById(assetId))
                .thenReturn(new MarketGateway.MarketAsset(
                        assetId,
                        "PETR4",
                        "BRL",
                        true));

        when(marketGateway.findLatestQuote("PETR4"))
                .thenReturn(new MarketGateway.MarketQuote(
                        assetId,
                        new BigDecimal("38.50"),
                        OffsetDateTime.now()));

        mockPortfolio("10000.00");

        when(portfolioGateway.findPosition(portfolioId, assetId))
                .thenReturn(new PortfolioGateway.PositionData(
                        UUID.randomUUID(),
                        portfolioId,
                        assetId,
                        "PETR4",
                        new BigDecimal("100"),
                        new BigDecimal("35.00")));
    }

    @Test
    void shouldCreateBuyOrder() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("BUY", "10")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.orderType").value("BUY"))
                .andExpect(jsonPath("$.status").value("VALIDATED"))
                .andExpect(jsonPath("$.ticker").value("PETR4"))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.unitPrice").value(38.50))
                .andExpect(jsonPath("$.totalAmount").value(385.00));
    }

    @Test
    void shouldCreateSellOrder() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("SELL", "20")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderType").value("SELL"))
                .andExpect(jsonPath("$.status").value("VALIDATED"))
                .andExpect(jsonPath("$.totalAmount").value(770.00));
    }

    @Test
    void shouldRejectInactiveInvestor() throws Exception {

        when(investorGateway.findById(investorId))
                .thenReturn(new InvestorGateway.InvestorData(
                        investorId,
                        "INACTIVE",
                        "MODERATE"));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("BUY", "10")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectInactiveAsset() throws Exception {

        when(marketGateway.findAssetById(assetId))
                .thenReturn(new MarketGateway.MarketAsset(
                        assetId,
                        "PETR4",
                        "BRL",
                        false));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("BUY", "10")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectOrderWithInsufficientBalance() throws Exception {

        mockPortfolio("100.00");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("BUY", "10")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.failureReason").isNotEmpty());
    }

    @Test
    void shouldRejectOrderWithInsufficientQuantity() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("SELL", "200")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.failureReason").isNotEmpty());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("BUY", "0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantity").exists());
    }

    private void mockPortfolio(String balance) {

        when(portfolioGateway.findByInvestorId(investorId))
                .thenReturn(new PortfolioGateway.PortfolioData(
                        portfolioId,
                        investorId,
                        new BigDecimal(balance),
                        BigDecimal.ZERO,
                        "BRL"));
    }

    private String createRequest(String orderType, String quantity) {

        return """
                {
                    "investorId": "%s",
                    "assetId": "%s",
                    "orderType": "%s",
                    "quantity": %s
                }
                """.formatted(
                investorId,
                assetId,
                orderType,
                quantity);
    }
}