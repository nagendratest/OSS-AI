package com.example.provisioning.domain;

import jakarta.validation.constraints.NotBlank;

public record CustomerRef(
    @NotBlank String id,
    @NotBlank String name
) {
}
