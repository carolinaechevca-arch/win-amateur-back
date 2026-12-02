package com.win_amateur_back.iam.application.port.out;

public interface IPasswordHasherPort {

    String hash(String rawPassword);

    Boolean matches(String rawPassword, String passwordHash);
}
