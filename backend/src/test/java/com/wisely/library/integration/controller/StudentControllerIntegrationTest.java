package com.wisely.library.integration.controller;

import com.wisely.library.dto.StudentRequestDTO;
import com.wisely.library.integration.config.IntegrationTestBase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Student API Integration Tests")
class StudentControllerIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("Should list students with pagination")
    void shouldListStudentsWithPagination() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/students")
        .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("totalElements", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Should search students by name")
    void shouldSearchStudentsByName() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("search", "João")
        .when()
            .get("/api/students")
        .then()
            .statusCode(200);
    }

    @Test
    @DisplayName("Should filter students by status")
    void shouldFilterStudentsByStatus() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("status", "ATIVO")
        .when()
            .get("/api/students")
        .then()
            .statusCode(200);
    }

    @Test
    @DisplayName("Should filter students by course")
    void shouldFilterStudentsByCourse() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("curso", "Engenharia")
        .when()
            .get("/api/students")
        .then()
            .statusCode(200);
    }

    @Test
    @DisplayName("Should create a new student")
    void shouldCreateNewStudent() {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setMatricula("2024001");
        request.setNome("João da Silva");
        request.setCpf("123.456.789-00");
        request.setEmail("joao.silva@email.com");
        request.setTelefone("(11) 98765-4321");
        request.setDataNascimento(LocalDate.of(2000, 5, 15));
        request.setEndereco("Rua das Flores, 123");
        request.setCurso("Engenharia de Software");
        request.setStatus("ATIVO");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/students")
        .then()
            .statusCode(201)
            .body("matricula", equalTo("2024001"))
            .body("nome", equalTo("João da Silva"))
            .body("email", equalTo("joao.silva@email.com"))
            .body("status", equalTo("ATIVO"));
    }

    @Test
    @DisplayName("Should return 400 when creating student with invalid data")
    void shouldReturn400WhenCreatingStudentWithInvalidData() {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setMatricula("");
        request.setNome("");
        request.setCpf("");
        request.setEmail("invalid-email");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/students")
        .then()
            .statusCode(400);
    }

    @Test
    @DisplayName("Should return 409 when creating student with duplicate matricula")
    void shouldReturn409WhenCreatingStudentWithDuplicateMatricula() {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setMatricula("2024002");
        request.setNome("Maria Souza");
        request.setCpf("987.654.321-00");
        request.setEmail("maria.souza@email.com");
        request.setCurso("Ciência da Computação");
        request.setStatus("ATIVO");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/students")
        .then()
            .statusCode(201);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/students")
        .then()
            .statusCode(409);
    }

    @Test
    @DisplayName("Should get student by matricula")
    void shouldGetStudentByMatricula() {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setMatricula("2024003");
        request.setNome("Pedro Santos");
        request.setCpf("111.222.333-44");
        request.setEmail("pedro.santos@email.com");
        request.setCurso("Sistemas de Informação");
        request.setStatus("ATIVO");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/students")
        .then()
            .statusCode(201);

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/students/2024003")
        .then()
            .statusCode(200)
            .body("matricula", equalTo("2024003"))
            .body("nome", equalTo("Pedro Santos"));
    }

    @Test
    @DisplayName("Should return 404 when student not found")
    void shouldReturn404WhenStudentNotFound() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/students/9999999")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should update student")
    void shouldUpdateStudent() {
        StudentRequestDTO createRequest = new StudentRequestDTO();
        createRequest.setMatricula("2024004");
        createRequest.setNome("Ana Original");
        createRequest.setCpf("555.666.777-88");
        createRequest.setEmail("ana.original@email.com");
        createRequest.setCurso("Design");
        createRequest.setStatus("ATIVO");

        given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/students")
        .then()
            .statusCode(201);

        StudentRequestDTO updateRequest = new StudentRequestDTO();
        updateRequest.setMatricula("2024004");
        updateRequest.setNome("Ana Atualizada");
        updateRequest.setCpf("555.666.777-88");
        updateRequest.setEmail("ana.atualizada@email.com");
        updateRequest.setCurso("Design Digital");
        updateRequest.setStatus("ATIVO");

        given()
            .contentType(ContentType.JSON)
            .body(updateRequest)
        .when()
            .put("/api/students/2024004")
        .then()
            .statusCode(200)
            .body("nome", equalTo("Ana Atualizada"))
            .body("email", equalTo("ana.atualizada@email.com"));
    }

    @Test
    @DisplayName("Should delete student")
    void shouldDeleteStudent() {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setMatricula("2024005");
        request.setNome("Carlos Temp");
        request.setCpf("999.888.777-66");
        request.setEmail("carlos.temp@email.com");
        request.setCurso("Administração");
        request.setStatus("ATIVO");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/students")
        .then()
            .statusCode(201);

        given()
            .contentType(ContentType.JSON)
        .when()
            .delete("/api/students/2024005")
        .then()
            .statusCode(204);

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/students/2024005")
        .then()
            .statusCode(404);
    }
}
