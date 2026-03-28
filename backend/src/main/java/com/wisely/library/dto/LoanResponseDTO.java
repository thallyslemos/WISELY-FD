package com.wisely.library.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class LoanResponseDTO {
    private UUID id;
    private String alunoMatricula;
    private String alunoNome;
    private String livroIsbn;
    private String livroTitulo;
    private String copyId;
    private String codigoBarras;
    private LocalDateTime dataEmprestimo;
    private LocalDate dataDevolucaoPrevista;
    private LocalDateTime dataDevolucaoEfetiva;
    private String status;
    private BigDecimal valorMulta;
    private String statusMulta;
    private Integer renovacoes;
    private String observacoes;
}
