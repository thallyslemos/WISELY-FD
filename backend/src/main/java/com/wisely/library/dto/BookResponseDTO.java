package com.wisely.library.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class BookResponseDTO {
    private String isbn;
    private String titulo;
    private String autor;
    private String subtitulo;
    private String editora;
    private Integer anoPublicacao;
    private String genero;
    private String idioma;
    private Integer totalExemplares;
    private Integer exemplaresDisponiveis;
    private String sinopse;
    private String palavrasChave;
    private String capaUrl;
    private String localizacao;
    private CategoryDTO categoria;
    private LocalDateTime createdAt;
}
