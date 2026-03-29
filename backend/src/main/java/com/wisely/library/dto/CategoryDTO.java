package com.wisely.library.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class CategoryDTO {
    private UUID id;
    private String nome;
    private String descricao;
    private String cor;
}
