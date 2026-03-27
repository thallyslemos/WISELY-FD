# 🤖 AGENTE: Backend - Controllers REST API

## Contexto
Você é um desenvolvedor Java especialista em Spring Boot e APIs REST. Sua tarefa é implementar os controllers REST com documentação OpenAPI/Swagger.

## Arquivos de Referência
- Services: Implementados pelo Agente 03
- Arquitetura: `/02-arquitetura/01-visao-arquitetural-c4.md`

## Tecnologias
- Java 17
- Spring Boot 3.2.x
- Spring Web
- SpringDoc OpenAPI 2.3.x
- Jakarta Validation

## Estrutura do Projeto
```
backend/
├── src/main/java/com/wisely/library/
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── UserController.java
│   │   ├── StudentController.java
│   │   ├── BookController.java
│   │   ├── LoanController.java
│   │   ├── ReservationController.java
│   │   ├── ReportController.java
│   │   └── SettingsController.java
│   └── config/
│       └── OpenApiConfig.java
```

## Tarefa

Implemente os controllers REST com documentação OpenAPI.

### 1. Configuração OpenAPI

```java
package com.wisely.library.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
            .info(new Info()
                .title("WISELY Library API")
                .version("1.0.0")
                .description("API REST para Sistema de Gerenciamento de Biblioteca")
                .contact(new Contact()
                    .name("Equipe WISELY")
                    .email("contato@wisely.library"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .addSecurityItem(new SecurityRequirement()
                .addList(securitySchemeName))
            .components(new Components()
                .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                    .name(securitySchemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}
```

### 2. AuthController (Exemplo Completo)

```java
package com.wisely.library.controller;

import com.wisely.library.dto.request.LoginRequestDTO;
import com.wisely.library.dto.request.RefreshTokenRequestDTO;
import com.wisely.library.dto.response.AuthResponseDTO;
import com.wisely.library.dto.response.ErrorResponseDTO;
import com.wisely.library.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints para login, logout e refresh token")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Realizar login", description = "Autentica usuário e retorna tokens JWT")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login bem-sucedido",
            content = @Content(schema = @Schema(implementation = AuthResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Gera novo access token usando refresh token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token renovado",
            content = @Content(schema = @Schema(implementation = AuthResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Refresh token inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<AuthResponseDTO> refreshToken(
            @Valid @RequestBody RefreshTokenRequestDTO request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Realizar logout", description = "Invalida o token de acesso")
    @ApiResponse(responseCode = "204", description = "Logout realizado com sucesso")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token.replace("Bearer ", ""));
        return ResponseEntity.noContent().build();
    }
}
```

### 3. UserController

```java
package com.wisely.library.controller;

import com.wisely.library.dto.request.UserRequestDTO;
import com.wisely.library.dto.response.UserResponseDTO;
import com.wisely.library.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuários", description = "Gerenciamento de usuários do sistema")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuários", description = "Retorna lista paginada de usuários")
    public ResponseEntity<Page<UserResponseDTO>> getAllUsers(
            @Parameter(description = "Termo de busca") @RequestParam(required = false) String search,
            @Parameter(description = "Filtrar por ativo") @RequestParam(required = false) Boolean active,
            Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(search, active, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @securityService.isCurrentUser(#id)")
    @Operation(summary = "Buscar usuário por ID", description = "Retorna detalhes de um usuário")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Criar usuário", description = "Cria um novo usuário no sistema")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar usuário", description = "Atualiza dados de um usuário")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserRequestDTO request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir usuário", description = "Remove um usuário do sistema")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ativar usuário", description = "Ativa uma conta de usuário")
    public ResponseEntity<UserResponseDTO> activateUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.activateUser(id));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desativar usuário", description = "Desativa uma conta de usuário")
    public ResponseEntity<UserResponseDTO> deactivateUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.deactivateUser(id));
    }
}
```

### 4. BookController

```java
package com.wisely.library.controller;

import com.wisely.library.dto.request.BookRequestDTO;
import com.wisely.library.dto.response.BookResponseDTO;
import com.wisely.library.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Livros", description = "Gerenciamento do acervo de livros")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'STUDENT')")
    @Operation(summary = "Listar livros", description = "Retorna lista paginada do acervo")
    public ResponseEntity<Page<BookResponseDTO>> getAllBooks(
            @Parameter(description = "Busca por título, autor ou ISBN") 
            @RequestParam(required = false) String search,
            @Parameter(description = "Filtrar por categoria") 
            @RequestParam(required = false) String categoryId,
            @Parameter(description = "Apenas disponíveis") 
            @RequestParam(required = false) Boolean disponivel,
            Pageable pageable) {
        return ResponseEntity.ok(bookService.getAllBooks(search, categoryId, disponivel, pageable));
    }

    @GetMapping("/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'STUDENT')")
    @Operation(summary = "Buscar livro por ISBN", description = "Retorna detalhes de um livro")
    public ResponseEntity<BookResponseDTO> getBookByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.getBookByIsbn(isbn));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Cadastrar livro", description = "Adiciona novo livro ao acervo")
    public ResponseEntity<BookResponseDTO> createBook(@Valid @RequestBody BookRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(request));
    }

    @PutMapping("/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Atualizar livro", description = "Atualiza dados de um livro")
    public ResponseEntity<BookResponseDTO> updateBook(
            @PathVariable String isbn,
            @Valid @RequestBody BookRequestDTO request) {
        return ResponseEntity.ok(bookService.updateBook(isbn, request));
    }

    @DeleteMapping("/{isbn}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir livro", description = "Remove um livro do acervo")
    public ResponseEntity<Void> deleteBook(@PathVariable String isbn) {
        bookService.deleteBook(isbn);
        return ResponseEntity.noContent().build();
    }
}
```

### 5. LoanController

```java
package com.wisely.library.controller;

import com.wisely.library.dto.request.LoanRequestDTO;
import com.wisely.library.dto.request.LoanReturnDTO;
import com.wisely.library.dto.response.LoanResponseDTO;
import com.wisely.library.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Empréstimos", description = "Gerenciamento de empréstimos e devoluções")
public class LoanController {

    private final LoanService loanService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Listar empréstimos", description = "Retorna lista paginada de empréstimos")
    public ResponseEntity<Page<LoanResponseDTO>> getAllLoans(Pageable pageable) {
        return ResponseEntity.ok(loanService.getAllLoans(pageable));
    }

    @GetMapping("/student/{matricula}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or @securityService.isCurrentStudent(#matricula)")
    @Operation(summary = "Empréstimos por aluno", description = "Retorna empréstimos de um aluno")
    public ResponseEntity<Page<LoanResponseDTO>> getLoansByStudent(
            @PathVariable String matricula,
            Pageable pageable) {
        return ResponseEntity.ok(loanService.getLoansByStudent(matricula, pageable));
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Empréstimos atrasados", description = "Retorna empréstimos com devolução pendente")
    public ResponseEntity<Page<LoanResponseDTO>> getOverdueLoans(Pageable pageable) {
        return ResponseEntity.ok(loanService.getOverdueLoans(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Buscar empréstimo", description = "Retorna detalhes de um empréstimo")
    public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable UUID id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Registrar empréstimo", description = "Cria novo empréstimo")
    public ResponseEntity<LoanResponseDTO> createLoan(@Valid @RequestBody LoanRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.createLoan(request));
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Registrar devolução", description = "Processa devolução de livro")
    public ResponseEntity<LoanResponseDTO> returnBook(
            @PathVariable UUID id,
            @Valid @RequestBody LoanReturnDTO request) {
        return ResponseEntity.ok(loanService.returnBook(id, request));
    }

    @PostMapping("/{id}/renew")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or @securityService.isLoanOwner(#id)")
    @Operation(summary = "Renovar empréstimo", description = "Estende prazo de devolução")
    public ResponseEntity<LoanResponseDTO> renewLoan(@PathVariable UUID id) {
        return ResponseEntity.ok(loanService.renewLoan(id));
    }

    @GetMapping("/{id}/fine")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Calcular multa", description = "Calcula valor da multa atual")
    public ResponseEntity<BigDecimal> calculateFine(@PathVariable UUID id) {
        return ResponseEntity.ok(loanService.calculateFine(id));
    }
}
```

### 6. ReservationController

```java
package com.wisely.library.controller;

import com.wisely.library.dto.request.ReservationRequestDTO;
import com.wisely.library.dto.response.ReservationResponseDTO;
import com.wisely.library.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reservas", description = "Gerenciamento de fila de reservas")
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping("/book/{isbn}/queue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Fila de reservas", description = "Retorna fila ordenada por livro")
    public ResponseEntity<List<ReservationResponseDTO>> getQueueByBook(@PathVariable String isbn) {
        return ResponseEntity.ok(reservationService.getQueueByBook(isbn));
    }

    @GetMapping("/student/{matricula}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or @securityService.isCurrentStudent(#matricula)")
    @Operation(summary = "Reservas por aluno", description = "Retorna reservas de um aluno")
    public ResponseEntity<Page<ReservationResponseDTO>> getReservationsByStudent(
            @PathVariable String matricula,
            Pageable pageable) {
        return ResponseEntity.ok(reservationService.getReservationsByStudent(matricula, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or @securityService.isReservationOwner(#id)")
    @Operation(summary = "Buscar reserva", description = "Retorna detalhes de uma reserva")
    public ResponseEntity<ReservationResponseDTO> getReservationById(@PathVariable UUID id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'STUDENT')")
    @Operation(summary = "Criar reserva", description = "Adiciona aluno à fila de reserva")
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @Valid @RequestBody ReservationRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.createReservation(request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or @securityService.isReservationOwner(#id)")
    @Operation(summary = "Cancelar reserva", description = "Remove reserva e reorganiza fila")
    public ResponseEntity<Void> cancelReservation(@PathVariable UUID id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }
}
```

### 7. ReportController

```java
package com.wisely.library.controller;

import com.wisely.library.dto.response.DashboardStatsDTO;
import com.wisely.library.dto.response.ReportDTO;
import com.wisely.library.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Relatórios", description = "Estatísticas e relatórios do sistema")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Estatísticas do dashboard", description = "Retorna KPIs para o dashboard")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(reportService.getDashboardStats());
    }

    @GetMapping("/loans")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Relatório de empréstimos", description = "Retorna estatísticas de empréstimos")
    public ResponseEntity<ReportDTO> getLoansReport(
            @Parameter(description = "Data inicial")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Data final")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportService.getLoansReport(startDate, endDate));
    }

    @GetMapping("/books/most-loaned")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Livros mais emprestados", description = "Top livros mais lidos")
    public ResponseEntity<ReportDTO> getMostLoanedBooks(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reportService.getMostLoanedBooks(limit));
    }

    @GetMapping("/students/most-active")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Alunos mais ativos", description = "Top alunos com mais empréstimos")
    public ResponseEntity<ReportDTO> getMostActiveStudents(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reportService.getMostActiveStudents(limit));
    }

    @GetMapping("/fines")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Relatório de multas", description = "Estatísticas financeiras")
    public ResponseEntity<ReportDTO> getFinesReport() {
        return ResponseEntity.ok(reportService.getFinesReport());
    }
}
```

## Checklist de Validação

- [ ] Todos os controllers têm `@RestController` e `@RequestMapping`
- [ ] Documentação OpenAPI com `@Operation` e `@ApiResponses`
- [ ] Segurança configurada com `@SecurityRequirement`
- [ ] Validação de entrada com `@Valid`
- [ ] Autorização com `@PreAuthorize`
- [ ] Paginação com `Pageable`
- [ ] Códigos HTTP apropriados (200, 201, 204, 400, 401, 403, 404)

## 🎯 PROMPT PARA AGENTE

```
Implemente os controllers REST para o sistema WISELY Library.

REGRAS:
1. Crie controllers em com.wisely.library.controller
2. Use @RestController e @RequestMapping com prefixo /api
3. Documente TODOS os endpoints com OpenAPI (@Operation, @ApiResponses)
4. Configure segurança com @SecurityRequirement(name = "bearerAuth")
5. Use @PreAuthorize para controle de acesso por roles
6. Use @Valid para validação de DTOs
7. Retorne ResponseEntity com códigos HTTP apropriados

CONTROLLERS A IMPLEMENTAR:
1. AuthController - /api/auth (login, refresh, logout)
2. UserController - /api/users (CRUD, ativar/desativar)
3. StudentController - /api/students (CRUD alunos)
4. BookController - /api/books (CRUD livros, busca)
5. LoanController - /api/loans (emprestar, devolver, renovar)
6. ReservationController - /api/reservations (fila, cancelar)
7. ReportController - /api/reports (estatísticas)
8. SettingsController - /api/settings (configurações)

Forneça:
- Código completo de cada controller
- Configuração OpenAPI (OpenApiConfig.java)
- DTOs de request/response necessários
```
