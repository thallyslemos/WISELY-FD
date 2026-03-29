package com.wisely.library.controller;

import com.wisely.library.dto.ReservationRequestDTO;
import com.wisely.library.dto.ReservationResponseDTO;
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

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Listar reservas", description = "Retorna lista paginada de reservas")
    public ResponseEntity<Page<ReservationResponseDTO>> getAllReservations(Pageable pageable) {
        return ResponseEntity.ok(reservationService.getAllReservations(pageable));
    }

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
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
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
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Cancelar reserva", description = "Remove reserva e reorganiza fila")
    public ResponseEntity<Void> cancelReservation(@PathVariable UUID id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Cancelar reserva", description = "Remove reserva e reorganiza fila")
    public ResponseEntity<Void> cancelReservationPost(@PathVariable UUID id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }
}
