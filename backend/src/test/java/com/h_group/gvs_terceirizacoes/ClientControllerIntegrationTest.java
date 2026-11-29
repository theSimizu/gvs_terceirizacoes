package com.h_group.gvs_terceirizacoes;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;
import com.h_group.gvs_terceirizacoes.entity.UserRole;
import com.h_group.gvs_terceirizacoes.repository.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ClientControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.h_group.gvs_terceirizacoes.repository.ClientRepository clientRepository;

    @BeforeAll
    void authenticate() throws Exception {
        String email = "client-suite-" + UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Client Suite",
                                  "email": "%s",
                                  "password": "secret123"
                                }
                                """.formatted(email)))
                .andExpect(status().isCreated());

        var admin = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        admin.setRole(UserRole.ADM);
        userRepository.save(admin);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "secret123"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();

        token = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("token")
                .asString();
    }

    @Test
    void listWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Authentication token not provided"));
    }

    @Test
    void createClientReturnsCreatedClient() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clientBody(uniqueCnpj(), "Created Company")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.legalName").value("Created Company"))
                .andExpect(jsonPath("$.status").value("active"));
    }

    @Test
    void createClientWithMissingFieldsReturnsValidationDetails() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "legalName": "Incomplete Company"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void duplicateCnpjReturnsConflict() throws Exception {
        String cnpj = uniqueCnpj();
        String body = clientBody(cnpj, "Duplicate Company");

        mockMvc.perform(post("/api/clientes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/clientes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CNPJ already registered"));
    }

    @Test
    void getCreatedClientReturnsClient() throws Exception {
        String id = createClient(uniqueCnpj(), "Findable Company");

        mockMvc.perform(get("/api/clientes/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.legalName").value("Findable Company"));
    }

    @Test
    void updateClientChangesProvidedFields() throws Exception {
        String id = createClient(uniqueCnpj(), "Updatable Company");

        mockMvc.perform(put("/api/clientes/{id}", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "(11) 97777-6666"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.legalName").value("Updatable Company"))
                .andExpect(jsonPath("$.phone").value("(11) 97777-6666"));
    }

    @Test
    void deleteClientReturnsNoContent() throws Exception {
        String id = createClient(uniqueCnpj(), "Deletable Company");

        mockMvc.perform(delete("/api/clientes/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clientes/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Client not found"));
    }

    @Test
    void createsPersonWithMaskedCpfAndStoresDigits() throws Exception {
        mockMvc.perform(post("/api/clientes").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(clientBody("123.456.789-09", "Pessoa Exemplo")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.cnpj").value("12345678909"));
    }

    @Test
    void updatesCompanyToPersonAndAllowsEditingOwnDocument() throws Exception {
        String id = createClient(uniqueCnpj(), "Pessoa Atualizada");
        for (String document : new String[]{"98765432100", "987.654.321-00"}) {
            mockMvc.perform(put("/api/clientes/{id}", id).header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"cnpj\":\"" + document + "\"}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.cnpj").value("98765432100"));
        }
    }

    @Test
    void rejectsCpfDuplicatedWithAnotherMask() throws Exception {
        createClient("321.654.987-00", "Primeira Pessoa");
        mockMvc.perform(post("/api/clientes").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(clientBody("32165498700", "Outra Pessoa")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("CPF already registered"));
    }

    @Test
    void rejectsInvalidDocumentShapes() throws Exception {
        for (String document : new String[]{"123456789012", "1234567890123", "CNPJinvalid00000", "123-456-789-09"}) {
            mockMvc.perform(post("/api/clientes").header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON).content(clientBody(document, "Documento Incorreto")))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void protectsLegacyMaskedCnpjFromDuplicateAndPreservesOldRow() throws Exception {
        var legacy = new com.h_group.gvs_terceirizacoes.entity.Client();
        legacy.setLegalName("Empresa Anterior");
        legacy.setCnpj("98.765.432/0001-11");
        legacy.setEmail("legacy@example.com");
        legacy.setPhone("11999998888");
        legacy = clientRepository.save(legacy);
        mockMvc.perform(post("/api/clientes").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(clientBody("98765432000111", "Outra Empresa")))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/clientes/{id}", legacy.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cnpj").value("98.765.432/0001-11"));
    }

    @Test
    void rejectsChangingDocumentToAnotherPersonsCpf() throws Exception {
        createClient("45678912300", "Pessoa Existente");
        String id = createClient(uniqueCnpj(), "Outro Cliente");
        mockMvc.perform(put("/api/clientes/{id}", id).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"cnpj\":\"456.789.123-00\"}"))
                .andExpect(status().isConflict());
    }

    private String createClient(String cnpj, String legalName) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/clientes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clientBody(cnpj, legalName)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id")
                .asString();
    }

    private String clientBody(String cnpj, String legalName) {
        return """
                {
                  "legalName": "%s",
                  "cnpj": "%s",
                  "email": "contact@example.com",
                  "phone": "(11) 99999-8888",
                  "address": "Street A, 123",
                  "status": "active"
                }
                """.formatted(legalName, cnpj);
    }

    private String uniqueCnpj() {
        return "%014d".formatted(Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000_000L));
    }
}
