package com.example.provisioning.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ServiceOrderItem(
    @NotBlank String id,
    @NotBlank String action,
    @NotNull @Valid Service service
) {
}
