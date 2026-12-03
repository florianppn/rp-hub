package com.rphub.api.dto.request;

import com.rphub.api.enums.StatusAccount;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusAccountRequest(
        @NotBlank String accountNumber,
        @NotNull StatusAccount status
) {}