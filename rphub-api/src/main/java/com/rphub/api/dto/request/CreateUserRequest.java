package com.rphub.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank String discordId,
        @NotBlank @Size(max=32) String username
) {}
