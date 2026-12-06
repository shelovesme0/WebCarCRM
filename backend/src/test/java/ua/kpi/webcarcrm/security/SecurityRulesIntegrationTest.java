package ua.kpi.webcarcrm.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * End-to-end checks of the security rules through the real filter chain and database.
 * Needs the PostgreSQL container ({@code docker compose up -d db}); every test is rolled back,
 * so the development data stays untouched.
 */
// Every test signs in twice from 127.0.0.1, so the login limits are raised for this class.
@SpringBootTest(properties = {
        "app.rate-limit.login-per-ip-per-minute=1000",
        "app.rate-limit.login-per-email-per15-min=1000",
        "app.rate-limit.register-per-ip-per-hour=1000"})
@AutoConfigureMockMvc
@Transactional
class SecurityRulesIntegrationTest {

    private static final String PASSWORD = "Secret123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    private String clientToken;
    private String managerToken;

    @BeforeEach
    void signIn() throws Exception {
        String email = "it-" + UUID.randomUUID() + "@test.com";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"Тест","lastName":"Клієнт","email":"%s","password":"%s","passwordConfirmation":"%s"}
                """.formatted(email, PASSWORD, PASSWORD))).andExpect(status().isCreated());
        clientToken = login(email, PASSWORD);
        managerToken = login("manager@webcarcrm.local", "Manager123");
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("token").asText();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    @Test
    void catalogueIsPublic() throws Exception {
        mvc.perform(get("/api/cars")).andExpect(status().isOk());
        mvc.perform(get("/api/cars/brands")).andExpect(status().isOk());
    }

    @Test
    void protectedEndpointsRequireAToken() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/purchases/my")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/statistics")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/cars").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidTokenIsUnauthorizedWithJsonError() throws Exception {
        mvc.perform(get("/api/users/me").header("Authorization", bearer("not-a-jwt")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void clientCannotCallManagerEndpoints() throws Exception {
        mvc.perform(post("/api/cars").header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/purchases").header("Authorization", bearer(clientToken))).andExpect(status().isForbidden());
        mvc.perform(get("/api/test-drives").header("Authorization", bearer(clientToken))).andExpect(status().isForbidden());
        mvc.perform(get("/api/service-requests").header("Authorization", bearer(clientToken))).andExpect(status().isForbidden());
        mvc.perform(get("/api/statistics").header("Authorization", bearer(clientToken))).andExpect(status().isForbidden());
        mvc.perform(patch("/api/purchases/1/status").header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCannotUseClientOnlyEndpoints() throws Exception {
        mvc.perform(get("/api/purchases/my").header("Authorization", bearer(managerToken))).andExpect(status().isForbidden());
        mvc.perform(post("/api/service-requests").header("Authorization", bearer(managerToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerSeesStatistics() throws Exception {
        mvc.perform(get("/api/statistics").header("Authorization", bearer(managerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carsByStatus.AVAILABLE").exists());
    }

    @Test
    void loginWithWrongPasswordIsUnauthorized() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"manager@webcarcrm.local\",\"password\":\"Wrong12345\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationValidatesInputAndRejectsDuplicates() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"","lastName":"X","email":"bad","password":"short","passwordConfirmation":"short"}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"A","lastName":"B","email":"manager@webcarcrm.local","password":"%s","passwordConfirmation":"%s"}
                """.formatted(PASSWORD, PASSWORD))).andExpect(status().isConflict());
    }

    @Test
    void malformedRequestsGetJsonErrorsInsteadOf500() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некоректний формат запиту"));
        mvc.perform(get("/api/cars/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/cars?year=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.year").exists());
        mvc.perform(get("/api/cars/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/api/no-such-endpoint").header("Authorization", bearer(clientToken)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/health")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/cars/1").accept(MediaType.APPLICATION_XML)).andExpect(status().isNotAcceptable());
    }

    @Test
    void secondPurchaseOfTheSameCarIsConflictAndCompletionSellsIt() throws Exception {
        String list = mvc.perform(get("/api/cars?size=1")).andReturn().getResponse().getContentAsString();
        JsonNode car = json.readTree(list).get("content").get(0);
        assertThat(car.get("status").asText()).isEqualTo("AVAILABLE");
        long carId = car.get("id").asLong();
        String purchase = "{\"carId\":%d,\"paymentMethod\":\"CARD\",\"contactPhone\":\"+380501112233\"}".formatted(carId);

        String created = mvc.perform(post("/api/purchases").header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON).content(purchase))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long purchaseId = json.readTree(created).get("id").asLong();

        mvc.perform(post("/api/purchases").header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON).content(purchase))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/cars/" + carId)).andExpect(jsonPath("$.status").value("RESERVED"));

        for (String next : new String[] {"IN_PROGRESS", "COMPLETED"}) {
            mvc.perform(patch("/api/purchases/" + purchaseId + "/status").header("Authorization", bearer(managerToken))
                            .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"" + next + "\"}"))
                    .andExpect(status().isOk());
        }
        // SOLD cars disappear from the public catalogue.
        mvc.perform(get("/api/cars/" + carId)).andExpect(status().isNotFound());
    }
}
