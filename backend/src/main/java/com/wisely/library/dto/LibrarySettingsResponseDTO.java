package com.wisely.library.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class LibrarySettingsResponseDTO {
    private UUID id;
    private Integer diasEmprestimo;
    private BigDecimal taxaMultaDiaria;
    private Integer maxEmprestimosPorAluno;
    private Integer maxRenovacoes;
    private Integer maxReservasPorLivro;
    private Integer diasParaReserva;
    private String horarioFuncionamento;
    private String emailNotificacoes;
    private LocalDateTime updatedAt;
}
