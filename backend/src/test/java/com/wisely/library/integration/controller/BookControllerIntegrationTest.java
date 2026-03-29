package com.wisely.library.integration.controller;

import com.wisely.library.dto.BookRequestDTO;
import com.wisely.library.integration.config.IntegrationTestBase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Book API Integration Tests")
class BookControllerIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("Should list books with pagination")
    void shouldListBooksWithPagination() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/books")
        .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("totalElements", greaterThanOrEqualTo(0))
            .body("totalPages", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Should search books by title")
    void shouldSearchBooksByTitle() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("search", "Java")
        .when()
            .get("/api/books")
        .then()
            .statusCode(200);
    }

    @Test
    @DisplayName("Should create a new book")
    void shouldCreateNewBook() {
        BookRequestDTO request = new BookRequestDTO();
        request.setIsbn("9781234567897");
        request.setTitulo("Livro de Teste");
        request.setAutor("Autor Teste");
        request.setEditora("Editora Teste");
        request.setAnoPublicacao(2024);
        request.setGenero("Tecnologia");
        request.setIdioma("Português");
        request.setQuantidadeExemplares(5);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/books")
        .then()
            .statusCode(201)
            .body("isbn", equalTo("9781234567897"))
            .body("titulo", equalTo("Livro de Teste"))
            .body("autor", equalTo("Autor Teste"));
    }

    @Test
    @DisplayName("Should return 400 when creating book with invalid data")
    void shouldReturn400WhenCreatingBookWithInvalidData() {
        BookRequestDTO request = new BookRequestDTO();
        request.setIsbn("");
        request.setTitulo("");
        request.setAutor("");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/books")
        .then()
            .statusCode(400);
    }

    @Test
    @DisplayName("Should return 409 when creating book with duplicate ISBN")
    void shouldReturn409WhenCreatingBookWithDuplicateIsbn() {
        BookRequestDTO request = new BookRequestDTO();
        request.setIsbn("9780134685991");
        request.setTitulo("Effective Java");
        request.setAutor("Joshua Bloch");
        request.setEditora("Addison-Wesley");
        request.setAnoPublicacao(2018);
        request.setGenero("Tecnologia");
        request.setIdioma("Inglês");
        request.setQuantidadeExemplares(3);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/books")
            .then()
            .statusCode(201);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/books")
        .then()
            .statusCode(409);
    }

    @Test
    @DisplayName("Should get book by ISBN")
    void shouldGetBookByIsbn() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/books/9780134685991")
        .then()
            .statusCode(anyOf(equalTo(200), equalTo(404)));
    }

    @Test
    @DisplayName("Should return 404 when book not found")
    void shouldReturn404WhenBookNotFound() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/books/9999999999999")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should update book")
    void shouldUpdateBook() {
        BookRequestDTO createRequest = new BookRequestDTO();
        createRequest.setIsbn("9781234567898");
        createRequest.setTitulo("Livro Original");
        createRequest.setAutor("Autor Original");
        createRequest.setQuantidadeExemplares(1);

        given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/books")
        .then()
            .statusCode(201);

        BookRequestDTO updateRequest = new BookRequestDTO();
        updateRequest.setIsbn("9781234567898");
        updateRequest.setTitulo("Livro Atualizado");
        updateRequest.setAutor("Autor Atualizado");
        updateRequest.setQuantidadeExemplares(1);

        given()
            .contentType(ContentType.JSON)
            .body(updateRequest)
        .when()
            .put("/api/books/9781234567898")
        .then()
            .statusCode(200)
            .body("titulo", equalTo("Livro Atualizado"));
    }

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        BookRequestDTO request = new BookRequestDTO();
        request.setIsbn("9781234567899");
        request.setTitulo("Livro para Deletar");
        request.setAutor("Autor Teste");
        request.setQuantidadeExemplares(1);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/books")
        .then()
            .statusCode(201);

        given()
            .contentType(ContentType.JSON)
        .when()
            .delete("/api/books/9781234567899")
        .then()
            .statusCode(204);

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/books/9781234567899")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should filter books by availability")
    void shouldFilterBooksByAvailability() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("disponivel", true)
        .when()
            .get("/api/books")
        .then()
            .statusCode(200);
    }
}
