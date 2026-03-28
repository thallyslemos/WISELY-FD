package com.wisely.library.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @Column(name = "isbn", length = 13)
    private String isbn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", foreignKey = @ForeignKey(name = "fk_book_category"))
    private Category category;

    @NotBlank
    @Size(max = 200)
    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Size(max = 200)
    @Column(name = "subtitulo", length = 200)
    private String subtitulo;

    @NotBlank
    @Size(max = 100)
    @Column(name = "autor", nullable = false, length = 100)
    private String autor;

    @Size(max = 300)
    @Column(name = "co_autores", length = 300)
    private String coAutores;

    @Size(max = 100)
    @Column(name = "editora", length = 100)
    private String editora;

    @Column(name = "ano_publicacao")
    private Integer anoPublicacao;

    @Size(max = 20)
    @Column(name = "edicao", length = 20)
    private String edicao;

    @Size(max = 50)
    @Column(name = "genero", length = 50)
    private String genero;

    @Size(max = 30)
    @Column(name = "idioma", length = 30)
    @Builder.Default
    private String idioma = "Português";

    @Column(name = "total_exemplares", nullable = false)
    @Builder.Default
    private Integer totalExemplares = 0;

    @Column(name = "exemplares_disponiveis", nullable = false)
    @Builder.Default
    private Integer exemplaresDisponiveis = 0;

    @Column(name = "sinopse", columnDefinition = "TEXT")
    private String sinopse;

    @Size(max = 500)
    @Column(name = "palavras_chave", length = 500)
    private String palavrasChave;

    @Size(max = 500)
    @Column(name = "capa_url", length = 500)
    private String capaUrl;

    @Size(max = 50)
    @Column(name = "localizacao", length = 50)
    private String localizacao;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    @Builder.Default
    private List<BookCopy> copies = new ArrayList<>();

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Loan> loans = new ArrayList<>();

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();
}
