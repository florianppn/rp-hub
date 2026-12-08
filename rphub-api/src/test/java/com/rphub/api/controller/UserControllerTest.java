package com.rphub.api.controller;

import com.rphub.api.AbstractApiTest;
import com.rphub.api.dto.request.CreateUserRequest;
import com.rphub.api.entity.User;
import com.rphub.api.enums.Role;
import com.rphub.api.fixture.UserFixtures;
import com.rphub.api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UserControllerTest extends AbstractApiTest {

    @Autowired
    UserRepository userRepository;

    @Test
    @DisplayName("Consulter la liste des utilisateurs en anonyme retourne 401")
    void getUsers_asAnonymous_return401() {
        given().spec(anonymous)
                .when().get("/api/v1/users")
                .then().statusCode(401);
    }

    @ParameterizedTest
    @CsvSource({
            "PATCH, /api/v1/users/{publicId}/deactivate",
            "DELETE, /api/v1/users/{publicId}/delete"
    })
    @DisplayName("Désactiver ou supprimer un compte utilisateur en admin retourne 204")
    void deleteRoutes_asAdmin_return204(String method, String path) {
        User admin = userRepository.save(UserFixtures.createUser(Role.ADMIN));
        User target = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        given().spec(as(admin))
                .when().request(method, path, target.getPublicId())
                .then().statusCode(204);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /api/v1/users",
            "GET, /api/v1/users/123e4567-e89b-12d3-a456-426614174000",
            "PATCH, /api/v1/users/123e4567-e89b-12d3-a456-426614174000/deactivate",
            "DELETE, /api/v1/users/123e4567-e89b-12d3-a456-426614174000/delete"
    })
    @DisplayName("Consulter les routes admins sans le rôle admin retourne 403.")
    void routes_asPlayer_return403(String method, String path) {
        User player = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        given().spec(as(player))
                .when().request(method, path)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("Consulter un joueur en admin retourne 200 avec ses IDs public et Discord")
    void getUserByPublicId_asAdmin_returns200() {
        User admin = userRepository.save(UserFixtures.createUser(Role.ADMIN));
        User target = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        given().spec(as(admin))
                .when().get("/api/v1/users/{publicId}", target.getPublicId())
                .then()
                .statusCode(200)
                .body("publicId", equalTo(target.getPublicId().toString()))
                .body("discordId", equalTo(target.getDiscordId()));
    }

    @Test
    @DisplayName("Consulter son utilisateur retourne 200 avec ses IDs public et Discord")
    void getMyUserByPublicId_asPlayer_returns200() {
        User player = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        given().spec(as(player))
                .when().get("/api/v1/users/me")
                .then()
                .statusCode(200)
                .body("publicId", equalTo(player.getPublicId().toString()))
                .body("discordId", equalTo(player.getDiscordId()));
    }

    @Test
    @DisplayName("Crée un utilisateur en admin retourne 201 avec ses IDS public et Discord")
    void createUserByDiscordId_asAdmin_returns201() {
        User admin = userRepository.save(UserFixtures.createUser(Role.ADMIN));
        CreateUserRequest request = new CreateUserRequest(UUID.randomUUID().toString());
        given().spec(as(admin)).body(request)
                .when().post("/api/v1/users")
                .then()
                .statusCode(201)
                .body("discordId", equalTo(request.discordId()));
    }

    @Test
    @DisplayName("Crée un utilisateur sans être admin  retourne 403.")
    void createUserByDiscordId_asPlayer_returns403() {
        User admin = userRepository.save(UserFixtures.createUser(Role.PLAYER));
        CreateUserRequest request = new CreateUserRequest(UUID.randomUUID().toString());
        given().spec(as(admin)).body(request)
                .when().post("/api/v1/users")
                .then()
                .statusCode(403);
    }

}
