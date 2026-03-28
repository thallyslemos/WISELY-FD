package com.wisely.library.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardStatsDTO {
    private Long totalLivros;
    private Long totalAlunos;
    private Long emprestimosAtivos;
    private Long emprestimosAtrasados;
    private BigDecimal multasPendentes;
    private List<LoanResponseDTO> emprestimosAtrasadosLista;
    private List<BookLoanCountDTO> livrosMaisEmprestados;
}
