package com.wisely.library.integration.config;

import com.wisely.library.dto.LoginRequestDTO;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;

public abstract class IntegrationTestBase {

    @LocalServerPort
    protected int port;

    @Autowired
    private TestDataSeeder testDataSeeder;

    private static String authToken;
    private static boolean initialized = false;

    @BeforeEach
    void setUpBase() {
        RestAssured.port = port;
        
        if (!initialized) {
            testDataSeeder.seedAll();
            authToken = obtainAccessToken();
            initialized = true;
        }
        
        RestAssured.requestSpecification = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON);
    }

    protected String obtainAccessToken() {
        int maxAttempts = 5;
        for (int i = 0; i < maxAttempts; i++) {
            try {
                LoginRequestDTO request = new LoginRequestDTO();
                request.setUsername("admin");
                request.setPassword("admin123");

                Response response = given()
                        .contentType(ContentType.JSON)
                        .body(request)
                        .when()
                        .post("/api/auth/login");

                if (response.statusCode() == 200) {
                    return response.jsonPath().getString("accessToken");
                }
                
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        throw new RuntimeException("Failed to obtain access token");
    }
}
