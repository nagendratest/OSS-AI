package com.example.provisioning.domain;

import jakarta.validation.constraints.NotBlank;

public record ServiceCharacteristic(
    @NotBlank String name,
    @NotBlank String valueType,
    @NotBlank String value
) {
}
