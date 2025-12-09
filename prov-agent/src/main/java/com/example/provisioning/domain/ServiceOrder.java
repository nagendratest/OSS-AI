package com.example.provisioning.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.List;

public record ServiceOrder(
    @NotBlank String id,
    @NotBlank String externalId,
    @NotNull OffsetDateTime orderDate,
    @NotBlank String state,
    @NotNull @NotEmpty List<@Valid ServiceOrderItem> orderItem,
    @NotNull @Valid CustomerRef customer
) {
}
