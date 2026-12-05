package com.win_amateur_back.iam.infrastructure.in.http.mapper;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;

import com.win_amateur_back.iam.domain.model.SessionPrincipal;
import com.win_amateur_back.iam.infrastructure.util.JwtConstants;

import io.vavr.control.Try;
import io.vavr.control.Option;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SessionPrincipalMapper {
    public static Option<SessionPrincipal> fromJwt(Jwt jwt) {
        return Try.of(() -> SessionPrincipal.builder()
                .sessionId(UUID.fromString(jwt.getClaimAsString(JwtConstants.SESSION_ID_CLAIM)))
                .userAccountId(UUID.fromString(jwt.getSubject()))
                .build()).toOption();
    }
}
