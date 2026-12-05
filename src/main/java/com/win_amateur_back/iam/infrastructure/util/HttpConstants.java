package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HttpConstants {

	private static final String API_BASE = "/api";
	private static final String API_V1 = API_BASE + "/v1";
	private static final String ACTUATOR_BASE = "/actuator";

	public static final String API_PATTERN = API_BASE + "/**";
	public static final String ACCOUNTS_PATH = API_V1 + "/accounts";
	public static final String AUTH_PATH = API_V1 + "/auth";
	public static final String LOGIN_SUBPATH = "/login";
	public static final String LOGIN_PATH = AUTH_PATH + LOGIN_SUBPATH;
	public static final String ACTIVATIONS_PATH = AUTH_PATH + "/activations";
	public static final String ACTIVATION_CONFIRM_SUBPATH = "/confirm";
	public static final String ACTIVATION_CONFIRM_PATH = ACTIVATIONS_PATH + ACTIVATION_CONFIRM_SUBPATH;
	public static final String REFRESH_SUBPATH = "/refresh";
	public static final String REFRESH_PATH = AUTH_PATH + REFRESH_SUBPATH;
	public static final String LOGOUT_SUBPATH = "/logout";
	public static final String LOGOUT_PATH = AUTH_PATH + LOGOUT_SUBPATH;
	public static final String DOCUMENT_TYPES_PATH = API_V1 + "/catalog/document-types";
	public static final String ACTUATOR_PATTERN = ACTUATOR_BASE + "/**";
	public static final String HEALTH_PATH = ACTUATOR_BASE + "/health";
	public static final String HTTP_ADVICE_BASE_PACKAGE = "com.win_amateur_back.iam.infrastructure.in.http";
	public static final Long CORS_MAX_AGE_SECONDS = 3600L;
}
