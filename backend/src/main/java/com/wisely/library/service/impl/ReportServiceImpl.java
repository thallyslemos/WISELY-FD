package com.wisely.library.service.impl;

import com.wisely.library.dto.*;
import com.wisely.library.entity.Book;
import com.wisely.library.entity.Loan;
import com.wisely.library.repository.*;
import com.wisely.library.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;
    private final LoanRepository loanRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsDTO getDashboardStats() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        
        stats.setTotalLivros(bookRepository.count());
        stats.setTotalAlunos(studentRepository.count());
        stats.setEmprestimosAtivos(loanRepository.countActiveLoans());
        stats.setEmprestimosAtrasados(loanRepository.countOverdueLoans());
        stats.setMultasPendentes(loanRepository.sumPendingFines());
        
        // Empréstimos atrasados (top 5)
        List<LoanResponseDTO> overdueLoans = loanRepository.findOverdueLoansPageable(PageRequest.of(0, 5))
                .getContent().stream()
                .map(this::toLoanDTO)
                .collect(Collectors.toList());
        stats.setEmprestimosAtrasadosLista(overdueLoans);
        
        // Livros mais emprestados (top 5)
        List<BookLoanCountDTO> mostLoaned = bookRepository.findMostLoaned(PageRequest.of(0, 5))
                .getContent().stream()
                .map(obj -> BookLoanCountDTO.builder()
                        .livro(toBookDTO((Book) obj[0]))
                        .count((Long) obj[1])
                        .build())
                .collect(Collectors.toList());
        stats.setLivrosMaisEmprestados(mostLoaned);
        
        return stats;
    }

    private LoanResponseDTO toLoanDTO(Loan loan) {
        LoanResponseDTO dto = new LoanResponseDTO();
        dto.setId(loan.getId());
        dto.setAlunoMatricula(loan.getStudent().getMatricula());
        dto.setAlunoNome(loan.getStudent().getNome());
        dto.setLivroIsbn(loan.getBook().getIsbn());
        dto.setLivroTitulo(loan.getBook().getTitulo());
        dto.setDataDevolucaoPrevista(loan.getDataDevolucaoPrevista());
        dto.setValorMulta(loan.getValorMulta());
        return dto;
    }

    private BookResponseDTO toBookDTO(Book book) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setIsbn(book.getIsbn());
        dto.setTitulo(book.getTitulo());
        dto.setAutor(book.getAutor());
        return dto;
    }
}
