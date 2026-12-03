package com.rphub.api.controller;

import com.rphub.api.AbstractApiTest;
import com.rphub.api.entity.User;
import com.rphub.api.enums.Role;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class UserControllerTest extends AbstractApiTest {

    @Test
    void getUsers_anonymous_return401() {
        given().spec(anonymous)
                .when().get("/api/v1/users")
                .then().statusCode(401);
    }

    @Test
    void getUsers_admin_return200() {
        User admin = createUser(Role.ADMIN);
        given().spec(as(admin))
                .when().get("/api/v1/users")
                .then().statusCode(200);
    }

}
