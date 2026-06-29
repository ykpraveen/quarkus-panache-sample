package com.example.orders.api;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.orders.client.CatalogProductClient;
import com.example.orders.client.CatalogProductResponse;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import io.quarkus.test.junit.mockito.InjectMock;

@QuarkusTest
class OrderResourceTest {

    @InjectMock
    @RestClient
    CatalogProductClient catalogClient;

    @BeforeEach
    void setUp() {
        when(catalogClient.getProduct(1L))
                .thenReturn(new CatalogProductResponse(1L, "Test Product", new BigDecimal("10.00")));
    }

    @Test
    @TestSecurity(user = "user", roles = {"USER"})
    void createOrderSuccess() {
        given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "create-key-1")
                .body("{\"items\":[{\"productId\":1,\"quantity\":2,\"unitPrice\":10.00}]}")
                .when().post("/api/v1/orders")
                .then().statusCode(201)
                .body("status", equalTo("PENDING"))
                .body("items.size()", equalTo(1))
                .body("items[0].productId", equalTo(1))
                .body("items[0].quantity", equalTo(2));
    }

    @Test
    @TestSecurity(user = "user", roles = {"USER"})
    void idempotency() {
        given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "idem-key-1")
                .body("{\"items\":[{\"productId\":1,\"quantity\":1,\"unitPrice\":10.00}]}")
                .post("/api/v1/orders");

        given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "idem-key-1")
                .body("{\"items\":[{\"productId\":1,\"quantity\":1,\"unitPrice\":10.00}]}")
                .when().post("/api/v1/orders")
                .then().statusCode(200);
    }

    @Test
    @TestSecurity(user = "user", roles = {"USER"})
    void missingIdempotencyKey() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"items\":[{\"productId\":1,\"quantity\":1,\"unitPrice\":10.00}]}")
                .when().post("/api/v1/orders")
                .then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "user", roles = {"USER"})
    void priceMismatch() {
        given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "price-key-1")
                .body("{\"items\":[{\"productId\":1,\"quantity\":1,\"unitPrice\":99.99}]}")
                .when().post("/api/v1/orders")
                .then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void updateStatus() {
        Object orderId = given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "status-key-1")
                .body("{\"items\":[{\"productId\":1,\"quantity\":1,\"unitPrice\":10.00}]}")
                .post("/api/v1/orders")
                .then().extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"status\":\"CONFIRMED\"}")
                .when().put("/api/v1/orders/" + orderId + "/status")
                .then().statusCode(200)
                .body("status", equalTo("CONFIRMED"));
    }
}
