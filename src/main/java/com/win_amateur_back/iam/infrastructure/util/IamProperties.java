package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IamProperties {

	public static final String PASSWORD_MINIMUM_LENGTH = "${win-amateur.iam.password.minimum-length}";
	public static final String PASSWORD_MAXIMUM_LENGTH = "${win-amateur.iam.password.maximum-length}";
	public static final String BCRYPT_STRENGTH = "${win-amateur.iam.password.bcrypt-strength}";
	public static final String SUPPORTED_DOCUMENT_TYPES = "${win-amateur.iam.document.supported-types}";
	public static final String MAXIMUM_FAILED_ATTEMPTS = "${win-amateur.iam.login.maximum-failed-attempts}";
	public static final String LOCK_DURATION = "${win-amateur.iam.login.lock-duration-seconds}";
	public static final String FAILED_ATTEMPT_RESET = "${win-amateur.iam.login.failed-attempt-reset-seconds}";
	public static final String ACCESS_TOKEN_VALIDITY = "${win-amateur.iam.token.access-validity-seconds}";
	public static final String REFRESH_TOKEN_VALIDITY = "${win-amateur.iam.token.refresh-validity-seconds}";
	public static final String TOKEN_SIGNING_SECRET = "${win-amateur.iam.token.signing-secret}";
	public static final String TOKEN_ISSUER = "${win-amateur.iam.token.issuer}";
	public static final String CORS_ALLOWED_ORIGIN_PATTERNS = "${win-amateur.cors.allowed-origin-patterns}";
}
