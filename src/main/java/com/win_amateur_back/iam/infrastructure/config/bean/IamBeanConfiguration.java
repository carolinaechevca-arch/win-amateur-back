package com.win_amateur_back.iam.infrastructure.config.bean;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.win_amateur_back.iam.application.factory.AccountRegistrationFactory;
import com.win_amateur_back.iam.application.port.in.IAuthenticateAccountServicePort;
import com.win_amateur_back.iam.application.port.in.IRegisterAccountServicePort;
import com.win_amateur_back.iam.application.port.in.IManageSessionServicePort;
import com.win_amateur_back.iam.application.port.out.IAccountAuthenticationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IAccountRegistrationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IPasswordHasherPort;
import com.win_amateur_back.iam.application.port.out.IRegistrationActivationNotifier;
import com.win_amateur_back.iam.application.port.out.ISessionPersistencePort;
import com.win_amateur_back.iam.application.port.out.ISessionTransactionPort;
import com.win_amateur_back.iam.application.port.out.ITokenProviderPort;
import com.win_amateur_back.iam.application.usecase.AuthenticateAccountUseCase;
import com.win_amateur_back.iam.application.usecase.RegisterAccountUseCase;
import com.win_amateur_back.iam.application.usecase.ManageSessionUseCase;
import com.win_amateur_back.iam.domain.service.IdentityDocumentPolicyService;
import com.win_amateur_back.iam.domain.service.PasswordPolicyService;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.AccountRegistrationMapper;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.AuthenticationMapper;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.DocumentTypeMapper;
import com.win_amateur_back.iam.infrastructure.out.persistence.mapper.IamPersistenceMapper;
import com.win_amateur_back.iam.infrastructure.out.persistence.adapter.SpringSessionTransactionAdapter;
import com.win_amateur_back.iam.infrastructure.out.security.adapter.BCryptPasswordHasherAdapter;
import com.win_amateur_back.iam.infrastructure.out.security.adapter.JwtTokenProviderAdapter;
import com.win_amateur_back.iam.infrastructure.util.IamProperties;

import io.vavr.control.Option;

@Configuration(proxyBeanMethods = false)
public class IamBeanConfiguration {

	@Bean
	PasswordPolicyService passwordPolicyService(
			@Value(IamProperties.PASSWORD_MINIMUM_LENGTH) Integer minimumLength,
			@Value(IamProperties.PASSWORD_MAXIMUM_LENGTH) Integer maximumLength) {
		return PasswordPolicyService.withLimits(minimumLength, maximumLength);
	}

	@Bean
	IdentityDocumentPolicyService identityDocumentPolicyService(
			@Value(IamProperties.SUPPORTED_DOCUMENT_TYPES) Set<String> supportedDocumentTypes) {
		Set<String> normalizedDocumentTypes = supportedDocumentTypes.stream()
				.map(String::strip)
				.map(value -> value.toUpperCase(Locale.ROOT))
				.collect(Collectors.toUnmodifiableSet());

		return new IdentityDocumentPolicyService(normalizedDocumentTypes);
	}

	@Bean
	PasswordEncoder passwordEncoder(
			@Value(IamProperties.BCRYPT_STRENGTH) Integer bcryptStrength) {
		return new BCryptPasswordEncoder(bcryptStrength);
	}

	@Bean
	IPasswordHasherPort passwordHasherPort(PasswordEncoder passwordEncoder) {
		return new BCryptPasswordHasherAdapter(passwordEncoder);
	}

	@Bean
	AccountRegistrationFactory accountRegistrationFactory(IPasswordHasherPort passwordHasherPort) {
		return new AccountRegistrationFactory(Clock.systemDefaultZone(), passwordHasherPort);
	}

	@Bean
	IRegisterAccountServicePort registerAccountServicePort(
			IAccountRegistrationPersistencePort accountRegistrationPersistencePort,
			AccountRegistrationFactory registrationFactory,
			IdentityDocumentPolicyService identityDocumentPolicyService,
			PasswordPolicyService passwordPolicyService,
			ObjectProvider<IRegistrationActivationNotifier> activationNotifier) {
		return new RegisterAccountUseCase(
				accountRegistrationPersistencePort,
				registrationFactory,
				identityDocumentPolicyService,
				passwordPolicyService,
				Option.of(activationNotifier.getIfAvailable()));
	}

	@Bean
	ITokenProviderPort tokenProviderPort(
			@Value(IamProperties.TOKEN_SIGNING_SECRET) String signingSecret,
			@Value(IamProperties.TOKEN_ISSUER) String issuer,
			@Value(IamProperties.ACCESS_TOKEN_VALIDITY) Long accessTokenValiditySeconds,
			@Value(IamProperties.REFRESH_TOKEN_VALIDITY) Long refreshTokenValiditySeconds) {
		return new JwtTokenProviderAdapter(
				signingSecret,
				issuer,
				Duration.ofSeconds(accessTokenValiditySeconds),
				Duration.ofSeconds(refreshTokenValiditySeconds));
	}

	@Bean
	IAuthenticateAccountServicePort authenticateAccountServicePort(
			IAccountAuthenticationPersistencePort persistencePort,
			IPasswordHasherPort passwordHasherPort,
			ITokenProviderPort tokenProviderPort,
			@Value(IamProperties.MAXIMUM_FAILED_ATTEMPTS) Integer maximumFailedAttempts,
			@Value(IamProperties.LOCK_DURATION) Long lockDurationSeconds,
			@Value(IamProperties.FAILED_ATTEMPT_RESET) Long failedAttemptResetSeconds) {
		return new AuthenticateAccountUseCase(
				persistencePort,
				passwordHasherPort,
				tokenProviderPort,
				maximumFailedAttempts,
				Duration.ofSeconds(lockDurationSeconds),
				Duration.ofSeconds(failedAttemptResetSeconds));
	}

	@Bean
	ISessionTransactionPort sessionTransactionPort(PlatformTransactionManager transactionManager) {
		return new SpringSessionTransactionAdapter(new TransactionTemplate(transactionManager));
	}

	@Bean
	IManageSessionServicePort manageSessionServicePort(
			ISessionPersistencePort persistence, ISessionTransactionPort transaction, ITokenProviderPort tokens) {
		return new ManageSessionUseCase(persistence, transaction, tokens, Clock.systemDefaultZone());
	}

	@Bean
	AccountRegistrationMapper accountRegistrationMapper() {
		return new AccountRegistrationMapper();
	}

	@Bean
	DocumentTypeMapper documentTypeMapper() {
		return new DocumentTypeMapper();
	}

	@Bean
	AuthenticationMapper authenticationMapper() {
		return new AuthenticationMapper();
	}

	@Bean
	IamPersistenceMapper iamPersistenceMapper() {
		return new IamPersistenceMapper();
	}
}
