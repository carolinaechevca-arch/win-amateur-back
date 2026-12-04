package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ActivationConstants {
    public static final String ENABLED = "win-amateur.iam.activation.enabled";
    public static final String ENABLED_VALUE = "true";
    public static final String SECRET = "${win-amateur.iam.activation.hmac-secret}";
    public static final String CODE_VALIDITY = "${win-amateur.iam.activation.code-validity-seconds}";
    public static final String RESEND_DELAY = "${win-amateur.iam.activation.resend-delay-seconds}";
    public static final String RESEND_WINDOW = "${win-amateur.iam.activation.resend-window-seconds}";
    public static final String MAXIMUM_SENDS = "${win-amateur.iam.activation.maximum-sends}";
    public static final String MAXIMUM_FAILURES = "${win-amateur.iam.activation.maximum-failures}";
    public static final String MAILPIT_HOST = "${win-amateur.iam.activation.mailpit-host}";
    public static final String MAILPIT_PORT = "${win-amateur.iam.activation.mailpit-port}";

    public static final String CODE_PATTERN = "^[0-9]{6}$";
    public static final String CODE_FORMAT = "%06d";
    public static final Integer CODE_SPACE = 1_000_000;
    public static final Integer MINIMUM_KEY_BYTES = 32;
    public static final String CODE_SEPARATOR = ":";
    public static final String KEY_TOO_SHORT = "The activation HMAC secret must contain at least 32 bytes";
    public static final String CODE_FINGERPRINT_FAILED = "Could not compute the activation code fingerprint";

    public static final String MAIL_SUBJECT = "Activa tu cuenta en WinAmateur";
    public static final String MAIL_FROM = "no-reply@win-amateur.local";
    public static final String SMTP_CONNECT_TIMEOUT = "mail.smtp.connectiontimeout";
    public static final String SMTP_READ_TIMEOUT = "mail.smtp.timeout";
    public static final String SMTP_WRITE_TIMEOUT = "mail.smtp.writetimeout";
    public static final String SMTP_TIMEOUT_MILLIS = "3000";
    public static final String MAIL_BODY =
            "Tu código de activación de WinAmateur es %s. Úsalo para confirmar tu correo. El código es de un solo uso.";
    public static final String MAIL_DELIVERY_FAILED = "Could not deliver an account activation email";
    public static final String MAIL_QUEUE_FULL = "Could not queue an account activation email";
    public static final String MAIL_THREAD_PREFIX = "activation-mail-";
    public static final Integer MAIL_WORKERS = 1;
    public static final Integer MAIL_QUEUE_CAPACITY = 50;
    public static final String REGISTRATION_ACTIVATION_FAILED = "Could not start account activation after registration";

    public static final String EMAIL_REQUESTED = "ACTIVATION_EMAIL_REQUESTED";
    public static final String ACCOUNT_ACTIVATED = "ACCOUNT_ACTIVATED";
    public static final String INVALID_CODE = "INVALID_ACTIVATION_CODE";
    public static final String INVALID_CODE_MESSAGE = "The activation code is invalid or expired";
}
