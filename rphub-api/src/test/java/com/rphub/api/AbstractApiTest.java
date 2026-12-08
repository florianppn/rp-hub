package com.rphub.api;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import com.rphub.api.entity.User;
import com.rphub.api.service.TokenService;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.sql.SQLException;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
public abstract class AbstractApiTest {

    @LocalServerPort
    int port;
    @Autowired
    TokenService tokenService;
    @Autowired
    JdbcTemplate jdbc;
    protected RequestSpecification anonymous;

    @BeforeEach
    void initTest() throws SQLException {
        jdbc.execute("TRUNCATE users RESTART IDENTITY CASCADE");
        anonymous = new RequestSpecBuilder()
                .setPort(port)
                .setContentType(ContentType.JSON)
                .build();
    }

    protected RequestSpecification as(User user) {
        String token = tokenService.generate(user).accessToken();
        return new RequestSpecBuilder()
                .addRequestSpecification(anonymous)
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }
}