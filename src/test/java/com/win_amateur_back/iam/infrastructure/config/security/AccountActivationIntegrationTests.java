package com.win_amateur_back.iam.infrastructure.config.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.win_amateur_back.iam.application.port.out.IActivationMailPort;
import com.win_amateur_back.iam.infrastructure.util.HttpConstants;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

@EnabledIfEnvironmentVariable(named = "WIN_AMATEUR_ACTIVATION_IT", matches = "true")
@EnabledIfEnvironmentVariable(named = "SPRING_DATASOURCE_URL",
        matches = "jdbc:postgresql://(?:localhost|127\\.0\\.0\\.1):[0-9]+/win_amateur_activation_it")
@SpringBootTest(properties = {
        "win-amateur.iam.activation.enabled=true",
        "win-amateur.iam.activation.hmac-secret=activation-integration-test-key-do-not-reuse",
        "win-amateur.iam.token.signing-secret=jwt-integration-test-key-do-not-reuse",
        "win-amateur.iam.password.bcrypt-strength=4"
})
@AutoConfigureMockMvc
@MockitoBean(types = IActivationMailPort.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class AccountActivationIntegrationTests {
    private static final String EMAIL = "activation-it@example.com";
    private static final String PASSWORD = "IntegrationPassword1!";

    private final MockMvc mvc;
    private final JsonMapper jsonMapper;
    private final IActivationMailPort mail;
    private final JdbcTemplate jdbc;

    @Test
    void registersSendsValidatesAndActivatesOnlyOnce() throws Exception {
        mvc.perform(request(HttpConstants.ACCOUNTS_PATH, Map.of(
                "firstName", "Ana", "firstSurname", "Prueba", "documentType", "CC",
                "documentNumber", "00456789", "email", EMAIL, "username", "activation-it", "password", PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        verify(mail).sendCode(eq(EMAIL), codeCaptor.capture());
        String code = codeCaptor.getValue();
        assertThat(code).matches("[0-9]{6}");

        mvc.perform(request(HttpConstants.LOGIN_PATH, Map.of("email", EMAIL, "password", PASSWORD)))
                .andExpect(status().isForbidden());
        mvc.perform(request(HttpConstants.ACTIVATIONS_PATH, Map.of("email", EMAIL)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.status").value("ACTIVATION_EMAIL_REQUESTED"));
        mvc.perform(request(HttpConstants.ACTIVATIONS_PATH, Map.of("email", "unknown-activation@example.com")))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.status").value("ACTIVATION_EMAIL_REQUESTED"));
        verify(mail, times(1)).sendCode(anyString(), anyString());

        String incorrect = code.equals("000000") ? "000001" : "000000";
        mvc.perform(request(HttpConstants.ACTIVATION_CONFIRM_PATH, Map.of("email", EMAIL, "code", incorrect)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ACTIVATION_CODE"));

        String fingerprint = jdbc.queryForObject("select token_hash from iam.activation_tokens", String.class);
        assertThat(fingerprint).matches("[0-9a-f]{64}").isNotEqualTo(code);
        assertThat(jdbc.queryForObject("select failed_attempts from iam.user_credentials", Integer.class))
                .isEqualTo(1);

        mvc.perform(request(HttpConstants.ACTIVATION_CONFIRM_PATH, Map.of("email", EMAIL, "code", code)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACCOUNT_ACTIVATED"));
        mvc.perform(request(HttpConstants.ACTIVATION_CONFIRM_PATH, Map.of("email", EMAIL, "code", code)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ACTIVATION_CODE"));
        mvc.perform(request(HttpConstants.LOGIN_PATH, Map.of("email", EMAIL, "password", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString());

        assertThat(jdbc.queryForObject("select count(*) from iam.persons where email_verified_at is not null", Long.class))
                .isEqualTo(1L);
        assertThat(jdbc.queryForObject("select count(*) from iam.activation_tokens where consumed_at is not null", Long.class))
                .isEqualTo(1L);
    }

    private MockHttpServletRequestBuilder request(String path, Map<String, String> body) {
        return post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(body));
    }
}
