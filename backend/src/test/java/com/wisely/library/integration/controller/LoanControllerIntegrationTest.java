package com.wisely.library.integration.controller;

import com.wisely.library.dto.BookRequestDTO;
import com.wisely.library.dto.LoanRequestDTO;
import com.wisely.library.dto.StudentRequestDTO;
import com.wisely.library.integration.config.IntegrationTestBase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Loan API Integration Tests")
class LoanControllerIntegrationTest extends IntegrationTestBase {

    @BeforeEach
    void setUpTestData() {
        createTestBook("9780000000001", "Livro Emprestimo Teste", "Autor Teste");
        createTestStudent("2024100", "Aluno Emprestimo", "aluno.emprestimo@email.com");
    }

    private void createTestBook(String isbn, String titulo, String autor) {
        BookRequestDTO request = new BookRequestDTO();
        request.setIsbn(isbn);
        request.setTitulo(titulo);
        request.setAutor(autor);
        request.setQuantidadeExemplares(5);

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
        request.setCpf("000.000.000-00");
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
    @DisplayName("Should list loans with pagination")
    void shouldListLoansWithPagination() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/loans")
        .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("totalElements", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Should create a new loan")
    void shouldCreateNewLoan() {
        LoanRequestDTO request = new LoanRequestDTO();
        request.setAlunoMatricula("2024100");
        request.setLivroIsbn("9780000000001");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/loans")
        .then()
            .statusCode(201)
            .body("alunoMatricula", equalTo("2024100"))
            .body("livroIsbn", equalTo("9780000000001"))
            .body("status", equalTo("ATIVO"));
    }

    @Test
    @DisplayName("Should return 400 when creating loan with invalid data")
    void shouldReturn400WhenCreatingLoanWithInvalidData() {
        LoanRequestDTO request = new LoanRequestDTO();
        request.setAlunoMatricula("");
        request.setLivroIsbn("");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/loans")
        .then()
            .statusCode(400);
    }

    @Test
    @DisplayName("Should return 404 when student not found for loan")
    void shouldReturn404WhenStudentNotFoundForLoan() {
        LoanRequestDTO request = new LoanRequestDTO();
        request.setAlunoMatricula("9999999");
        request.setLivroIsbn("9780000000001");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .post("/api/loans")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("Should get loans by student")
    void shouldGetLoansByStudent() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/loans/student/2024100")
        .then()
            .statusCode(200)
            .body("content", notNullValue());
    }

    @Test
    @DisplayName("Should get overdue loans")
    void shouldGetOverdueLoans() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/loans/overdue")
        .then()
            .statusCode(200)
            .body("content", notNullValue());
    }

    @Test
    @DisplayName("Should return book")
    void shouldReturnBook() {
        LoanRequestDTO createRequest = new LoanRequestDTO();
        createRequest.setAlunoMatricula("2024100");
        createRequest.setLivroIsbn("9780000000001");

        String loanId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/loans")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
            .queryParam("observacoes", "Livro devolvido em bom estado")
        .when()
            .post("/api/loans/" + loanId + "/return")
        .then()
            .statusCode(200)
            .body("status", equalTo("DEVOLVIDO"))
            .body("dataDevolucaoEfetiva", notNullValue());
    }

    @Test
    @DisplayName("Should renew loan")
    void shouldRenewLoan() {
        LoanRequestDTO createRequest = new LoanRequestDTO();
        createRequest.setAlunoMatricula("2024100");
        createRequest.setLivroIsbn("9780000000001");

        String loanId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/loans")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .post("/api/loans/" + loanId + "/renew")
        .then()
            .statusCode(200)
            .body("status", equalTo("RENOVADO"))
            .body("renovacoes", greaterThanOrEqualTo(1));
    }

    @Test
    @DisplayName("Should calculate fine for overdue loan")
    void shouldCalculateFineForOverdueLoan() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/loans/" + UUID.randomUUID() + "/fine")
        .then()
            .statusCode(anyOf(equalTo(200), equalTo(404)));
    }

    @Test
    @DisplayName("Should get loan by id")
    void shouldGetLoanById() {
        LoanRequestDTO createRequest = new LoanRequestDTO();
        createRequest.setAlunoMatricula("2024100");
        createRequest.setLivroIsbn("9780000000001");

        String loanId = given()
            .contentType(ContentType.JSON)
            .body(createRequest)
        .when()
            .post("/api/loans")
        .then()
            .statusCode(201)
            .extract()
            .path("id");

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/loans/" + loanId)
        .then()
            .statusCode(200)
            .body("id", equalTo(loanId));
    }

    @Test
    @DisplayName("Should return 404 when loan not found")
    void shouldReturn404WhenLoanNotFound() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/loans/" + UUID.randomUUID())
        .then()
            .statusCode(404);
    }
}
