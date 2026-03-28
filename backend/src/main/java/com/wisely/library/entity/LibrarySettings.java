package com.wisely.library.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "library_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LibrarySettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "dias_emprestimo", nullable = false)
    @Builder.Default
    private Integer diasEmprestimo = 14;

    @Column(name = "max_emprestimos_por_aluno", nullable = false)
    @Builder.Default
    private Integer maxEmprestimosPorAluno = 3;

    @Column(name = "taxa_multa_diaria", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal taxaMultaDiaria = BigDecimal.valueOf(1.00);

    @Column(name = "max_reservas_por_livro", nullable = false)
    @Builder.Default
    private Integer maxReservasPorLivro = 5;

    @Column(name = "max_renovacoes", nullable = false)
    @Builder.Default
    private Integer maxRenovacoes = 2;

    @Column(name = "dias_para_reserva", nullable = false)
    @Builder.Default
    private Integer diasParaReserva = 7;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "horario_funcionamento", columnDefinition = "jsonb")
    private String horarioFuncionamento;

    @Column(name = "email_notificacoes", length = 255)
    private String emailNotificacoes;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", foreignKey = @ForeignKey(name = "fk_settings_updated_by"))
    private User updatedBy;
}
