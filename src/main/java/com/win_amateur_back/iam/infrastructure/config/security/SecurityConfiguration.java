package com.win_amateur_back.iam.infrastructure.config.security;

import static org.springframework.security.config.Customizer.withDefaults;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.win_amateur_back.iam.infrastructure.util.HttpConstants;
import com.win_amateur_back.iam.infrastructure.util.IamProperties;
import com.win_amateur_back.iam.infrastructure.util.JwtConstants;
import com.win_amateur_back.iam.infrastructure.util.ApiErrorConstants;
import com.win_amateur_back.iam.application.port.in.IManageSessionServicePort;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.SessionPrincipalMapper;

import io.vavr.control.Option;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

	private final SecurityErrorHandler securityErrorHandler;
	private final IManageSessionServicePort sessions;

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		PathPatternRequestMatcher.Builder routes = PathPatternRequestMatcher.withDefaults();
		RequestMatcher publicEndpoints = new OrRequestMatcher(
				routes.matcher(HttpMethod.POST, HttpConstants.LOGIN_PATH),
				routes.matcher(HttpMethod.POST, HttpConstants.ACTIVATIONS_PATH),
				routes.matcher(HttpMethod.POST, HttpConstants.ACTIVATION_CONFIRM_PATH),
				routes.matcher(HttpMethod.POST, HttpConstants.REFRESH_PATH),
				routes.matcher(HttpMethod.POST, HttpConstants.ACCOUNTS_PATH),
				routes.matcher(HttpMethod.GET, HttpConstants.DOCUMENT_TYPES_PATH),
				routes.matcher(HttpMethod.GET, HttpConstants.HEALTH_PATH));

		return http
				.csrf(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.cors(withDefaults())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						.requestMatchers(publicEndpoints).permitAll()
						.requestMatchers(HttpConstants.ACTUATOR_PATTERN).denyAll()
						.requestMatchers(HttpMethod.POST, HttpConstants.LOGOUT_PATH).authenticated()
						.anyRequest().access((authentication, context) -> authorizeSession(authentication.get())))
				.oauth2ResourceServer(resourceServer -> resourceServer
						.authenticationConverter(protectedBearerTokenConverter(publicEndpoints))
						.authenticationEntryPoint(securityErrorHandler)
						.jwt(withDefaults()))
				.exceptionHandling(errors -> errors
						.authenticationEntryPoint(securityErrorHandler)
						.accessDeniedHandler(securityErrorHandler))
				.build();
	}

	private AuthorizationDecision authorizeSession(Authentication authentication) {
		return Option.of(authentication)
				.filter(Authentication::isAuthenticated)
				.filter(JwtAuthenticationToken.class::isInstance)
				.map(JwtAuthenticationToken.class::cast)
				.map(JwtAuthenticationToken::getToken)
				.map(this::checkSession)
				.map(AuthorizationDecision::new)
				.getOrElse(() -> new AuthorizationDecision(false));
	}

	private Boolean checkSession(Jwt jwt) {
		return SessionPrincipalMapper.fromJwt(jwt)
				.filter(sessions::isActive)
				.map(session -> Boolean.TRUE)
				.getOrElseThrow(() -> new BadCredentialsException(ApiErrorConstants.AUTHENTICATION_REQUIRED_MESSAGE));
	}

	private AuthenticationConverter protectedBearerTokenConverter(RequestMatcher publicEndpoints) {
		BearerTokenAuthenticationConverter converter = new BearerTokenAuthenticationConverter();
		return request -> Option.of(request)
				.filter(incoming -> !publicEndpoints.matches(incoming))
				.map(converter::convert)
				.getOrNull();
	}

	@Bean
	JwtDecoder jwtDecoder(
			@Value(IamProperties.TOKEN_SIGNING_SECRET) String signingSecret,
			@Value(IamProperties.TOKEN_ISSUER) String issuer) {
		SecretKey key = new SecretKeySpec(signingSecret.getBytes(StandardCharsets.UTF_8), JwtConstants.HMAC_SHA_256);
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(List.of(
				new JwtIssuerValidator(issuer),
				new JwtClaimValidator<Instant>(JwtClaimNames.EXP, Objects::nonNull),
				new JwtClaimValidator<String>(JwtClaimNames.SUB, StringUtils::hasText),
				new JwtClaimValidator<String>(JwtConstants.SESSION_ID_CLAIM, StringUtils::hasText))));
		return decoder;
	}

	@Bean
	UrlBasedCorsConfigurationSource corsConfigurationSource(
			@Value(IamProperties.CORS_ALLOWED_ORIGIN_PATTERNS) List<String> allowedOriginPatterns) {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOriginPatterns(allowedOriginPatterns);
		configuration.setAllowedMethods(List.of(HttpMethod.GET.name(), HttpMethod.POST.name(), HttpMethod.PUT.name(),
				HttpMethod.PATCH.name(), HttpMethod.DELETE.name(), HttpMethod.OPTIONS.name()));
		configuration.setAllowedHeaders(List.of(HttpHeaders.ACCEPT, HttpHeaders.CONTENT_TYPE, HttpHeaders.AUTHORIZATION));
		configuration.setMaxAge(HttpConstants.CORS_MAX_AGE_SECONDS);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration(HttpConstants.API_PATTERN, configuration);
		return source;
	}
}
