package com.wisely.library.controller;

import com.wisely.library.dto.LoanRequestDTO;
import com.wisely.library.dto.LoanResponseDTO;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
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
            @Parameter(description = "Observações sobre a devolução") @RequestParam(required = false) String observacoes) {
        return ResponseEntity.ok(loanService.returnBook(id, observacoes));
    }

    @PostMapping("/{id}/renew")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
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
