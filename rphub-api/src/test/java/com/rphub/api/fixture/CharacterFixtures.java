package com.rphub.api.fixture;

import com.rphub.api.dto.request.AdminUpdateCharacterRequest;
import com.rphub.api.dto.request.CreateCharacterRequest;
import com.rphub.api.entity.Character;
import com.rphub.api.entity.User;
import com.rphub.api.enums.Gender;

import java.time.LocalDate;

public class CharacterFixtures {

    public static Character createCharacter(
            User user,
            String firstName,
            String lastName
    ) {
        return new Character(
                user,
                firstName,
                lastName,
                LocalDate.parse("1995-05-14"),
                Gender.F,
                189,
                1
        );
    }

    public static AdminUpdateCharacterRequest getAdminUpdateCharacterRequest(String firstName, String lastName) {
        return new AdminUpdateCharacterRequest(
                firstName,
                lastName,
                LocalDate.parse("1978-12-02"),
                Gender.M,
                167,
                null,
                null,
                null
        );
    }

    public static CreateCharacterRequest getCreateCharacterRequest() {
        return new CreateCharacterRequest(
                "Patrick",
                "Devillier",
                LocalDate.parse("1978-12-02"),
                Gender.M,
                167,
                1
        );
    }

}
