package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiErrorConstants {

	public static final String DOCUMENT_ALREADY_EXISTS = "DOCUMENT_ALREADY_EXISTS";
	public static final String EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS";
	public static final String PASSWORD_POLICY_VIOLATION = "PASSWORD_POLICY_VIOLATION";
	public static final String UNSUPPORTED_DOCUMENT_TYPE = "UNSUPPORTED_DOCUMENT_TYPE";
	public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
	public static final String INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN";
	public static final String INVALID_REFRESH_TOKEN_MESSAGE = "The refresh token is invalid or expired";
	public static final String ACCOUNT_DISABLED = "ACCOUNT_DISABLED";
	public static final String ACCOUNT_LOCKED = "ACCOUNT_LOCKED";
	public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
	public static final String AUTHENTICATION_REQUIRED = "AUTHENTICATION_REQUIRED";
	public static final String ACCESS_DENIED = "ACCESS_DENIED";
	public static final String PASSWORD_FIELD = "password";
	public static final String DOCUMENT_TYPE_FIELD = "documentType";
	public static final String INVALID_PASSWORD_POLICY_MESSAGE = "Password does not comply with the configured policy";
	public static final String UNSUPPORTED_DOCUMENT_TYPE_MESSAGE = "Unsupported document type";
	public static final String INVALID_FIELD_MESSAGE = "Invalid value";
	public static final String INVALID_REQUEST_FIELDS_MESSAGE = "The request contains invalid fields";
	public static final String UNREADABLE_REQUEST_MESSAGE = "The request body is malformed or contains an invalid value";
	public static final String AUTHENTICATION_REQUIRED_MESSAGE = "A valid access token is required";
	public static final String ACCESS_DENIED_MESSAGE = "You do not have permission to access this resource";
}
