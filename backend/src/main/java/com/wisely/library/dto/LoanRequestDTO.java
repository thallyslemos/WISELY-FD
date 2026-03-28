package com.wisely.library.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class LoanRequestDTO {
    
    @NotBlank(message = "Matrícula do aluno é obrigatória")
    private String alunoMatricula;
    
    @NotBlank(message = "ISBN do livro é obrigatório")
    private String livroIsbn;
    
    private UUID copyId;
    private UUID reservaId;
    private UUID bibliotecarioId;
}
