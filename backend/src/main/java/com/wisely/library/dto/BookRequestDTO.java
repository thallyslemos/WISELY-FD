package com.wisely.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class BookRequestDTO {
    
    @NotBlank(message = "ISBN é obrigatório")
    @Size(max = 13, message = "ISBN deve ter no máximo 13 caracteres")
    private String isbn;
    
    private UUID categoriaId;
    
    @NotBlank(message = "Título é obrigatório")
    @Size(max = 200, message = "Título deve ter no máximo 200 caracteres")
    private String titulo;
    
    @Size(max = 200, message = "Subtítulo deve ter no máximo 200 caracteres")
    private String subtitulo;
    
    @NotBlank(message = "Autor é obrigatório")
    @Size(max = 100, message = "Autor deve ter no máximo 100 caracteres")
    private String autor;
    
    @Size(max = 300, message = "Co-autores deve ter no máximo 300 caracteres")
    private String coAutores;
    
    @Size(max = 100, message = "Editora deve ter no máximo 100 caracteres")
    private String editora;
    
    private Integer anoPublicacao;
    private String edicao;
    private String genero;
    private String idioma = "Português";
    private String sinopse;
    private String palavrasChave;
    private String capaUrl;
    private String localizacao;
    private Integer quantidadeExemplares = 1;
}
