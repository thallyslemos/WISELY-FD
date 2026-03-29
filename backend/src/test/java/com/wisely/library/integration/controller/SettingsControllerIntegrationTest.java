package com.wisely.library.integration.controller;

import com.wisely.library.dto.LibrarySettingsRequestDTO;
import com.wisely.library.integration.config.IntegrationTestBase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Settings API Integration Tests")
class SettingsControllerIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("Should get current settings")
    void shouldGetCurrentSettings() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/settings")
        .then()
            .statusCode(200)
            .body("diasEmprestimo", notNullValue())
            .body("taxaMultaDiaria", notNullValue())
            .body("maxEmprestimosPorAluno", notNullValue())
            .body("maxRenovacoes", notNullValue())
            .body("maxReservasPorLivro", notNullValue())
            .body("diasParaReserva", notNullValue());
    }

    @Test
    @DisplayName("Should update settings")
    void shouldUpdateSettings() {
        LibrarySettingsRequestDTO request = new LibrarySettingsRequestDTO();
        request.setDiasEmprestimo(21);
        request.setTaxaMultaDiaria(new BigDecimal("2.50"));
        request.setMaxEmprestimosPorAluno(5);
        request.setMaxRenovacoes(3);
        request.setMaxReservasPorLivro(10);
        request.setDiasParaReserva(7);
        request.setHorarioFuncionamento("08:00 - 22:00");
        request.setEmailNotificacoes("biblioteca@wisely.com");

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .put("/api/settings")
        .then()
            .statusCode(200)
            .body("diasEmprestimo", equalTo(21))
            .body("taxaMultaDiaria", equalTo(2.50f))
            .body("maxEmprestimosPorAluno", equalTo(5))
            .body("maxRenovacoes", equalTo(3))
            .body("maxReservasPorLivro", equalTo(10))
            .body("diasParaReserva", equalTo(7))
            .body("horarioFuncionamento", equalTo("08:00 - 22:00"))
            .body("emailNotificacoes", equalTo("biblioteca@wisely.com"));
    }

    @Test
    @DisplayName("Should return 400 when updating settings with invalid data")
    void shouldReturn400WhenUpdatingSettingsWithInvalidData() {
        LibrarySettingsRequestDTO request = new LibrarySettingsRequestDTO();
        request.setDiasEmprestimo(0);
        request.setTaxaMultaDiaria(new BigDecimal("-1.00"));
        request.setMaxEmprestimosPorAluno(0);
        request.setMaxRenovacoes(-1);
        request.setMaxReservasPorLivro(0);
        request.setDiasParaReserva(0);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .put("/api/settings")
        .then()
            .statusCode(400);
    }

    @Test
    @DisplayName("Should return 400 when updating settings with null values")
    void shouldReturn400WhenUpdatingSettingsWithNullValues() {
        String invalidJson = "{\"diasEmprestimo\": null, \"taxaMultaDiaria\": null}";

        given()
            .contentType(ContentType.JSON)
            .body(invalidJson)
        .when()
            .put("/api/settings")
        .then()
            .statusCode(400);
    }

    @Test
    @DisplayName("Should persist settings after update")
    void shouldPersistSettingsAfterUpdate() {
        LibrarySettingsRequestDTO request = new LibrarySettingsRequestDTO();
        request.setDiasEmprestimo(15);
        request.setTaxaMultaDiaria(new BigDecimal("1.00"));
        request.setMaxEmprestimosPorAluno(3);
        request.setMaxRenovacoes(2);
        request.setMaxReservasPorLivro(5);
        request.setDiasParaReserva(5);

        given()
            .contentType(ContentType.JSON)
            .body(request)
        .when()
            .put("/api/settings")
        .then()
            .statusCode(200);

        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/settings")
        .then()
            .statusCode(200)
            .body("diasEmprestimo", equalTo(15))
            .body("maxEmprestimosPorAluno", equalTo(3))
            .body("maxRenovacoes", equalTo(2));
    }

    @Test
    @DisplayName("Should update only provided settings fields")
    void shouldUpdateOnlyProvidedSettingsFields() {
        LibrarySettingsRequestDTO initialRequest = new LibrarySettingsRequestDTO();
        initialRequest.setDiasEmprestimo(14);
        initialRequest.setTaxaMultaDiaria(new BigDecimal("1.00"));
        initialRequest.setMaxEmprestimosPorAluno(3);
        initialRequest.setMaxRenovacoes(2);
        initialRequest.setMaxReservasPorLivro(5);
        initialRequest.setDiasParaReserva(7);

        given()
            .contentType(ContentType.JSON)
            .body(initialRequest)
        .when()
            .put("/api/settings")
        .then()
            .statusCode(200);

        LibrarySettingsRequestDTO updateRequest = new LibrarySettingsRequestDTO();
        updateRequest.setDiasEmprestimo(30);
        updateRequest.setTaxaMultaDiaria(new BigDecimal("1.00"));
        updateRequest.setMaxEmprestimosPorAluno(3);
        updateRequest.setMaxRenovacoes(2);
        updateRequest.setMaxReservasPorLivro(5);
        updateRequest.setDiasParaReserva(7);

        given()
            .contentType(ContentType.JSON)
            .body(updateRequest)
        .when()
            .put("/api/settings")
        .then()
            .statusCode(200)
            .body("diasEmprestimo", equalTo(30));
    }
}
