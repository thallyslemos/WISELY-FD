package com.wisely.library.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReservationRequestDTO {
    
    @NotBlank(message = "Matrícula do aluno é obrigatória")
    private String alunoMatricula;
    
    @NotBlank(message = "ISBN do livro é obrigatório")
    private String livroIsbn;
}
