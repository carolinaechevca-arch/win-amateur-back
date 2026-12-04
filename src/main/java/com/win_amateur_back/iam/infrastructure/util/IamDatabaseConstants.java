package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IamDatabaseConstants {

    public static final String ACTIVATION_TOKENS_TABLE = "activation_tokens";
    public static final String ACTIVATION_TOKEN_ID = "activation_token_id";
    public static final String TOKEN_HASH = "token_hash";
    public static final String PURPOSE = "purpose";
    public static final String CONSUMED_AT = "consumed_at";

	public static final String IAM_SCHEMA = "iam";
	public static final String PERSONS_TABLE = "persons";
	public static final String ACCOUNTS_TABLE = "user_accounts";
	public static final String CREDENTIALS_TABLE = "user_credentials";
	public static final String SESSIONS_TABLE = "sessions";
	public static final String PERSON_ID = "person_id";
	public static final String USER_ACCOUNT_ID = "user_account_id";
	public static final String FIRST_NAME = "first_name";
	public static final String MIDDLE_NAME = "middle_name";
	public static final String FIRST_SURNAME = "first_surname";
	public static final String SECOND_SURNAME = "second_surname";
	public static final String DOCUMENT_TYPE = "document_type";
	public static final String DOCUMENT_NUMBER = "document_number";
	public static final String BIRTH_DATE = "birth_date";
	public static final String EMAIL = "email";
	public static final String EMAIL_VERIFIED_AT = "email_verified_at";
	public static final String PHONE = "phone";
	public static final String IDENTITY_STATUS = "identity_status";
	public static final String ACCOUNT_STATUS = "status";
	public static final String CREATED_AT = "created_at";
	public static final String UPDATED_AT = "updated_at";
	public static final String LAST_LOGIN_AT = "last_login_at";
	public static final String PASSWORD_HASH = "password_hash";
	public static final String PASSWORD_CHANGED_AT = "password_changed_at";
	public static final String FAILED_ATTEMPTS = "failed_attempts";
	public static final String LOCKED_UNTIL = "locked_until";
	public static final String SESSION_ID = "session_id";
	public static final String REFRESH_TOKEN_HASH = "refresh_token_hash";
	public static final String DEVICE_ID = "device_id";
	public static final String EXPIRES_AT = "expires_at";
	public static final String REVOKED_AT = "revoked_at";
	public static final String CREDENTIALS_NOT_FOUND = "Credentials not found for account";
	public static final String ACCOUNT_NOT_FOUND_DURING_LOGIN = "Account not found during authentication";
	public static final String CREDENTIALS_NOT_FOUND_DURING_LOGIN = "Credentials not found during authentication";
}
