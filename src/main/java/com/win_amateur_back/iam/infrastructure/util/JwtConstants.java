package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtConstants {

	public static final Integer REFRESH_TOKEN_BYTES = 32;
	public static final String SHA_256 = "SHA-256";
	public static final String HMAC_SHA_256 = "HmacSHA256";
	public static final String PERSON_ID_CLAIM = "person_id";
	public static final String EMAIL_CLAIM = "email";
	public static final String SIGNING_FAILURE_MESSAGE = "Could not sign access token";
	public static final String HASH_UNAVAILABLE_MESSAGE = "SHA-256 is not available";
}
