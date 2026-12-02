package com.win_amateur_back.iam.domain.service;

import java.util.function.Predicate;

import com.win_amateur_back.iam.domain.exception.PasswordPolicyViolationException;
import com.win_amateur_back.iam.domain.util.DomainMessages;

import io.vavr.collection.List;
import io.vavr.control.Either;
import io.vavr.control.Option;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class PasswordPolicyService {

	private final List<PasswordRule> rules;

	public static PasswordPolicyService withLimits(Integer minimumLength, Integer maximumLength) {
		List<PasswordRule> rules = List.of(
				new PasswordRule(
						password -> password.length() >= minimumLength,
						DomainMessages.PASSWORD_MINIMUM_LENGTH.formatted(minimumLength)),
				new PasswordRule(
						password -> password.length() <= maximumLength,
						DomainMessages.PASSWORD_MAXIMUM_LENGTH.formatted(maximumLength)),
				new PasswordRule(
						password -> password.chars().anyMatch(Character::isUpperCase),
						DomainMessages.PASSWORD_UPPERCASE_REQUIRED),
				new PasswordRule(
						password -> password.chars().anyMatch(Character::isLowerCase),
						DomainMessages.PASSWORD_LOWERCASE_REQUIRED),
				new PasswordRule(
						password -> password.chars().anyMatch(Character::isDigit),
						DomainMessages.PASSWORD_NUMBER_REQUIRED),
				new PasswordRule(
						password -> password.chars().anyMatch(character -> !Character.isLetterOrDigit(character)),
						DomainMessages.PASSWORD_SPECIAL_CHARACTER_REQUIRED));
		return new PasswordPolicyService(rules);
	}

	public Either<RuntimeException, Boolean> validate(String rawPassword) {
		return Option.of(rawPassword)
				.<RuntimeException>toEither(() -> new PasswordPolicyViolationException(DomainMessages.PASSWORD_REQUIRED))
				.flatMap(password -> rules.find(rule -> !rule.isSatisfiedBy(password))
						.map(PasswordRule::message)
						.fold(() -> Either.right(Boolean.TRUE),
								message -> Either.left(new PasswordPolicyViolationException(message))));
	}

	private record PasswordRule(Predicate<String> predicate, String message) {

		Boolean isSatisfiedBy(String password) {
			return predicate.test(password);
		}
	}
}
