package com.win_amateur_back.iam.application.factory;

import com.win_amateur_back.iam.application.util.IamApplicationConstants;
import com.win_amateur_back.iam.domain.command.AuthenticateAccountCommand;
import com.win_amateur_back.iam.domain.model.AccountAuthenticationData;
import com.win_amateur_back.iam.domain.model.AuthenticationSuccess;
import com.win_amateur_back.iam.domain.result.AuthenticationResult;
import com.win_amateur_back.iam.domain.result.IssuedTokens;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuthenticationFactory {

    public static AuthenticationSuccess createSession(
            AccountAuthenticationData account,
            IssuedTokens tokens,
            AuthenticateAccountCommand command,
            LocalDateTime authenticatedAt) {
        return AuthenticationSuccess.builder()
                .userAccountId(account.userAccountId())
                .sessionId(UUID.randomUUID())
                .refreshTokenHash(tokens.refreshTokenHash())
                .deviceId(command.deviceId())
                .refreshTokenExpiresAt(tokens.refreshTokenExpiresAt())
                .authenticatedAt(authenticatedAt)
                .build();
    }

    public static AuthenticationResult toResult(
            AccountAuthenticationData account, IssuedTokens tokens, AuthenticationSuccess session) {
        return AuthenticationResult.builder()
                .accessToken(tokens.accessToken())
                .refreshToken(tokens.refreshToken())
                .tokenType(IamApplicationConstants.TOKEN_TYPE)
                .expiresIn(tokens.accessTokenValiditySeconds())
                .sessionId(session.sessionId())
                .personId(account.personId())
                .userAccountId(account.userAccountId())
                .email(account.email())
                .status(account.status())
                .build();
    }
}
