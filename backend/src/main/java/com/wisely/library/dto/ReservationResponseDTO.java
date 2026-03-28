package com.wisely.library.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ReservationResponseDTO {
    private UUID id;
    private String alunoMatricula;
    private String alunoNome;
    private String livroIsbn;
    private String livroTitulo;
    private Integer posicaoFila;
    private String status;
    private LocalDateTime dataReserva;
    private LocalDate dataExpiracao;
    private LocalDateTime notificadoEm;
}
