package com.win_amateur_back.iam.application.port.out;

import java.util.function.Supplier;

public interface ISessionTransactionPort {
    <T> T execute(Supplier<T> operation);
}
