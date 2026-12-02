package com.win_amateur_back.iam.application.port.out;

import com.win_amateur_back.iam.domain.result.IssuedTokens;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ITokenProviderPort {

    IssuedTokens issue(UUID personId, UUID userAccountId, String email, LocalDateTime issuedAt);
}
