package com.win_amateur_back.iam.application.port.out;

import com.win_amateur_back.iam.domain.model.AccountAuthenticationData;
import com.win_amateur_back.iam.domain.model.AuthenticationSuccess;
import io.vavr.control.Option;

import java.time.LocalDateTime;
import java.util.UUID;

public interface IAccountAuthenticationPersistencePort {

    Option<AccountAuthenticationData> findByEmail(String email);

    void recordFailedAttempt(UUID userAccountId, Short attempts, Option<LocalDateTime> lockedUntil, LocalDateTime attemptedAt);

    void recordSuccessfulAuthentication(AuthenticationSuccess success);
}
