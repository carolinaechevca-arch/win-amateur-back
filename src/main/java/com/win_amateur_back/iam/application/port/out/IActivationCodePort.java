package com.win_amateur_back.iam.application.port.out;

import java.util.UUID;

public interface IActivationCodePort {
    String generate();

    String fingerprint(UUID tokenId, String code);

    Boolean matches(UUID tokenId, String code, String fingerprint);
}
