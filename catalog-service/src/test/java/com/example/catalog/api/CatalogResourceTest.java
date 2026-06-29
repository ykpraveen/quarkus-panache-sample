package com.example.catalog.api;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class CatalogResourceTest {

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void fullCrud() {
        Long categoryId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Electronics\"}")
                .when().post("/api/v1/catalog/categories")
                .then().statusCode(201)
                .body("name", equalTo("Electronics"))
                .body("id", notNullValue())
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Laptop\",\"description\":\"A nice laptop\",\"price\":999.99,\"categoryId\":" + categoryId + "}")
                .when().post("/api/v1/catalog/products")
                .then().statusCode(201)
                .body("name", equalTo("Laptop"))
                .body("category.id", equalTo(categoryId.intValue()));

        given()
                .when().get("/api/v1/catalog/products")
                .then().statusCode(200)
                .body("size()", greaterThan(0));

        given()
                .when().delete("/api/v1/catalog/products/99999")
                .then().statusCode(404);
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void createProductInvalidCategory() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Laptop\",\"description\":\"A laptop\",\"price\":999.99,\"categoryId\":99999}")
                .when().post("/api/v1/catalog/products")
                .then().statusCode(400);
    }

    @Test
    void listProductsUnauthenticated() {
        given()
                .when().get("/api/v1/catalog/products")
                .then().statusCode(401);
    }
}
