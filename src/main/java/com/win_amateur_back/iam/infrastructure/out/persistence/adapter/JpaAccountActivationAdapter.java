package com.win_amateur_back.iam.infrastructure.out.persistence.adapter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.win_amateur_back.iam.application.port.out.IActivationPersistencePort;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.enums.ActivationPurpose;
import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserCredentialEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.mapper.ActivationPersistenceMapper;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.ActivationTokenJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.PersonJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserAccountJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserCredentialJpaRepository;
import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;

import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

@Transactional(propagation = Propagation.MANDATORY)
@RequiredArgsConstructor
public class JpaAccountActivationAdapter implements IActivationPersistencePort {
    private final PersonJpaRepository persons;
    private final UserAccountJpaRepository accounts;
    private final UserCredentialJpaRepository credentials;
    private final ActivationTokenJpaRepository tokens;
    private final ActivationPersistenceMapper mapper;

    @Override
    public Option<ActivationAccount> lockPendingAccount(String email) {
        return Option.ofOptional(persons.findByEmailIgnoreCaseAndIdentityStatus(email, IdentityStatus.ACTIVE)
                .flatMap(person -> accounts.findByPersonIdAndStatus(person.getPersonId(), AccountStatus.PENDING)
                        .flatMap(account -> credentials.findById(account.getUserAccountId())
                                .map(credential -> mapper.toAccount(person, account, credential)))));
    }

    @Override
    public Option<ActivationToken> latestOpenToken(UUID personId) {
        return Option.ofOptional(tokens.findFirstByPersonIdAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
                personId, ActivationPurpose.ACCOUNT_ACTIVATION)).map(mapper::toToken);
    }

    @Override
    public Long countIssuedSince(UUID personId, Instant since) {
        return tokens.countByPersonIdAndPurposeAndCreatedAtAfter(personId, ActivationPurpose.ACCOUNT_ACTIVATION, since);
    }

    @Override
    public void replaceToken(ActivationAccount account, ActivationToken token) {
        tokens.consumeOpenTokens(account.personId(), ActivationPurpose.ACCOUNT_ACTIVATION, token.createdAt());
        tokens.save(mapper.toEntity(token));
        credentialOf(account.accountId()).resetFailedAttempts(toLocalTime(token.createdAt()));
    }

    @Override
    public void recordFailure(UUID accountId, Short attempts, Instant attemptedAt) {
        credentialOf(accountId).recordFailedAttempt(attempts, null, toLocalTime(attemptedAt));
    }

    @Override
    public void activate(ActivationAccount account, ActivationToken token, Instant verifiedAt) {
        LocalDateTime activatedAt = toLocalTime(verifiedAt);
        tokens.getReferenceById(token.id()).consume(verifiedAt);
        persons.getReferenceById(account.personId()).verifyEmail(activatedAt);
        accounts.getReferenceById(account.accountId()).activate(activatedAt);
        credentialOf(account.accountId()).resetFailedAttempts(activatedAt);
    }

    private UserCredentialEntity credentialOf(UUID accountId) {
        return credentials.findById(accountId)
                .orElseThrow(() -> new IllegalStateException(IamDatabaseConstants.CREDENTIALS_NOT_FOUND));
    }

    private LocalDateTime toLocalTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
