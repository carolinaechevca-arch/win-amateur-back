package com.win_amateur_back.iam.application.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IamApplicationConstants {

    public static final String TOKEN_TYPE = "Bearer";
    public static final Short NO_FAILED_ATTEMPTS = 0;
    public static final Integer FAILED_ATTEMPT_INCREMENT = 1;
}
