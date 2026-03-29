package com.wisely.library.unit.service;

import com.wisely.library.dto.LoanRequestDTO;
import com.wisely.library.dto.LoanResponseDTO;
import com.wisely.library.entity.*;
import com.wisely.library.enums.*;
import com.wisely.library.exception.BusinessException;
import com.wisely.library.repository.*;
import com.wisely.library.service.impl.LoanServiceImpl;
import com.wisely.library.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import com.wisely.library.exception.ResourceNotFoundException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("LoanService - Regras de Empréstimo")
@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;
    
    @Mock
    private StudentRepository studentRepository;
    
    @Mock
    private BookCopyRepository bookCopyRepository;
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private LibrarySettingsRepository settingsRepository;
    
    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private Student activeStudent;
    private Student suspendedStudent;
    private LibrarySettings settings;

    @BeforeEach
    void setUp() {
        activeStudent = TestDataFactory.createStudent("2024001", "João Silva", StudentStatus.ATIVO);
        suspendedStudent = TestDataFactory.createStudent("2024002", "Maria Suspenso", StudentStatus.SUSPENSO);
        settings = TestDataFactory.createLibrarySettings();
    }

    @Test
    @DisplayName("Deve falhar ao criar empréstimo para aluno suspenso")
    void shouldFailWhenStudentIsSuspended() {
        // Given
        LoanRequestDTO request = new LoanRequestDTO();
        request.setAlunoMatricula("2024002");
        request.setLivroIsbn("9788575226329");
        
        when(studentRepository.findById("2024002")).thenReturn(Optional.of(suspendedStudent));

        // When & Then
        assertThatThrownBy(() -> loanService.createLoan(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não está ativo");
        
        verify(loanRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve falhar ao criar empréstimo quando aluno não existe")
    void shouldFailWhenStudentNotFound() {
        // Given
        LoanRequestDTO request = new LoanRequestDTO();
        request.setAlunoMatricula("9999999");
        request.setLivroIsbn("9788575226329");
        
        when(studentRepository.findById("9999999")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> loanService.createLoan(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("não encontrado");
    }

    @Test
    @DisplayName("Deve calcular multa corretamente para devolução atrasada")
    void shouldCalculateFineForOverdueReturn() {
        // Given
        Book book = TestDataFactory.createBook();
        BookCopy copy = TestDataFactory.createBookCopy(book);
        Loan overdueLoan = TestDataFactory.createOverdueLoan(activeStudent, copy, 5);
        overdueLoan.setValorMulta(BigDecimal.ZERO);
        overdueLoan.setStatusMulta(FineStatus.PAGO);
        
        when(loanRepository.findById(any(UUID.class))).thenReturn(Optional.of(overdueLoan));
        when(settingsRepository.findCurrentSettings()).thenReturn(Optional.of(settings));
        when(loanRepository.save(any(Loan.class))).thenReturn(overdueLoan);

        // When
        loanService.returnBook(overdueLoan.getId(), null);

        // Then
        assertThat(overdueLoan.getValorMulta()).isEqualTo(new BigDecimal("5.00"));
        assertThat(overdueLoan.getStatusMulta()).isEqualTo(FineStatus.PENDENTE);
    }

    @Test
    @DisplayName("Deve falhar ao renovar empréstimo quando atingiu limite de renovações")
    void shouldFailRenewalWhenMaxRenewalsReached() {
        // Given
        Book book = TestDataFactory.createBook();
        BookCopy copy = TestDataFactory.createBookCopy(book);
        Loan loan = TestDataFactory.createLoan(activeStudent, copy);
        loan.setRenovacoes(2); // Limite máximo
        
        when(loanRepository.findById(any(UUID.class))).thenReturn(Optional.of(loan));
        when(settingsRepository.findCurrentSettings()).thenReturn(Optional.of(settings));

        // When & Then
        assertThatThrownBy(() -> loanService.renewLoan(loan.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("renovações");
    }

    @Test
    @DisplayName("Deve falhar ao renovar empréstimo que não existe")
    void shouldFailRenewalWhenLoanNotFound() {
        // Given
        UUID nonExistentLoanId = UUID.randomUUID();
        
        when(loanRepository.findById(nonExistentLoanId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> loanService.renewLoan(nonExistentLoanId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("não encontrado");
    }
}
