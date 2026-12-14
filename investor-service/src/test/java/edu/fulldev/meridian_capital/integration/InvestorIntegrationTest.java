
package edu.fulldev.meridian_capital.integration;

import edu.fulldev.meridian_capital.TestcontainersConfiguration;
import edu.fulldev.meridian_capital.infrastructure.persistence.repository.InvestorJpaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class InvestorIntegrationTest {

    private static final String BASE_URL = "/api/v1/investors";

    private static final String INVESTOR_JSON = """
            {
                "fullName": "João Silva",
                "email": "joao@example.com",
                "document": "52998224725",
                "birthDate": "1990-05-10",
                "riskProfile": "MODERATE"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InvestorJpaRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateInvestor() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVESTOR_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.fullName").value("João Silva"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldFindInvestorById() throws Exception {

        String location = createInvestor();

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("joao@example.com"));
    }

    @Test
    void shouldFindAllInvestors() throws Exception {

        createInvestor();

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldUpdateInvestor() throws Exception {

        String location = createInvestor();

        String request = """
                {
                    "fullName": "João Silva Santos",
                    "email": "joao.santos@example.com",
                    "riskProfile": "AGGRESSIVE"
                }
                """;

        mockMvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("João Silva Santos"))
                .andExpect(jsonPath("$.riskProfile").value("AGGRESSIVE"));
    }

    @Test
    void shouldDeactivateInvestor() throws Exception {

        String location = createInvestor();

        mockMvc.perform(patch(location + "/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void shouldActivateInvestor() throws Exception {

        String location = createInvestor();

        mockMvc.perform(patch(location + "/deactivate"))
                .andExpect(status().isOk());

        mockMvc.perform(patch(location + "/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldBlockInvestor() throws Exception {

        String location = createInvestor();

        mockMvc.perform(patch(location + "/block"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    void shouldUnblockInvestor() throws Exception {

        String location = createInvestor();

        mockMvc.perform(patch(location + "/block"))
                .andExpect(status().isOk());

        mockMvc.perform(patch(location + "/unblock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        createInvestor();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVESTOR_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Já existe um investidor com esse e-mail"));
    }

    @Test
    void shouldRejectDuplicateDocument() throws Exception {

        createInvestor();

        String request = INVESTOR_JSON.replace(
                "joao@example.com",
                "outro@example.com"
        );

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Já existe um investidor com esse CPF"));
    }

    @Test
    void shouldReturnNotFound() throws Exception {

        mockMvc.perform(get(BASE_URL + "/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void shouldRejectInvalidStatusTransition() throws Exception {

        String location = createInvestor();

        mockMvc.perform(patch(location + "/block"))
                .andExpect(status().isOk());

        mockMvc.perform(patch(location + "/activate"))
                .andExpect(status().isConflict());
    }

    private String createInvestor() throws Exception {

        String location = mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVESTOR_JSON))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        return java.net.URI.create(location).getPath();
    }
}
