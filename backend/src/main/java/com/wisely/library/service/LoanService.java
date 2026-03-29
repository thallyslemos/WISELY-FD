package com.wisely.library.service;

import com.wisely.library.dto.LoanRequestDTO;
import com.wisely.library.dto.LoanResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;

public interface LoanService {
    LoanResponseDTO createLoan(LoanRequestDTO request);
    LoanResponseDTO returnBook(UUID loanId, String observacoes);
    LoanResponseDTO renewLoan(UUID loanId);
    LoanResponseDTO getLoanById(UUID id);
    Page<LoanResponseDTO> getAllLoans(Pageable pageable);
    Page<LoanResponseDTO> getLoansByStudent(String matricula, Pageable pageable);
    Page<LoanResponseDTO> getOverdueLoans(Pageable pageable);
    BigDecimal calculateFine(UUID loanId);
}
