package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ActivationPersistenceQueries {
    public static final String CONSUME_OPEN_TOKENS = """
            update ActivationTokenEntity token
            set token.consumedAt = :at
            where token.personId = :personId and token.purpose = :purpose and token.consumedAt is null
            """;
    public static final String PERSON_ID_PARAM = "personId";
    public static final String PURPOSE_PARAM = "purpose";
    public static final String AT_PARAM = "at";
}
