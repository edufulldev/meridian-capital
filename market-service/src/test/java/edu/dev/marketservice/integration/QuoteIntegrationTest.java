package edu.dev.marketservice.integration;

import edu.dev.marketservice.TestcontainersConfiguration;
import edu.dev.marketservice.infrastructure.persistence.repository.AssetJpaRepository;
import edu.dev.marketservice.infrastructure.persistence.repository.QuoteJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class QuoteIntegrationTest {

    private static final String ASSET_URL = "/api/v1/assets";
    private static final String QUOTE_URL = "/api/v1/quotes";

    private static final String FIRST_DATE =
            "2025-01-10T13:00:00Z";

    private static final String SECOND_DATE =
            "2025-01-10T14:00:00Z";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AssetJpaRepository assetRepository;

    @Autowired
    private QuoteJpaRepository quoteRepository;

    @Autowired
    private CacheManager cacheManager;

    private String assetId;

    @BeforeEach
    void setUp() throws Exception {

        quoteRepository.deleteAll();
        assetRepository.deleteAll();

        var cache = cacheManager.getCache("latest-quotes");

        if (cache != null) {
            cache.clear();
        }

        assetId = createAsset();
    }

    @Test
    void shouldCreateQuote() throws Exception {

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                assetId,
                                "35.00",
                                FIRST_DATE
                        )))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.assetId").value(assetId))
                .andExpect(jsonPath("$.price").value(35.00));
    }

    @Test
    void shouldRejectDuplicateQuote() throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                assetId,
                                "36.00",
                                FIRST_DATE
                        )))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectQuoteForUnknownAsset() throws Exception {

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                UUID.randomUUID().toString(),
                                "35.00",
                                FIRST_DATE
                        )))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldRejectQuoteForInactiveAsset() throws Exception {

        mockMvc.perform(
                        patch(ASSET_URL + "/{id}/deactivate", assetId))
                .andExpect(status().isOk());

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                assetId,
                                "35.00",
                                FIRST_DATE
                        )))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectNegativePrice() throws Exception {

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                assetId,
                                "-10.00",
                                FIRST_DATE
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());
    }

    @Test
    void shouldRejectZeroPrice() throws Exception {

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                assetId,
                                "0.00",
                                FIRST_DATE
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());
    }

    @Test
    void shouldFindQuoteById() throws Exception {

        createQuote("35.00", FIRST_DATE);

        String quoteId = quoteRepository.findAll()
                .getFirst()
                .getId();

        mockMvc.perform(get(QUOTE_URL + "/{id}", quoteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(quoteId))
                .andExpect(jsonPath("$.price").value(35.00));
    }

    @Test
    void shouldReturnNotFoundForUnknownQuote() throws Exception {

        mockMvc.perform(get(
                        QUOTE_URL + "/{id}",
                        UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldFindLatestQuote() throws Exception {

        createQuote("35.00", FIRST_DATE);
        createQuote("38.50", SECOND_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(38.50));
    }

    @Test
    void shouldFindLatestQuoteByNormalizedTicker() throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/petr4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(35.00));
    }

    @Test
    void shouldReturnNotFoundWhenAssetHasNoQuotes()
            throws Exception {

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldFindQuoteHistory() throws Exception {

        createQuote("35.00", FIRST_DATE);
        createQuote("38.50", SECOND_DATE);

        mockMvc.perform(get(
                        QUOTE_URL + "/asset/{assetId}",
                        assetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].price").value(38.50))
                .andExpect(jsonPath("$[1].price").value(35.00));
    }

    @Test
    void shouldFindQuotesByPeriod() throws Exception {

        createQuote("35.00", FIRST_DATE);
        createQuote("38.50", SECOND_DATE);

        mockMvc.perform(get(
                        QUOTE_URL + "/asset/{assetId}/period",
                        assetId)
                        .param("start", "2025-01-10T13:30:00Z")
                        .param("end", "2025-01-10T15:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].price").value(38.50));
    }

    @Test
    void shouldRejectInvalidPeriod() throws Exception {

        mockMvc.perform(get(
                        QUOTE_URL + "/asset/{assetId}/period",
                        assetId)
                        .param("start", SECOND_DATE)
                        .param("end", FIRST_DATE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldCalculatePositiveVariation() throws Exception {

        createQuote("35.00", FIRST_DATE);
        createQuote("38.50", SECOND_DATE);

        mockMvc.perform(get(QUOTE_URL + "/variation/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("PETR4"))
                .andExpect(jsonPath("$.previousPrice").value(35.00))
                .andExpect(jsonPath("$.currentPrice").value(38.50))
                .andExpect(jsonPath("$.percentageChange").value(10.00));
    }

    @Test
    void shouldCalculateNegativeVariation() throws Exception {

        createQuote("40.00", FIRST_DATE);
        createQuote("36.00", SECOND_DATE);

        mockMvc.perform(get(QUOTE_URL + "/variation/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.percentageChange").value(-10.00));
    }

    @Test
    void shouldRejectVariationWithInsufficientQuotes()
            throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/variation/PETR4"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private String createAsset() throws Exception {

        String request = """
                {
                    "ticker": "PETR4",
                    "name": "Petrobras",
                    "assetType": "STOCK",
                    "exchange": "B3",
                    "currency": "BRL"
                }
                """;

        mockMvc.perform(post(ASSET_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        return assetRepository.findByTicker("PETR4")
                .orElseThrow()
                .getId();
    }

    private void createQuote(
            String price,
            String quotedAt) throws Exception {

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                assetId,
                                price,
                                quotedAt
                        )))
                .andExpect(status().isCreated());
    }

    private String createQuoteJson(
            String assetId,
            String price,
            String quotedAt) {

        return """
                {
                    "assetId": "%s",
                    "price": %s,
                    "quotedAt": "%s"
                }
                """.formatted(assetId, price, quotedAt);
    }
}