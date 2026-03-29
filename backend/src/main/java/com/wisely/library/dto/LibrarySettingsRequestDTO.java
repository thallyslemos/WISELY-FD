package com.wisely.library.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LibrarySettingsRequestDTO {
    
    @NotNull
    @Min(1)
    private Integer diasEmprestimo;
    
    @NotNull
    @Min(0)
    private BigDecimal taxaMultaDiaria;
    
    @NotNull
    @Min(1)
    private Integer maxEmprestimosPorAluno;
    
    @NotNull
    @Min(0)
    private Integer maxRenovacoes;
    
    @NotNull
    @Min(1)
    private Integer maxReservasPorLivro;
    
    @NotNull
    @Min(1)
    private Integer diasParaReserva;
    
    private String horarioFuncionamento;
    private String emailNotificacoes;
}
