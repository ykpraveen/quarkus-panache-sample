package com.example.identity.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class AuthResourceTest {

    @Test
    void registerSuccess() {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"password123\",\"role\":\"USER\"}")
                .when().post("/api/v1/identity/register")
                .then().statusCode(201)
                .body("tokenType", equalTo("Bearer"))
                .body("accessToken", not(blankOrNullString()))
                .body("expiresIn", greaterThan(0L));
    }

    @Test
    void registerDuplicateEmail() {
        String email = "dup-" + UUID.randomUUID() + "@example.com";
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"password123\",\"role\":\"USER\"}")
                .post("/api/v1/identity/register");

        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"password123\",\"role\":\"USER\"}")
                .when().post("/api/v1/identity/register")
                .then().statusCode(409);
    }

    @Test
    void loginSuccess() {
        String email = "login-" + UUID.randomUUID() + "@example.com";
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"password123\",\"role\":\"USER\"}")
                .post("/api/v1/identity/register");

        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"password123\"}")
                .when().post("/api/v1/identity/login")
                .then().statusCode(200)
                .body("tokenType", equalTo("Bearer"))
                .body("accessToken", not(blankOrNullString()));
    }

    @Test
    void loginInvalidPassword() {
        String email = "badpw-" + UUID.randomUUID() + "@example.com";
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"password123\",\"role\":\"USER\"}")
                .post("/api/v1/identity/register");

        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"wrongpassword\"}")
                .when().post("/api/v1/identity/login")
                .then().statusCode(401);
    }

    @Test
    void loginNonExistentEmail() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"nobody-" + UUID.randomUUID() + "@example.com\",\"password\":\"password123\"}")
                .when().post("/api/v1/identity/login")
                .then().statusCode(401);
    }
}
