package tn.projet.spring;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end API tests against an in-memory H2 database (see src/test/resources/application.properties). */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    // ---------- authentication ----------

    @Test
    void signup_always_creates_a_USER_and_never_returns_the_password() throws Exception {
        mvc.perform(post("/api/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "email", "hacker@test.com", "nom", "H", "prenom", "K",
                                "password", "Password123", "role", "ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void signup_rejects_invalid_data() throws Exception {
        mvc.perform(post("/api/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", "not-an-email", "nom", "", "prenom", "P", "password", "123"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void login_with_wrong_password_returns_401() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", "admin@test.com", "password", "wrong-password"))))
                .andExpect(status().isUnauthorized());
    }

    // ---------- authorization ----------

    @Test
    void only_admins_can_create_fields() throws Exception {
        String terrain = json.writeValueAsString(Map.of("name", "Stade A", "location", "Tunis", "capacity", 22, "type", "Football"));

        mvc.perform(post("/api/terrains").contentType(MediaType.APPLICATION_JSON).content(terrain))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/terrains").header("Authorization", bearer(userToken("user@test.com")))
                        .contentType(MediaType.APPLICATION_JSON).content(terrain))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/terrains").header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON).content(terrain))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Stade A"));
    }

    // ---------- bookings ----------

    @Test
    void overlapping_booking_is_rejected_with_409() throws Exception {
        long terrainId = createTerrain("Stade B", 10);
        String user = userToken("player@test.com");
        LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS);

        book(user, terrainId, start, start.plusHours(2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.reservation.reservedBy").value("player@test.com"));

        book(user, terrainId, start.plusHours(1), start.plusHours(3))
                .andExpect(status().isConflict());

        // Back-to-back slot (starts exactly when the first one ends) is allowed.
        book(user, terrainId, start.plusHours(2), start.plusHours(3))
                .andExpect(status().isCreated());
    }

    @Test
    void booking_with_end_before_start_is_rejected() throws Exception {
        long terrainId = createTerrain("Stade C", 10);
        LocalDateTime start = LocalDateTime.now().plusDays(2).truncatedTo(ChronoUnit.HOURS);

        book(userToken("p2@test.com"), terrainId, start, start.minusHours(1))
                .andExpect(status().isBadRequest());
    }

    @Test
    void a_user_cannot_cancel_someone_elses_booking() throws Exception {
        long terrainId = createTerrain("Stade D", 10);
        LocalDateTime start = LocalDateTime.now().plusDays(3).truncatedTo(ChronoUnit.HOURS);
        String body = book(userToken("owner@test.com"), terrainId, start, start.plusHours(1))
                .andReturn().getResponse().getContentAsString();
        long reservationId = json.readTree(body).path("reservation").path("id").asLong();

        mvc.perform(delete("/reservations/terrains/" + reservationId).header("Authorization", bearer(userToken("other@test.com"))))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/reservations/terrains/" + reservationId).header("Authorization", bearer(adminToken())))
                .andExpect(status().isNoContent());
    }

    // ---------- IoT ----------

    @Test
    void sensor_endpoint_requires_the_device_key_and_keeps_the_capacity() throws Exception {
        long terrainId = createTerrain("Stade E", 20);

        mvc.perform(post("/api/terrains/updateSensorData/" + terrainId)
                        .param("terrain_count", "5").param("soilMoisture", "40").param("gym_count", "0"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/terrains/updateSensorData/" + terrainId).header("X-Device-Key", "test-device-key")
                        .param("terrain_count", "5").param("soilMoisture", "40").param("gym_count", "0"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/terrains/" + terrainId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(20))
                .andExpect(jsonPath("$.terrain_count").value(5))
                .andExpect(jsonPath("$.soil_moisture").value(40));
    }

    // ---------- helpers ----------

    private ResultActions book(String token, long terrainId, LocalDateTime start, LocalDateTime end) throws Exception {
        return mvc.perform(post("/reservations/reserve/terrain").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of(
                        "terrain", Map.of("id", terrainId),
                        "startDate", start.toString(),
                        "endDate", end.toString()))));
    }

    private long createTerrain(String name, int capacity) throws Exception {
        String body = mvc.perform(post("/api/terrains").header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", name, "location", "Tunis", "capacity", capacity, "type", "Football"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).path("id").asLong();
    }

    private String adminToken() throws Exception {
        return login("admin@test.com", "AdminPass123");
    }

    private String userToken(String email) throws Exception {
        mvc.perform(post("/api/signup").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", email, "nom", "N", "prenom", "P", "password", "Password123"))));
        return login(email, "Password123");
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(body);
        return node.path("token").asText();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
