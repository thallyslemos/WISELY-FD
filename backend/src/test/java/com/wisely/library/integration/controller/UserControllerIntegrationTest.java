package com.wisely.library.integration.controller;

import com.wisely.library.dto.UserRequestDTO;
import com.wisely.library.integration.config.IntegrationTestBase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("User API Integration Tests")
class UserControllerIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("Should list users with pagination")
    void shouldListUsersWithPagination() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users")
        .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("totalElements", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Should search users by username")
    void shouldSearchUsersByUsername() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("search", "admin")
        .when()
            .get("/api/users")
        .then()
            .statusCode(200);
    }

    @Test
    @DisplayName("Should filter users by active status")
    void shouldFilterUsersByActiveStatus() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("active", true)
        .when()
            .get("/api/users")
        .then()
            .statusCode(200);
    }

    @Test
    @DisplayName("Should create a new user")
    void shouldCreateNewUser() {
        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("newuser");
        request.setPassword("password123");
        request.setEmail("newuser@email.com");
        request.setRoles(Set.of("LIBRARIAN"));
        request.setActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .body("username", equalTo("newuser"))
            .body("email", equalTo("newuser@email.com"))
            .body("active", equalTo(true));
    }

    @Test
    @DisplayName("Should return 400 when creating user with invalid data")
    void shouldReturn400WhenCreatingUserWithInvalidData() {
        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("ab");
        request.setPassword("123");
        request.setEmail("invalid-email");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(400);
    }

    @Test
    @DisplayName("Should return 409 when creating user with duplicate username")
    void shouldReturn409WhenCreatingUserWithDuplicateUsername() {
        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("uniqueuser");
        request.setPassword("password123");
        request.setEmail("unique@email.com");
        request.setActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(409);
    }

    @Test
    @DisplayName("Should get user by id")
    void shouldGetUserById() {
        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("getuser");
        request.setPassword("password123");
        request.setEmail("getuser@email.com");
        request.setActive(true);

        String userId = given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users/" + userId)
        .then()
            .statusCode(200)
            .body("id", equalTo(userId))
            .body("username", equalTo("getuser"));
    }

    @Test
    @DisplayName("Should return 404 when user not found")
    void shouldReturn404WhenUserNotFound() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users/" + UUID.randomUUID())
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should update user")
    void shouldUpdateUser() {
        UserRequestDTO createRequest = new UserRequestDTO();
        createRequest.setUsername("updateuser");
        createRequest.setPassword("password123");
        createRequest.setEmail("update.user@email.com");
        createRequest.setActive(true);

        String userId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        UserRequestDTO updateRequest = new UserRequestDTO();
        updateRequest.setUsername("updateduser");
        updateRequest.setPassword("newpassword123");
        updateRequest.setEmail("updated.user@email.com");
        updateRequest.setActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(updateRequest)
        .when()
            .put("/api/users/" + userId)
        .then()
            .statusCode(200)
            .body("username", equalTo("updateduser"))
            .body("email", equalTo("updated.user@email.com"));
    }

    @Test
    @DisplayName("Should delete user")
    void shouldDeleteUser() {
        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("deleteuser");
        request.setPassword("password123");
        request.setEmail("delete.user@email.com");
        request.setActive(true);

        String userId = given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .delete("/api/users/" + userId)
        .then()
            .statusCode(204);

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users/" + userId)
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should activate user")
    void shouldActivateUser() {
        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("activateuser");
        request.setPassword("password123");
        request.setEmail("activate.user@email.com");
        request.setActive(false);

        String userId = given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .patch("/api/users/" + userId + "/activate")
        .then()
            .statusCode(200)
            .body("active", equalTo(true));
    }

    @Test
    @DisplayName("Should deactivate user")
    void shouldDeactivateUser() {
        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("deactivateuser");
        request.setPassword("password123");
        request.setEmail("deactivate.user@email.com");
        request.setActive(true);

        String userId = given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .patch("/api/users/" + userId + "/deactivate")
        .then()
            .statusCode(200)
            .body("active", equalTo(false));
    }
}
