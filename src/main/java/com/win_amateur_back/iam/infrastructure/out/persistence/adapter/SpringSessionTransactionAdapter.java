package com.win_amateur_back.iam.infrastructure.out.persistence.adapter;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.transaction.support.TransactionTemplate;

import com.win_amateur_back.iam.application.port.out.ISessionTransactionPort;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SpringSessionTransactionAdapter implements ISessionTransactionPort {
    private final TransactionTemplate transactions;

    @Override
    public <T> T execute(Supplier<T> operation) {
        return Objects.requireNonNull(transactions.execute(status -> operation.get()));
    }
}
