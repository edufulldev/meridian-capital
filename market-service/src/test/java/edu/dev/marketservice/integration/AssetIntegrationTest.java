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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class AssetIntegrationTest {

    private static final String BASE_URL = "/api/v1/assets";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AssetJpaRepository assetRepository;

    @Autowired
    private QuoteJpaRepository quoteRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void setUp() {

        quoteRepository.deleteAll();
        assetRepository.deleteAll();

        var cache = cacheManager.getCache("latest-quotes");

        if (cache != null) {
            cache.clear();
        }
    }

    @Test
    void shouldCreateAsset() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createAssetJson()))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.ticker").value("PETR4"))
                .andExpect(jsonPath("$.name").value("Petrobras"))
                .andExpect(jsonPath("$.assetType").value("STOCK"))
                .andExpect(jsonPath("$.currency").value("BRL"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldRejectDuplicateAsset() throws Exception {

        createAsset();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createAssetJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldFindAssetById() throws Exception {

        String id = createAsset();

        mockMvc.perform(get(BASE_URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.ticker").value("PETR4"));
    }

    @Test
    void shouldFindAssetByTicker() throws Exception {

        createAsset();

        mockMvc.perform(get(BASE_URL + "/ticker/petr4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("PETR4"));
    }

    @Test
    void shouldReturnNotFoundForUnknownAsset() throws Exception {

        mockMvc.perform(get(BASE_URL + "/ticker/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldRejectInvalidAsset() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ticker").exists())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.assetType").exists())
                .andExpect(jsonPath("$.errors.exchange").exists())
                .andExpect(jsonPath("$.errors.currency").exists());
    }

    @Test
    void shouldListAssets() throws Exception {

        createAsset();

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ticker").value("PETR4"));
    }

    @Test
    void shouldFindAssetsByType() throws Exception {

        createAsset();

        mockMvc.perform(get(BASE_URL + "/type/STOCK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].assetType").value("STOCK"));
    }

    @Test
    void shouldFindActiveAssets() throws Exception {

        createAsset();

        mockMvc.perform(get(BASE_URL + "/status")
                        .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void shouldSearchAssetsByName() throws Exception {

        createAsset();

        mockMvc.perform(get(BASE_URL + "/search")
                        .param("name", "petro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ticker").value("PETR4"));
    }

    @Test
    void shouldUpdateAsset() throws Exception {

        String id = createAsset();

        String request = """
                {
                    "name": "Petrobras PN",
                    "assetType": "STOCK",
                    "exchange": "B3",
                    "currency": "BRL"
                }
                """;

        mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Petrobras PN"))
                .andExpect(jsonPath("$.ticker").value("PETR4"));
    }

    @Test
    void shouldDeactivateAsset() throws Exception {

        String id = createAsset();

        mockMvc.perform(patch(BASE_URL + "/{id}/deactivate", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void shouldActivateAsset() throws Exception {

        String id = createAsset();

        mockMvc.perform(patch(BASE_URL + "/{id}/deactivate", id))
                .andExpect(status().isOk());

        mockMvc.perform(patch(BASE_URL + "/{id}/activate", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldRejectActivationOfActiveAsset() throws Exception {

        String id = createAsset();

        mockMvc.perform(patch(BASE_URL + "/{id}/activate", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectInvalidUuid() throws Exception {

        mockMvc.perform(get(BASE_URL + "/123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private String createAsset() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createAssetJson()))
                .andExpect(status().isCreated());

        return assetRepository.findByTicker("PETR4")
                .orElseThrow()
                .getId();
    }

    private String createAssetJson() {

        return """
                {
                    "ticker": "PETR4",
                    "name": "Petrobras",
                    "assetType": "STOCK",
                    "exchange": "B3",
                    "currency": "BRL"
                }
                """;
    }

}
