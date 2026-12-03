package com.rphub.api.dto.response;

import com.rphub.api.enums.Gender;
import com.rphub.api.enums.StatusCharacter;

import java.time.Instant;
import java.time.LocalDate;

public record CharacterResponse(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        Integer height,
        StatusCharacter status,
        Instant createdAt,
        Instant updatedAt
) {}
