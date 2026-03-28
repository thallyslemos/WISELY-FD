package com.wisely.library.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class StudentResponseDTO {
    private String matricula;
    private String nome;
    private String cpf;
    private String email;
    private String telefone;
    private LocalDate dataNascimento;
    private String endereco;
    private String curso;
    private String status;
    private LocalDateTime createdAt;
    private Long emprestimosAtivos;
}
