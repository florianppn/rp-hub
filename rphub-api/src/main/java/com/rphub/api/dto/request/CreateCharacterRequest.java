package com.rphub.api.dto.request;

import com.rphub.api.enums.Gender;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateCharacterRequest(
        @NotBlank @Size(min=2, max=20) String firstName,
        @NotBlank @Size(min=2, max=20) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotNull Gender gender,
        @NotNull @Min(140) @Max(220) Integer height,
        @NotNull @Positive Integer slotPosition
) {}
