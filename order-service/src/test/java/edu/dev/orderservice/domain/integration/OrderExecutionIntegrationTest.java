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
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderExecutionIntegrationTest {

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
    void shouldExecuteBuyOrder() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(patch(BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EXECUTED"))
                .andExpect(jsonPath("$.executedAt").exists());

        var inOrder = inOrder(portfolioGateway);

        inOrder.verify(portfolioGateway).reserve(
                eq(portfolioId),
                argThat(request ->
                        request.referenceId().equals(orderId)
                                && request.amount().compareTo(
                                new BigDecimal("385.00")) == 0));

        inOrder.verify(portfolioGateway).settleBuy(
                eq(portfolioId),
                argThat(request ->
                        request.orderId().equals(orderId)
                                && request.assetId().equals(assetId)
                                && request.quantity().compareTo(
                                new BigDecimal("10")) == 0
                                && request.price().compareTo(
                                new BigDecimal("38.50")) == 0));
    }

    @Test
    void shouldExecuteSellOrder() throws Exception {

        UUID orderId = createOrder("SELL", "20");

        mockMvc.perform(patch(BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EXECUTED"))
                .andExpect(jsonPath("$.executedAt").exists());

        verify(portfolioGateway).settleSell(
                eq(portfolioId),
                argThat(request ->
                        request.orderId().equals(orderId)
                                && request.assetId().equals(assetId)
                                && request.quantity().compareTo(
                                new BigDecimal("20")) == 0));

        verify(portfolioGateway, never())
                .reserve(any(UUID.class), any());
    }

    @Test
    void shouldCancelOrder() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(patch(BASE_URL + "/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(portfolioGateway, never())
                .reserve(any(UUID.class), any());

        verify(portfolioGateway, never())
                .settleBuy(any(UUID.class), any());
    }

    @Test
    void shouldRejectExecutionOfCancelledOrder() throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(patch(BASE_URL + "/{id}/cancel", orderId))
                .andExpect(status().isOk());

        mockMvc.perform(patch(BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isConflict());

        verify(portfolioGateway, never())
                .settleBuy(any(UUID.class), any());
    }

    @Test
    void shouldRejectExecutionOfAlreadyExecutedOrder()
            throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockMvc.perform(patch(BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EXECUTED"));

        mockMvc.perform(patch(BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isConflict());

        verify(portfolioGateway, times(1))
                .reserve(eq(portfolioId), any());

        verify(portfolioGateway, times(1))
                .settleBuy(eq(portfolioId), any());
    }

    @Test
    void shouldRejectOrderWhenBalanceChangesBeforeExecution()
            throws Exception {

        UUID orderId = createOrder("BUY", "10");

        mockPortfolio("100.00");

        mockMvc.perform(patch(BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.failureReason").isNotEmpty());

        verify(portfolioGateway, never())
                .reserve(any(UUID.class), any());

        verify(portfolioGateway, never())
                .settleBuy(any(UUID.class), any());
    }

    @Test
    void shouldKeepOrderProcessingWhenSettlementTimesOut()
            throws Exception {

        UUID orderId = createOrder("BUY", "10");

        doThrow(new ResourceAccessException(
                "Timeout durante a liquidação"))
                .when(portfolioGateway)
                .settleBuy(eq(portfolioId), any());

        mockMvc.perform(patch(BASE_URL + "/{id}/execute", orderId))
                .andExpect(status().isServiceUnavailable());

        mockMvc.perform(get(BASE_URL + "/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSING"));

        verify(portfolioGateway, times(1))
                .reserve(eq(portfolioId), any());

        verify(portfolioGateway, times(1))
                .settleBuy(eq(portfolioId), any());

        verify(portfolioGateway, never())
                .release(any(UUID.class), any());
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
                .andExpect(jsonPath("$.status").value("VALIDATED"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        return UUID.fromString(
                location.substring(location.lastIndexOf('/') + 1));
    }
}
