package com.win_amateur_back.iam.infrastructure.config.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import org.junit.jupiter.api.Test;

import com.win_amateur_back.iam.application.port.out.IAccountAuthenticationPersistencePort;
import com.win_amateur_back.iam.application.port.in.IManageSessionServicePort;
import com.win_amateur_back.iam.domain.model.SessionTokenIdentity;
import com.win_amateur_back.iam.application.port.out.IAccountRegistrationPersistencePort;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.infrastructure.out.security.adapter.JwtTokenProviderAdapter;
import com.win_amateur_back.iam.testsupport.IamTestData;

import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(properties = {
		"win-amateur.iam.token.signing-secret=win-amateur-test-signing-key-for-http-tests-only",
		"win-amateur.iam.token.issuer=win-amateur-http-tests",
		"win-amateur.iam.password.bcrypt-strength=4",
		"win-amateur.cors.allowed-origin-patterns=http://localhost:5173"
})
@AutoConfigureMockMvc
@Import(SecurityConfigurationTests.ProtectedApi.class)
@MockitoBean(types = {IAccountAuthenticationPersistencePort.class, IAccountRegistrationPersistencePort.class,
		IManageSessionServicePort.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SecurityConfigurationTests {

	private static final String SIGNING_SECRET = "win-amateur-test-signing-key-for-http-tests-only";
	private static final String ISSUER = "win-amateur-http-tests";
	private static final String EMAIL = "player@example.com";
	private static final String PASSWORD = "TestPassword1!";
	private static final UUID PERSON_ID = UUID.randomUUID();
	private static final UUID ACCOUNT_ID = UUID.randomUUID();
	private static final Short NO_FAILED_ATTEMPTS = 0;
	private static final String PROTECTED_PATH = "/api/v1/test/protected";
	private static final String RESTRICTED_PATH = "/api/v1/test/restricted";
	private static final String FRONTEND_ORIGIN = "http://localhost:5173";

	private final MockMvc mockMvc;
	private final JsonMapper jsonMapper;
	private final PasswordEncoder passwordEncoder;
	private final IAccountAuthenticationPersistencePort authenticationPersistence;
	private final IAccountRegistrationPersistencePort registrationPersistence;
	private final IManageSessionServicePort sessions;

	@Test
	void loginPassesThroughTheControllerAndItsAccessTokenAuthenticatesLaterRequests() throws Exception {
		when(sessions.isActive(any())).thenReturn(true);
		when(authenticationPersistence.findByEmail(EMAIL)).thenReturn(Option.some(IamTestData.authenticationData(
				PERSON_ID, ACCOUNT_ID, EMAIL, AccountStatus.ACTIVE, passwordEncoder.encode(PASSWORD),
				NO_FAILED_ATTEMPTS)));

		MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
				.header(HttpHeaders.AUTHORIZATION, "Bearer stale-token")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"player@example.com","password":"TestPassword1!","deviceId":"test-device"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.userAccountId").value(ACCOUNT_ID.toString()))
				.andReturn();

		verify(authenticationPersistence).recordSuccessfulAuthentication(any());
		String accessToken = jsonMapper.readTree(login.getResponse().getContentAsString()).path("accessToken").asString();
		MvcResult protectedRequest = mockMvc.perform(get(PROTECTED_PATH)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
				.andExpect(status().isOk())
				.andExpect(content().string(ACCOUNT_ID.toString()))
				.andReturn();

		assertThat(login.getRequest().getSession(false)).isNull();
		assertThat(protectedRequest.getRequest().getSession(false)).isNull();
	}

	@Test
	void requiresAnAccessTokenForProtectedRoutes() throws Exception {
		mockMvc.perform(get(PROTECTED_PATH))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")))
				.andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
	}

	@Test
	void rejectsExpiredTokensWrongIssuersAndInvalidSignatures() throws Exception {
		LocalDateTime now = LocalDateTime.now();
		assertUnauthorized(token(SIGNING_SECRET, ISSUER, now.minusHours(1)));
		assertUnauthorized(token(SIGNING_SECRET, "other-issuer", now));
		assertUnauthorized(token("untrusted-test-signing-key-for-http-tests-only", ISSUER, now));
	}

	@Test
	void repliesWithForbiddenWhenTheAuthenticatedAccountLacksPermission() throws Exception {
		when(sessions.isActive(any())).thenReturn(true);
		mockMvc.perform(get(RESTRICTED_PATH)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token(SIGNING_SECRET, ISSUER, LocalDateTime.now())))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
	}

	@Test
	void allowsTheConfiguredFrontendToSendBearerTokens() throws Exception {
		mockMvc.perform(options(PROTECTED_PATH)
				.header(HttpHeaders.ORIGIN, FRONTEND_ORIGIN)
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, HttpHeaders.AUTHORIZATION))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONTEND_ORIGIN))
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, HttpHeaders.AUTHORIZATION));
	}

	@Test
	void buildsTheRegistrationCommandAndResponseFromThePublicRequest() throws Exception {
		mockMvc.perform(post("/api/v1/accounts")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName":"Ana","firstSurname":"Ruiz","documentType":"cc","documentNumber":"00123456",
						 "email":"ANA@example.com","username":"ana","password":"TestPassword1!"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("ana@example.com"))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.userAccountId").isNotEmpty());

		verify(registrationPersistence).existsActiveByDocument("CC", "00123456");
		verify(registrationPersistence).save(any());
	}

	@Test
	void returnsTheDocumentTypeCatalogWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/api/v1/catalog/document-types"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].code").value("CC"))
				.andExpect(jsonPath("$[0].name").value("Cédula de ciudadanía"));
	}

	private void assertUnauthorized(String token) throws Exception {
		mockMvc.perform(get(PROTECTED_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
	}

	private String token(String secret, String issuer, LocalDateTime issuedAt) {
		JwtTokenProviderAdapter provider = new JwtTokenProviderAdapter(secret, issuer, Duration.ofMinutes(15), Duration.ofDays(1));
		SessionTokenIdentity identity = SessionTokenIdentity.builder().sessionId(UUID.randomUUID())
				.personId(PERSON_ID).userAccountId(ACCOUNT_ID).email(EMAIL).build();
		return provider.issue(identity, issuedAt).accessToken();
	}

	@TestComponent
	@RestController
	static class ProtectedApi {
		@GetMapping(PROTECTED_PATH)
		String principal(Principal principal) {
			return principal.getName();
		}

		@PreAuthorize("hasAuthority('test:restricted')")
		@GetMapping(RESTRICTED_PATH)
		String restricted() {
			return "restricted";
		}
	}
}
