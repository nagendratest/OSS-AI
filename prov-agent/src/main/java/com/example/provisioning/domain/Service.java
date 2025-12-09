package com.example.provisioning.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record Service(
    @NotBlank String id,
    @NotBlank String serviceType,
    List<@Valid ServiceCharacteristic> serviceCharacteristic
) {
}
