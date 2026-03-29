package com.wisely.library.integration.controller;

import com.wisely.library.dto.BookRequestDTO;
import com.wisely.library.dto.ReservationRequestDTO;
import com.wisely.library.dto.StudentRequestDTO;
import com.wisely.library.integration.config.IntegrationTestBase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Reservation API Integration Tests")
class ReservationControllerIntegrationTest extends IntegrationTestBase {

    @BeforeEach
    void setUpTestData() {
        createTestBook("9780000000100", "Livro Reserva Teste", "Autor Reserva");
        createTestStudent("2024200", "Aluno Reserva", "aluno.reserva@email.com");
    }

    private void createTestBook(String isbn, String titulo, String autor) {
        BookRequestDTO request = new BookRequestDTO();
        request.setIsbn(isbn);
        request.setTitulo(titulo);
        request.setAutor(autor);
        request.setQuantidadeExemplares(0);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/books")
        .then()
            .statusCode(anyOf(equalTo(201), equalTo(409)));
    }

    private void createTestStudent(String matricula, String nome, String email) {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setMatricula(matricula);
        request.setNome(nome);
        request.setCpf("000.000.000-01");
        request.setEmail(email);
        request.setCurso("Teste");
        request.setStatus("ATIVO");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/students")
        .then()
            .statusCode(anyOf(equalTo(201), equalTo(409)));
    }

    @Test
    @DisplayName("Should list reservations with pagination")
    void shouldListReservationsWithPagination() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/reservations")
        .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("totalElements", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Should create a new reservation")
    void shouldCreateNewReservation() {
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setAlunoMatricula("2024200");
        request.setLivroIsbn("9780000000100");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/reservations")
        .then()
            .statusCode(201)
            .body("alunoMatricula", equalTo("2024200"))
            .body("livroIsbn", equalTo("9780000000100"))
            .body("status", equalTo("ATIVA"));
    }

    @Test
    @DisplayName("Should return 400 when creating reservation with invalid data")
    void shouldReturn400WhenCreatingReservationWithInvalidData() {
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setAlunoMatricula("");
        request.setLivroIsbn("");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/reservations")
        .then()
            .statusCode(400);
    }

    @Test
    @DisplayName("Should return 404 when student not found for reservation")
    void shouldReturn404WhenStudentNotFoundForReservation() {
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setAlunoMatricula("9999999");
        request.setLivroIsbn("9780000000100");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/reservations")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should get reservations by student")
    void shouldGetReservationsByStudent() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/reservations/student/2024200")
        .then()
            .statusCode(200)
            .body("content", notNullValue());
    }

    @Test
    @DisplayName("Should get queue by book")
    void shouldGetQueueByBook() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/reservations/book/9780000000100/queue")
        .then()
            .statusCode(anyOf(equalTo(200), equalTo(404)));
    }

    @Test
    @DisplayName("Should cancel reservation")
    void shouldCancelReservation() {
        ReservationRequestDTO createRequest = new ReservationRequestDTO();
        createRequest.setAlunoMatricula("2024200");
        createRequest.setLivroIsbn("9780000000100");

        String reservationId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/reservations")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .delete("/api/reservations/" + reservationId)
        .then()
            .statusCode(204);

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/reservations/" + reservationId)
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should get reservation by id")
    void shouldGetReservationById() {
        ReservationRequestDTO createRequest = new ReservationRequestDTO();
        createRequest.setAlunoMatricula("2024200");
        createRequest.setLivroIsbn("9780000000100");

        String reservationId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/reservations")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/reservations/" + reservationId)
        .then()
            .statusCode(200)
            .body("id", equalTo(reservationId));
    }

    @Test
    @DisplayName("Should return 404 when reservation not found")
    void shouldReturn404WhenReservationNotFound() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/reservations/" + UUID.randomUUID())
        .then()
            .statusCode(404);
    }
}
