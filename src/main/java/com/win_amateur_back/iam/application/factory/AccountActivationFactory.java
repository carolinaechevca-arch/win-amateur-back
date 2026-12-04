package com.win_amateur_back.iam.application.factory;

import java.time.Instant;
import java.util.UUID;

import com.win_amateur_back.iam.application.port.out.IActivationCodePort;
import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;
import com.win_amateur_back.iam.domain.service.AccountActivationPolicy;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AccountActivationFactory {
    private final IActivationCodePort codes;
    private final AccountActivationPolicy policy;

    public ActivationToken create(ActivationAccount account, String code, Instant now) {
        UUID id = UUID.randomUUID();
        return ActivationToken.builder()
                .id(id)
                .personId(account.personId())
                .hash(codes.fingerprint(id, code))
                .createdAt(now)
                .expiresAt(policy.expiresAt(now))
                .build();
    }
}
