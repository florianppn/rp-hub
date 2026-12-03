package com.rphub.api.dto.request;

import com.rphub.api.enums.Gender;
import com.rphub.api.enums.StatusCharacter;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AdminUpdateCharacterRequest(
        @Size(min=2, max=20) String firstName,
        @Size(min=2, max=20) String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        @Positive Integer height,
        StatusCharacter status,
        @Positive Integer slotPosition,
        Boolean hasStaffTools
) {}
