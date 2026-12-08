package com.rphub.api.controller;

import com.rphub.api.AbstractApiTest;
import com.rphub.api.dto.request.CreateCharacterRequest;
import com.rphub.api.entity.User;
import com.rphub.api.entity.Character;
import com.rphub.api.enums.Role;
import com.rphub.api.fixture.CharacterFixtures;
import com.rphub.api.fixture.UserFixtures;
import com.rphub.api.repository.CharacterRepository;
import com.rphub.api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CharacterControllerTest extends AbstractApiTest {

    @Autowired
    UserRepository userRepository;
    @Autowired
    CharacterRepository characterRepository;

    @Test
    @DisplayName("Consulter la liste des personnages en anonyme retourne 401")
    void getCharacters_asAnonymous_return401() {
        given().spec(anonymous)
                .when().get("/api/v1/characters")
                .then().statusCode(401);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /api/v1/characters",
            "GET, /api/v1/characters/123e4567-e89b-12d3-a456-426614174000",
            "DELETE, /api/v1/characters/123e4567-e89b-12d3-a456-426614174000",
            "PATCH, /api/v1/characters/123e4567-e89b-12d3-a456-426614174000"
    })
    @DisplayName("Consulter les routes admins sans le rôle admin retourne 403.")
    void routes_asPlayer_return403(String method, String path) {
        User player = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        given().spec(as(player)).body("{}")
                .when().request(method, path)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("Supprimer un personnage avec le rôle admin retourne 204")
    void deleteCharacter_asAdmin_return204() {
        User admin = userRepository.save(UserFixtures.createUser(Role.ADMIN));
        User player = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        Character target = characterRepository.save(CharacterFixtures.createCharacter(player, "Jean", "Dupont"));
        given().spec(as(admin))
                .when().delete("/api/v1/characters/{publicId}", target.getPublicId())
                .then()
                .statusCode(204);
        assertTrue(characterRepository.findByPublicId(target.getPublicId()).isEmpty());
    }

    @Test
    @DisplayName("Mettre à jour un personnage avec le rôle admin retourne 200 et les informations à jour du personnage.")
    void updateCharacter_asAdmin_return200() {
        User admin = userRepository.save(UserFixtures.createUser(Role.ADMIN));
        User player = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        Character target = characterRepository.save(CharacterFixtures.createCharacter(player, "John", "Black"));
        given().spec(as(admin)).body(CharacterFixtures.getAdminUpdateCharacterRequest("Claude", "Dupont"))
                .when().patch("/api/v1/characters/{publicId}", target.getPublicId())
                .then()
                .statusCode(200)
                .body("firstName", not(equalTo(target.getFirstName())))
                .body("lastName", not(equalTo(target.getLastName())));
    }

    @Test
    @DisplayName("Créer son personnage retourne 201 et les informations du personnage.")
    void createCharacter_asAdmin_return201() {
        User player = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        CreateCharacterRequest target = CharacterFixtures.getCreateCharacterRequest();
        given().spec(as(player)).body(target)
                .when().post("/api/v1/characters/me")
                .then()
                .statusCode(201)
                .body("firstName", equalTo(target.firstName()))
                .body("lastName", equalTo(target.lastName()));
    }

}
