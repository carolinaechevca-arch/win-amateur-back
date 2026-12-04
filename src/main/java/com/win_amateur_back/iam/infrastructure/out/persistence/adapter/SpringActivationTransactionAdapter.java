package com.win_amateur_back.iam.infrastructure.out.persistence.adapter;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.transaction.support.TransactionTemplate;

import com.win_amateur_back.iam.application.port.out.IActivationTransactionPort;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SpringActivationTransactionAdapter implements IActivationTransactionPort {
    private final TransactionTemplate template;

    @Override
    public <T> T execute(Supplier<T> operation) {
        return Objects.requireNonNull(template.execute(status -> operation.get()));
    }
}
