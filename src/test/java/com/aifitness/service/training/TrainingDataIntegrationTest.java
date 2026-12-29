package com.aifitness.service.training;

import com.aifitness.service.dto.auth.LoginResponse;
import com.aifitness.service.dto.auth.RegisterResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TrainingDataIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Test
    void createAndListWorkout() throws Exception {
        String token = registerAndLogin();
        LocalDate date = LocalDate.now();

        long workoutId = createSampleWorkout(token, date);

        mockMvc.perform(get("/internal/workouts")
                        .header("Authorization", "Bearer " + token)
                        .param("from", date.toString())
                        .param("to", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(workoutId))
                .andExpect(jsonPath("$[0].entries", hasSize(1)));
    }

    @Test
    void userBCannotReadOrDeleteUserAWorkout() throws Exception {
        String tokenA = registerAndLogin();
        String tokenB = registerAndLogin();
        LocalDate date = LocalDate.now();

        long workoutId = createSampleWorkout(tokenA, date);

        // B's own range listing must not contain A's workout.
        mockMvc.perform(get("/internal/workouts")
                        .header("Authorization", "Bearer " + tokenB)
                        .param("from", date.toString())
                        .param("to", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // B deleting A's workout id returns 404, not 403.
        mockMvc.perform(delete("/internal/workouts/" + workoutId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        String expiredToken = Jwts.builder()
                .setSubject("1")
                .setIssuedAt(Date.from(now.minus(2, ChronoUnit.DAYS)))
                .setExpiration(Date.from(now.minus(1, ChronoUnit.DAYS)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        mockMvc.perform(get("/internal/workouts")
                        .header("Authorization", "Bearer " + expiredToken)
                        .param("from", LocalDate.now().toString())
                        .param("to", LocalDate.now().toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingTokenIsRejected() throws Exception {
        mockMvc.perform(get("/internal/workouts")
                        .param("from", LocalDate.now().toString())
                        .param("to", LocalDate.now().toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void savingEachDietPreferenceValueAndReadingItBack() throws Exception {
        String token = registerAndLogin();

        for (String dietPreference : new String[] {"VEG", "EGG", "NONVEG"}) {
            mockMvc.perform(put("/internal/profile")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(profileBody(dietPreference)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dietPreference").value(dietPreference));

            mockMvc.perform(get("/internal/profile")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dietPreference").value(dietPreference));
        }
    }

    @Test
    void putProfileWithoutDietPreferenceDefaultsToVeg() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(put("/internal/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileBody((String) null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dietPreference").value("VEG"));

        mockMvc.perform(get("/internal/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dietPreference").value("VEG"));
    }

    @Test
    void putProfileWithInvalidDietPreferenceReturns400() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(put("/internal/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileBody("VEGAN")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void savingAndReadingBackTrainingPreferences() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(put("/internal/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileBody(Map.of(
                                "experienceLevel", "ADVANCED",
                                "trainingPlace", "HOME",
                                "sessionMinutes", 90,
                                "avoidAreas", java.util.List.of("SHOULDER", "KNEE")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.experienceLevel").value("ADVANCED"))
                .andExpect(jsonPath("$.trainingPlace").value("HOME"))
                .andExpect(jsonPath("$.sessionMinutes").value(90))
                .andExpect(jsonPath("$.avoidAreas", hasSize(2)))
                .andExpect(jsonPath("$.avoidAreas[0]").value("SHOULDER"))
                .andExpect(jsonPath("$.avoidAreas[1]").value("KNEE"));

        mockMvc.perform(get("/internal/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.experienceLevel").value("ADVANCED"))
                .andExpect(jsonPath("$.trainingPlace").value("HOME"))
                .andExpect(jsonPath("$.sessionMinutes").value(90))
                .andExpect(jsonPath("$.avoidAreas", hasSize(2)));
    }

    @Test
    void putProfileWithoutTrainingPreferencesStoresDefaults() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(put("/internal/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileBody(Map.of())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.experienceLevel").value("BEGINNER"))
                .andExpect(jsonPath("$.trainingPlace").value("GYM"))
                .andExpect(jsonPath("$.sessionMinutes").value(45))
                .andExpect(jsonPath("$.avoidAreas", hasSize(0)));

        mockMvc.perform(get("/internal/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.experienceLevel").value("BEGINNER"))
                .andExpect(jsonPath("$.trainingPlace").value("GYM"))
                .andExpect(jsonPath("$.sessionMinutes").value(45))
                .andExpect(jsonPath("$.avoidAreas", hasSize(0)));
    }

    @Test
    void sessionMinutesOutOfRangeReturns400() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(put("/internal/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileBody(Map.of("sessionMinutes", 10))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/internal/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileBody(Map.of("sessionMinutes", 200))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownAvoidAreaReturns400() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(put("/internal/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileBody(Map.of("avoidAreas", java.util.List.of("ELBOW")))))
                .andExpect(status().isBadRequest());
    }

    private String profileBody(String dietPreference) throws Exception {
        Map<String, Object> overrides = dietPreference == null ? Map.of() : Map.of("dietPreference", dietPreference);
        return profileBody(overrides);
    }

    private String profileBody(Map<String, Object> overrides) throws Exception {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("heightCm", 175.5);
        body.put("weightKg", 70.0);
        body.put("age", 28);
        body.put("sex", "MALE");
        body.put("activity", "MODERATE");
        body.put("goal", "MAINTAIN");
        body.put("weeklyWorkoutGoal", 4);
        body.putAll(overrides);
        return objectMapper.writeValueAsString(body);
    }

    @Test
    void upsertingBodyWeightTwiceOnSameDateKeepsOneRow() throws Exception {
        String token = registerAndLogin();
        LocalDate date = LocalDate.now();

        mockMvc.perform(put("/internal/body-weights")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("date", date.toString(), "weightKg", 70.0))))
                .andExpect(status().isOk());

        mockMvc.perform(put("/internal/body-weights")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("date", date.toString(), "weightKg", 71.5))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/internal/body-weights")
                        .header("Authorization", "Bearer " + token)
                        .param("from", date.toString())
                        .param("to", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].weightKg").value(71.5));
    }

    @Test
    void cascadeDeleteRemovesEntriesAndSets() throws Exception {
        String token = registerAndLogin();
        LocalDate date = LocalDate.now();
        long workoutId = createSampleWorkout(token, date);

        Long entryId = ((Number) entityManager
                .createNativeQuery("SELECT id FROM workout_entry WHERE workout_id = :wid")
                .setParameter("wid", workoutId)
                .getSingleResult()).longValue();

        long setCountBefore = ((Number) entityManager
                .createNativeQuery("SELECT COUNT(*) FROM workout_set WHERE entry_id = :eid")
                .setParameter("eid", entryId)
                .getSingleResult()).longValue();
        assertThat(setCountBefore).isEqualTo(1);

        mockMvc.perform(delete("/internal/workouts/" + workoutId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        entityManager.clear();

        long entryCountAfter = ((Number) entityManager
                .createNativeQuery("SELECT COUNT(*) FROM workout_entry WHERE workout_id = :wid")
                .setParameter("wid", workoutId)
                .getSingleResult()).longValue();
        long setCountAfter = ((Number) entityManager
                .createNativeQuery("SELECT COUNT(*) FROM workout_set WHERE entry_id = :eid")
                .setParameter("eid", entryId)
                .getSingleResult()).longValue();

        assertThat(entryCountAfter).isZero();
        assertThat(setCountAfter).isZero();
    }

    @Test
    void invalidSetReturns400() throws Exception {
        String token = registerAndLogin();
        String body = """
                {
                  "date": "%s",
                  "entries": [
                    {
                      "exerciseName": "Bench Press",
                      "muscleGroup": "CHEST",
                      "kind": "STRENGTH",
                      "sets": [{"reps": 999, "weightKg": 60}]
                    }
                  ]
                }
                """.formatted(LocalDate.now());

        mockMvc.perform(post("/internal/workouts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    private long createSampleWorkout(String token, LocalDate date) throws Exception {
        String body = """
                {
                  "date": "%s",
                  "title": "Push day",
                  "durationMinutes": 45,
                  "rpe": 7,
                  "notes": "Felt good",
                  "entries": [
                    {
                      "exerciseName": "Bench Press",
                      "muscleGroup": "CHEST",
                      "kind": "STRENGTH",
                      "sets": [{"reps": 8, "weightKg": 60}]
                    }
                  ]
                }
                """.formatted(date);

        String response = mockMvc.perform(post("/internal/workouts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return ((Number) objectMapper.readTree(response).get("id").numberValue()).longValue();
    }

    private String registerAndLogin() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@example.com";
        String registerBody = objectMapper.writeValueAsString(Map.of(
                "username", "Test User",
                "email", email,
                "phone", "1234567890",
                "password", "Password123"));

        String registerResponse = mockMvc.perform(post("/internal/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        objectMapper.readValue(registerResponse, RegisterResponse.class);

        String loginBody = objectMapper.writeValueAsString(Map.of("email", email, "password", "Password123"));
        String loginResponse = mockMvc.perform(post("/internal/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        LoginResponse login = objectMapper.readValue(loginResponse, LoginResponse.class);
        return login.token();
    }
}





