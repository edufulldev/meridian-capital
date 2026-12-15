package edu.dev.marketservice.integration;

import edu.dev.marketservice.TestcontainersConfiguration;
import edu.dev.marketservice.application.dto.response.QuoteResponse;
import edu.dev.marketservice.infrastructure.persistence.repository.AssetJpaRepository;
import edu.dev.marketservice.infrastructure.persistence.repository.QuoteJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RedisCacheIntegrationTest {

    private static final String ASSET_URL = "/api/v1/assets";
    private static final String QUOTE_URL = "/api/v1/quotes";

    private static final String CACHE_NAME = "latest-quotes";

    private static final String CACHE_KEY =
            "meridian:market:latest-quotes::PETR4";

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

    @Autowired
    private StringRedisTemplate redisTemplate;

    private String assetId;

    @BeforeEach
    void setUp() throws Exception {

        quoteRepository.deleteAll();
        assetRepository.deleteAll();

        var cache = cacheManager.getCache(CACHE_NAME);

        assertThat(cache).isNotNull();

        cache.clear();

        assetId = createAsset();
    }

    @Test
    void shouldPopulateCacheOnCacheMiss() throws Exception {

        createQuote("35.00", FIRST_DATE);

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isFalse();

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(35.00));

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isTrue();
    }

    @Test
    void shouldReturnCachedQuoteOnCacheHit() throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk());

        // Remove a cotação diretamente do Oracle,
        // sem passar pelo serviço de invalidação.
        quoteRepository.deleteAll();

        assertThat(quoteRepository.count()).isZero();

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(35.00));
    }

    @Test
    void shouldNormalizeCacheKey() throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/petr4"))
                .andExpect(status().isOk());

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isTrue();

        assertThat(redisTemplate.hasKey(
                "meridian:market:latest-quotes::petr4"))
                .isFalse();

        mockMvc.perform(get(QUOTE_URL + "/latest/Petr4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(35.00));
    }

    @Test
    void shouldEvictCacheWhenNewQuoteIsCreated()
            throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk());

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isTrue();

        createQuote("38.50", SECOND_DATE);

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isFalse();

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(38.50));

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isTrue();
    }

    @Test
    void shouldSerializeQuoteAsJson() throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk());

        String cachedJson = redisTemplate.opsForValue()
                .get(CACHE_KEY);

        assertThat(cachedJson)
                .isNotNull()
                .startsWith("{")
                .contains("\"assetId\"")
                .contains("\"price\"")
                .contains("\"quotedAt\"")
                .contains(assetId);

        var cache = cacheManager.getCache(CACHE_NAME);

        assertThat(cache).isNotNull();

        QuoteResponse cachedQuote =
                cache.get("PETR4", QuoteResponse.class);

        assertThat(cachedQuote).isNotNull();

        assertThat(cachedQuote.assetId().toString())
                .isEqualTo(assetId);

        assertThat(cachedQuote.price())
                .isEqualByComparingTo("35.00");
    }

    @Test
    void shouldConfigureCacheExpiration() throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk());

        Long ttl = redisTemplate.getExpire(
                CACHE_KEY,
                TimeUnit.SECONDS
        );

        assertThat(ttl)
                .isNotNull()
                .isPositive()
                .isLessThanOrEqualTo(60L);
    }

    @Test
    void shouldNotCacheMissingQuote() throws Exception {

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isNotFound());

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isFalse();
    }

    @Test
    void shouldPreserveCacheWhenQuoteCreationFails()
            throws Exception {

        createQuote("35.00", FIRST_DATE);

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk());

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isTrue();

        mockMvc.perform(post(QUOTE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuoteJson(
                                "36.00",
                                FIRST_DATE
                        )))
                .andExpect(status().isConflict());

        assertThat(redisTemplate.hasKey(CACHE_KEY))
                .isTrue();

        mockMvc.perform(get(QUOTE_URL + "/latest/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(35.00));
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
                                price,
                                quotedAt
                        )))
                .andExpect(status().isCreated());
    }

    private String createQuoteJson(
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