package com.win_amateur_back.iam.application.port.out;

import com.win_amateur_back.iam.domain.model.RefreshTokenReference;
import com.win_amateur_back.iam.domain.model.SessionTokenIdentity;
import com.win_amateur_back.iam.domain.result.IssuedTokens;

import java.time.LocalDateTime;

import io.vavr.control.Option;

public interface ITokenProviderPort {

    IssuedTokens issue(SessionTokenIdentity identity, LocalDateTime issuedAt);

    Option<RefreshTokenReference> readRefreshToken(String refreshToken);
}
