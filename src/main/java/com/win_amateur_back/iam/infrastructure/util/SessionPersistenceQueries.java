package com.win_amateur_back.iam.infrastructure.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SessionPersistenceQueries {
    public static final String REVOKE = """
            update UserSessionEntity session
               set session.revokedAt = :revokedAt
             where session.sessionId = :sessionId
               and session.userAccountId = :userAccountId
               and session.revokedAt is null
            """;
}
