package com.win_amateur_back.iam.infrastructure.config.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.win_amateur_back.iam.infrastructure.util.HttpConstants;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@EnabledIfEnvironmentVariable(named = "WIN_AMATEUR_SESSION_IT", matches = "true")
@EnabledIfEnvironmentVariable(named = "SPRING_DATASOURCE_URL",
        matches = "jdbc:postgresql://(?:localhost|127\\.0\\.0\\.1):[0-9]+/win_amateur_session_it")
@SpringBootTest(properties = {
        "win-amateur.iam.token.signing-secret=win-amateur-session-integration-only",
        "win-amateur.iam.password.bcrypt-strength=4"
})
@AutoConfigureMockMvc
@Import(SessionLifecycleIntegrationTests.ProtectedApi.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SessionLifecycleIntegrationTests {
    private static final String PROTECTED_PATH = "/api/v1/test/session";
    private static final String PASSWORD = "SessionPassword1!";
    private static final String ACCESS_TOKEN = "accessToken";
    private static final String REFRESH_TOKEN = "refreshToken";
    private static final String SESSION_ID = "sessionId";

    private final MockMvc mvc;
    private final JsonMapper json;
    private final JdbcTemplate jdbc;

    @Test
    void refreshRotatesWithinSameSessionAndLogoutRevokesOnlyThatSession() throws Exception {
        String email = registerActiveAccount("10001001");
        JsonNode login = login(email);
        String sessionId = login.path(SESSION_ID).asString();
        String originalRefresh = login.path(REFRESH_TOKEN).asString();
        String originalHash = hash(sessionId);
        LocalDateTime expiration = expiresAt(sessionId);

        JsonNode renewed = read(mvc.perform(request(HttpConstants.REFRESH_PATH, Map.of(REFRESH_TOKEN, originalRefresh))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer stale-access-token"))
                .andExpect(status().isOk()).andReturn()).path("data");
        String access = renewed.path(ACCESS_TOKEN).asString();
        String refresh = renewed.path(REFRESH_TOKEN).asString();

        assertThat(renewed.path(SESSION_ID).asString()).isEqualTo(sessionId);
        assertThat(refresh).isNotEqualTo(originalRefresh);
        assertThat(access).isNotEqualTo(login.path(ACCESS_TOKEN).asString());
        assertThat(hash(sessionId)).hasSize(64).isNotEqualTo(originalHash).isNotEqualTo(refresh);
        assertThat(expiresAt(sessionId)).isEqualTo(expiration);
        protectedRequest(access).andExpect(status().isOk());

        JsonNode otherSession = login(email);
        logout(access).andExpect(status().isNoContent());
        LocalDateTime firstRevocation = revokedAt(sessionId);
        assertThat(firstRevocation).isNotNull();
        logout(access).andExpect(status().isNoContent());
        assertThat(revokedAt(sessionId)).isEqualTo(firstRevocation);

        protectedRequest(access).andExpect(status().isUnauthorized());
        protectedRequest(login.path(ACCESS_TOKEN).asString()).andExpect(status().isUnauthorized());
        refresh(refresh).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"));
        protectedRequest(otherSession.path(ACCESS_TOKEN).asString()).andExpect(status().isOk());
        refresh(otherSession.path(REFRESH_TOKEN).asString()).andExpect(status().isOk());
        mvc.perform(post(HttpConstants.LOGOUT_PATH)).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsForgedTokensAndRevokesWhenAnAuthenticPreviousRefreshIsReused() throws Exception {
        JsonNode login = login(registerActiveAccount("10001002"));
        String original = login.path(REFRESH_TOKEN).asString();
        String sessionId = login.path(SESSION_ID).asString();
        Integer startOfSignature = original.lastIndexOf('.') + 1;
        String replacement = original.charAt(startOfSignature) == 'A' ? "B" : "A";
        String tampered = original.substring(0, startOfSignature) + replacement + original.substring(startOfSignature + 1);

        refresh(tampered).andExpect(status().isUnauthorized());
        refresh(login.path(ACCESS_TOKEN).asString()).andExpect(status().isUnauthorized());
        protectedRequest(original).andExpect(status().isUnauthorized());
        assertThat(revokedAt(sessionId)).isNull();

        JsonNode renewed = read(refresh(original).andExpect(status().isOk()).andReturn()).path("data");
        refresh(original).andExpect(status().isUnauthorized());
        assertThat(revokedAt(sessionId)).isNotNull();
        protectedRequest(renewed.path(ACCESS_TOKEN).asString()).andExpect(status().isUnauthorized());
        refresh(renewed.path(REFRESH_TOKEN).asString()).andExpect(status().isUnauthorized());
    }

    @Test
    void concurrentRefreshRequestsCannotBothRotateTheToken() throws Exception {
        JsonNode login = login(registerActiveAccount("10001003"));
        String original = login.path(REFRESH_TOKEN).asString();
        CountDownLatch ready = new CountDownLatch(2);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Callable<Integer> attempt = () -> {
                ready.countDown();
                assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
                return refresh(original).andReturn().getResponse().getStatus();
            };
            Future<Integer> first = executor.submit(attempt);
            Future<Integer> second = executor.submit(attempt);
            assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 401);
        }
        assertThat(revokedAt(login.path(SESSION_ID).asString())).isNotNull();
    }

    @Test
    void anEarlierOpaqueRefreshCanUpgradeAnExistingSession() throws Exception {
        JsonNode login = login(registerActiveAccount("10001004"));
        String legacyRefresh = "A".repeat(43);
        String legacyHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(
                        legacyRefresh.getBytes(StandardCharsets.UTF_8)));
        String sessionId = login.path(SESSION_ID).asString();
        jdbc.update("update iam.sessions set refresh_token_hash = ? where session_id = ?", legacyHash,
                UUID.fromString(sessionId));

        JsonNode renewed = read(refresh(legacyRefresh).andExpect(status().isOk()).andReturn()).path("data");
        assertThat(renewed.path(SESSION_ID).asString()).isEqualTo(sessionId);
        refresh(legacyRefresh).andExpect(status().isUnauthorized());
        refresh(renewed.path(REFRESH_TOKEN).asString()).andExpect(status().isOk());
    }

    @Test
    void rejectsExpiredSessionsAndInactiveAccounts() throws Exception {
        JsonNode login = login(registerActiveAccount("10001005"));
        UUID sessionId = UUID.fromString(login.path(SESSION_ID).asString());
        jdbc.update("update iam.sessions set expires_at = ? where session_id = ?", LocalDateTime.now().minusMinutes(1),
                sessionId);
        refresh(login.path(REFRESH_TOKEN).asString()).andExpect(status().isUnauthorized());
        protectedRequest(login.path(ACCESS_TOKEN).asString()).andExpect(status().isUnauthorized());

        JsonNode inactive = login(registerActiveAccount("10001006"));
        jdbc.update("update iam.user_accounts set status = 'PENDING' where user_account_id = ?",
                UUID.fromString(inactive.path("userAccountId").asString()));
        refresh(inactive.path(REFRESH_TOKEN).asString()).andExpect(status().isUnauthorized());
    }

    private String registerActiveAccount(String document) throws Exception {
        String email = document + "@example.com";
        JsonNode account = read(mvc.perform(request(HttpConstants.ACCOUNTS_PATH, Map.of(
                "firstName", "Ana", "firstSurname", "Prueba", "documentType", "CC", "documentNumber", document,
                "email", email, "username", "session-" + document, "password", PASSWORD)))
                .andExpect(status().isCreated()).andReturn());
        jdbc.update("update iam.user_accounts set status = 'ACTIVE' where user_account_id = ?",
                UUID.fromString(account.path("userAccountId").asString()));
        return email;
    }

    private JsonNode login(String email) throws Exception {
        return read(mvc.perform(request(HttpConstants.LOGIN_PATH, Map.of("email", email, "password", PASSWORD)))
                .andExpect(status().isOk()).andReturn());
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mvc.perform(request(HttpConstants.REFRESH_PATH, Map.of(REFRESH_TOKEN, refreshToken)));
    }

    private ResultActions logout(String accessToken) throws Exception {
        return mvc.perform(post(HttpConstants.LOGOUT_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken));
    }

    private ResultActions protectedRequest(String accessToken) throws Exception {
        return mvc.perform(get(PROTECTED_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken));
    }

    private MockHttpServletRequestBuilder request(String path, Map<String, String> body) {
        return post(path).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
    }

    private JsonNode read(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }

    private String hash(String sessionId) {
        return jdbc.queryForObject("select refresh_token_hash from iam.sessions where session_id = ?",
                String.class, UUID.fromString(sessionId));
    }

    private LocalDateTime expiresAt(String sessionId) {
        return jdbc.queryForObject("select expires_at from iam.sessions where session_id = ?",
                LocalDateTime.class, UUID.fromString(sessionId));
    }

    private LocalDateTime revokedAt(String sessionId) {
        return jdbc.queryForObject("select revoked_at from iam.sessions where session_id = ?",
                LocalDateTime.class, UUID.fromString(sessionId));
    }

    @TestComponent
    @RestController
    static class ProtectedApi {
        @GetMapping(PROTECTED_PATH)
        String authorized() {
            return "authorized";
        }
    }
}
