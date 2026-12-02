package com.win_amateur_back.iam.domain.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DomainMessages {

	public static final String DOCUMENT_ALREADY_EXISTS = "An active person already exists with the supplied identity document";
	public static final String EMAIL_ALREADY_EXISTS = "The supplied email is already registered";
	public static final String ACCOUNT_DISABLED = "The account is not enabled for authentication";
	public static final String INVALID_CREDENTIALS = "Invalid email or password";
	public static final String ACCOUNT_LOCKED = "The account is temporarily locked";
	public static final String UNSUPPORTED_DOCUMENT_TYPE = "Unsupported identity document type: %s";
	public static final String PASSWORD_MINIMUM_LENGTH = "Password must contain at least %s characters";
	public static final String PASSWORD_MAXIMUM_LENGTH = "Password must contain at most %s characters";
	public static final String PASSWORD_UPPERCASE_REQUIRED = "Password must contain an uppercase letter";
	public static final String PASSWORD_LOWERCASE_REQUIRED = "Password must contain a lowercase letter";
	public static final String PASSWORD_NUMBER_REQUIRED = "Password must contain a number";
	public static final String PASSWORD_SPECIAL_CHARACTER_REQUIRED = "Password must contain a special character";
	public static final String PASSWORD_REQUIRED = "Password is required";
}
