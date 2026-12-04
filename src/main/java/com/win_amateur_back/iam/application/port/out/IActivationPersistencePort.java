package com.win_amateur_back.iam.application.port.out;

import java.time.Instant;
import java.util.UUID;

import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;

import io.vavr.control.Option;

public interface IActivationPersistencePort {
    Option<ActivationAccount> lockPendingAccount(String email);

    Option<ActivationToken> latestOpenToken(UUID personId);

    Long countIssuedSince(UUID personId, Instant since);

    void replaceToken(ActivationAccount account, ActivationToken token);

    void recordFailure(UUID accountId, Short attempts, Instant attemptedAt);

    void activate(ActivationAccount account, ActivationToken token, Instant verifiedAt);
}
