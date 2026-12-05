package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IamFieldLimits {
	public static final int REFRESH_TOKEN_LENGTH = 512;

    public static final int ACTIVATION_TOKEN_HASH_LENGTH = 64;
    public static final int ACTIVATION_PURPOSE_LENGTH = 30;

	public static final int PERSON_NAME_LENGTH = 100;
	public static final int USERNAME_LENGTH = 100;
	public static final int DOCUMENT_TYPE_LENGTH = 20;
	public static final int DOCUMENT_NUMBER_LENGTH = 60;
	public static final int EMAIL_LENGTH = 254;
	public static final int PHONE_LENGTH = 20;
	public static final int IDENTITY_STATUS_LENGTH = 20;
	public static final int ACCOUNT_STATUS_LENGTH = 20;
	public static final int PASSWORD_HASH_LENGTH = 255;
	public static final int REFRESH_TOKEN_HASH_LENGTH = 64;
	public static final int DEVICE_ID_LENGTH = 120;
}
