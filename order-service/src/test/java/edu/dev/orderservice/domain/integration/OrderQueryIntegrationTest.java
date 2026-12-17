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

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderQueryIntegrationTest {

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

        when(portfolioGateway.findByInvestorId(investorId))
                .thenReturn(new PortfolioGateway.PortfolioData(
                        portfolioId,
                        investorId,
                        new BigDecimal("10000.00"),
                        BigDecimal.ZERO,
                        "BRL"));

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
    void shouldFindOrderById() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(get(BASE_URL + "/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(orderId.toString()))
                .andExpect(jsonPath("$.investorId")
                        .value(investorId.toString()))
                .andExpect(jsonPath("$.status")
                        .value("VALIDATED"));
    }

    @Test
    void shouldFindAllOrders() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id",
                        hasItem(orderId.toString())));
    }

    @Test
    void shouldFindOrdersByInvestor() throws Exception {

        createOrder("BUY", "10");
        createOrder("SELL", "20");

        mockMvc.perform(get(
                        BASE_URL + "/investor/{investorId}",
                        investorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].investorId",
                        everyItem(is(investorId.toString()))));
    }

    @Test
    void shouldFindOrdersByPortfolio() throws Exception {

        createOrder("BUY", "10");

        mockMvc.perform(get(
                        BASE_URL + "/portfolio/{portfolioId}",
                        portfolioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].portfolioId")
                        .value(portfolioId.toString()));
    }

    @Test
    void shouldFindOrdersByAsset() throws Exception {

        createOrder("BUY", "10");

        mockMvc.perform(get(
                        BASE_URL + "/asset/{assetId}",
                        assetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].assetId")
                        .value(assetId.toString()));
    }

    @Test
    void shouldFindOrdersByStatus() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(get(
                        BASE_URL + "/status/VALIDATED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id",
                        hasItem(orderId.toString())))
                .andExpect(jsonPath("$[*].status",
                        everyItem(is("VALIDATED"))));
    }

    @Test
    void shouldFindOrdersByType() throws Exception {

        UUID orderId = createOrder("SELL", "20");

        mockMvc.perform(get(BASE_URL + "/type/SELL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id",
                        hasItem(orderId.toString())))
                .andExpect(jsonPath("$[*].orderType",
                        everyItem(is("SELL"))));
    }

    @Test
    void shouldFindOrdersByTicker() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(get(BASE_URL + "/ticker/petr4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id",
                        hasItem(orderId.toString())))
                .andExpect(jsonPath("$[*].ticker",
                        everyItem(is("PETR4"))));
    }

    @Test
    void shouldFindOrderStatusHistory() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(patch(
                        BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("EXECUTED"));

        mockMvc.perform(get(
                        BASE_URL + "/{id}/history", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].newStatus")
                        .value("PENDING"))
                .andExpect(jsonPath("$[1].newStatus")
                        .value("VALIDATED"))
                .andExpect(jsonPath("$[2].newStatus")
                        .value("PROCESSING"))
                .andExpect(jsonPath("$[3].newStatus")
                        .value("EXECUTED"));
    }

    @Test
    void shouldReturnOrderStatistics() throws Exception {

        createOrder("BUY", "10");

        mockMvc.perform(get(BASE_URL + "/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders",
                        greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.validatedOrders",
                        greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.pendingOrders").isNumber())
                .andExpect(jsonPath("$.processingOrders").isNumber())
                .andExpect(jsonPath("$.executedOrders").isNumber())
                .andExpect(jsonPath("$.cancelledOrders").isNumber())
                .andExpect(jsonPath("$.rejectedOrders").isNumber())
                .andExpect(jsonPath("$.failedOrders").isNumber());
    }

    @Test
    void shouldReturnNotFoundForUnknownOrder() throws Exception {

        mockMvc.perform(get(
                        BASE_URL + "/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title")
                        .value("Recurso não encontrado"));
    }

    private UUID createOrder(String orderType, String quantity)
            throws Exception {

        String request = """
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

        String location = mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status")
                        .value("VALIDATED"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        return UUID.fromString(
                location.substring(location.lastIndexOf('/') + 1));
    }
}
