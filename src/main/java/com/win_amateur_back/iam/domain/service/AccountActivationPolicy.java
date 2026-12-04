package com.win_amateur_back.iam.domain.service;

import java.time.Duration;
import java.time.Instant;

import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AccountActivationPolicy {
    private final Duration validity;
    private final Duration resendDelay;
    private final Duration resendWindow;
    private final Long maximumSends;
    private final Short maximumFailures;

    public Instant expiresAt(Instant issuedAt) {
        return issuedAt.plus(validity);
    }

    public Instant resendDelayStart(Instant requestedAt) {
        return requestedAt.minus(resendDelay);
    }

    public Instant resendWindowStart(Instant requestedAt) {
        return requestedAt.minus(resendWindow);
    }

    public Boolean canSend(Long recentSends) {
        return recentSends < maximumSends;
    }

    public Boolean canVerify(ActivationAccount account, ActivationToken token, Instant now) {
        return now.isBefore(token.expiresAt()) && account.failedAttempts() < maximumFailures;
    }
}
