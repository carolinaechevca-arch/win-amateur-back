package com.win_amateur_back.iam.application.port.in;

import com.win_amateur_back.iam.domain.exception.SessionError;
import com.win_amateur_back.iam.domain.model.SessionPrincipal;
import com.win_amateur_back.iam.domain.result.SessionRefreshResult;

import io.vavr.control.Either;

public interface IManageSessionServicePort {
    Either<SessionError, SessionRefreshResult> refresh(String refreshToken);

    Boolean isActive(SessionPrincipal principal);

    void logout(SessionPrincipal principal);
}
