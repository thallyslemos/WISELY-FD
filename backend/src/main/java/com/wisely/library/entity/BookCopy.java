package com.wisely.library.entity;

import com.wisely.library.enums.CopyCondition;
import com.wisely.library.enums.CopyStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "book_copies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_isbn", nullable = false, foreignKey = @ForeignKey(name = "fk_copy_book"))
    private Book book;

    @NotBlank
    @Size(max = 50)
    @Column(name = "codigo_barras", nullable = false, unique = true, length = 50)
    private String codigoBarras;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private CopyStatus status = CopyStatus.DISPONIVEL;

    @Column(name = "aquisicao_data")
    private LocalDate aquisicaoData;

    @Size(max = 30)
    @Column(name = "aquisicao_tipo", length = 30)
    private String aquisicaoTipo;

    @Column(name = "valor_aquisicao", precision = 10, scale = 2)
    private BigDecimal valorAquisicao;

    @Enumerated(EnumType.STRING)
    @Column(name = "condicao", nullable = false, length = 20)
    @Builder.Default
    private CopyCondition condicao = CopyCondition.NOVO;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "copy", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Loan> loans = new ArrayList<>();
}
