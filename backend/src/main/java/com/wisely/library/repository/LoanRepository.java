package com.wisely.library.repository;

import com.wisely.library.entity.Loan;
import com.wisely.library.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {

    Page<Loan> findByStudentMatricula(String matricula, Pageable pageable);

    List<Loan> findByStudentMatriculaAndStatus(String matricula, LoanStatus status);

    Page<Loan> findByBookIsbn(String isbn, Pageable pageable);

    Page<Loan> findByStatus(LoanStatus status, Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE")
    List<Loan> findOverdueLoans();

    @Query("SELECT l FROM Loan l WHERE l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE")
    Page<Loan> findOverdueLoansPageable(Pageable pageable);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.student.matricula = :matricula AND l.status = 'ATIVO'")
    long countActiveByStudent(@Param("matricula") String matricula);

    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.student.matricula = :matricula AND l.status = 'ATIVO'")
    boolean hasActiveLoans(@Param("matricula") String matricula);

    @Query("SELECT l FROM Loan l WHERE " +
           "(:matricula IS NULL OR l.student.matricula = :matricula) AND " +
           "(:isbn IS NULL OR l.book.isbn = :isbn) AND " +
           "(:status IS NULL OR l.status = :status) AND " +
           "(:atrasado IS NULL OR " +
           "(:atrasado = TRUE AND l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE) OR " +
           "(:atrasado = FALSE AND (l.status != 'ATIVO' OR l.dataDevolucaoPrevista >= CURRENT_DATE)))")
    Page<Loan> findWithFilters(@Param("matricula") String matricula,
                                @Param("isbn") String isbn,
                                @Param("status") LoanStatus status,
                                @Param("atrasado") Boolean atrasado,
                                Pageable pageable);

    @Modifying
    @Query("UPDATE Loan l SET l.valorMulta = :valor WHERE l.id = :loanId")
    void updateMulta(@Param("loanId") UUID loanId, @Param("valor") BigDecimal valor);

    @Modifying
    @Query("UPDATE Loan l SET l.status = 'DEVOLVIDO', l.dataDevolucaoEfetiva = CURRENT_TIMESTAMP WHERE l.id = :loanId")
    void markAsReturned(@Param("loanId") UUID loanId);

    @Modifying
    @Query("UPDATE Loan l SET l.dataDevolucaoPrevista = :novaData, l.renovacoes = l.renovacoes + 1, l.status = 'RENOVADO' WHERE l.id = :loanId")
    void renewLoan(@Param("loanId") UUID loanId, @Param("novaData") LocalDate novaData);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status IN ('ATIVO', 'RENOVADO')")
    long countActiveLoans();

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE")
    long countOverdueLoans();

    @Query("SELECT COALESCE(SUM(l.valorMulta), 0) FROM Loan l WHERE l.valorMulta > 0 AND (l.statusMulta = 'PENDENTE' OR l.statusMulta IS NULL)")
    BigDecimal sumPendingFines();
}
