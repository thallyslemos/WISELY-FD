package com.wisely.library.service.impl;

import com.wisely.library.dto.LoanRequestDTO;
import com.wisely.library.dto.LoanResponseDTO;
import com.wisely.library.entity.*;
import com.wisely.library.enums.*;
import com.wisely.library.exception.BusinessException;
import com.wisely.library.exception.ResourceNotFoundException;
import com.wisely.library.repository.*;
import com.wisely.library.repository.UserRepository;
import com.wisely.library.service.LoanService;
import com.wisely.library.util.SortValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final ReservationRepository reservationRepository;
    private final LibrarySettingsRepository settingsRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public LoanResponseDTO createLoan(LoanRequestDTO request) {
        log.info("Criando empréstimo para aluno: {}, livro: {}", 
                request.getAlunoMatricula(), request.getLivroIsbn());

        // Validar aluno
        Student student = studentRepository.findById(request.getAlunoMatricula())
                .orElseThrow(() -> new ResourceNotFoundException("Aluno", "matrícula", request.getAlunoMatricula()));

        if (student.getStatus() != StudentStatus.ATIVO) {
            throw new BusinessException("Aluno não está ativo");
        }

        // Validar limite de empréstimos
        LibrarySettings settings = settingsRepository.findCurrentSettings()
                .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));

        long activeLoans = loanRepository.countActiveByStudent(student.getMatricula());
        if (activeLoans >= settings.getMaxEmprestimosPorAluno()) {
            throw new BusinessException("Limite de empréstimos atingido: " + 
                    settings.getMaxEmprestimosPorAluno());
        }

        // Validar livro
        Book book = bookRepository.findById(request.getLivroIsbn())
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "ISBN", request.getLivroIsbn()));

        if (book.getExemplaresDisponiveis() <= 0) {
            throw new BusinessException("Não há exemplares disponíveis");
        }

        // Selecionar exemplar disponível
        BookCopy copy = bookCopyRepository
                .findByBookIsbnAndStatus(book.getIsbn(), CopyStatus.DISPONIVEL)
                .stream().findFirst()
                .orElseThrow(() -> new BusinessException("Nenhum exemplar disponível"));

        // Verificar reserva
        Reservation reservation = null;
        if (request.getReservaId() != null) {
            reservation = reservationRepository.findById(request.getReservaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", request.getReservaId()));
            
            if (!reservation.getStudent().getMatricula().equals(student.getMatricula())) {
                throw new BusinessException("Reserva não pertence ao aluno");
            }
            
            reservationRepository.markAsAttended(reservation.getId());
        }

        // Buscar bibliotecário logado
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        
        String username;
        if (principal instanceof User) {
            username = ((User) principal).getUsername();
        } else {
            username = principal.toString();
        }
        
        User bibliotecario = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado: " + username));

        LocalDate dataDevolucao = LocalDate.now().plusDays(settings.getDiasEmprestimo());

        Loan loan = Loan.builder()
                .student(student)
                .book(book)
                .copy(copy)
                .reservation(reservation)
                .dataEmprestimo(LocalDateTime.now())
                .dataDevolucaoPrevista(dataDevolucao)
                .status(LoanStatus.ATIVO)
                .valorMulta(BigDecimal.ZERO)
                .renovacoes(0)
                .bibliotecario(bibliotecario)
                .build();

        loan = loanRepository.save(loan);

        // Atualizar status do exemplar
        copy.setStatus(CopyStatus.EMPRESTADO);
        bookCopyRepository.save(copy);

        // Atualizar disponíveis do livro
        book.setExemplaresDisponiveis(book.getExemplaresDisponiveis() - 1);
        bookRepository.save(book);

        log.info("Empréstimo criado com sucesso: {}", loan.getId());

        return toResponseDTO(loan);
    }

    @Override
    @Transactional
    public LoanResponseDTO returnBook(UUID loanId, String observacoes) {
        log.info("Processando devolução do empréstimo: {}", loanId);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", "id", loanId));

        if (loan.getStatus() != LoanStatus.ATIVO && loan.getStatus() != LoanStatus.ATRASADO) {
            throw new BusinessException("Empréstimo não está ativo");
        }

        // Calcular multa se atrasado
        BigDecimal multa = calculateFine(loanId);
        loan.setValorMulta(multa);
        
        if (multa.compareTo(BigDecimal.ZERO) > 0) {
            loan.setStatusMulta(FineStatus.PENDENTE);
        }

        // Atualizar empréstimo
        loan.setStatus(LoanStatus.DEVOLVIDO);
        loan.setDataDevolucaoEfetiva(LocalDateTime.now());
        loan.setObservacoes(observacoes);

        loan = loanRepository.save(loan);

        // Liberar exemplar
        BookCopy copy = loan.getCopy();
        copy.setStatus(CopyStatus.DISPONIVEL);
        bookCopyRepository.save(copy);

        // Atualizar disponíveis
        Book book = loan.getBook();
        book.setExemplaresDisponiveis(book.getExemplaresDisponiveis() + 1);
        bookRepository.save(book);

        // Verificar fila de reservas
        processarFilaReservas(book.getIsbn());

        log.info("Devolução processada. Multa: R$ {}", multa);

        return toResponseDTO(loan);
    }

    @Override
    @Transactional
    public LoanResponseDTO renewLoan(UUID loanId) {
        log.info("Renovando empréstimo: {}", loanId);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", "id", loanId));

        if (loan.getStatus() != LoanStatus.ATIVO) {
            throw new BusinessException("Empréstimo não está ativo");
        }

        LibrarySettings settings = settingsRepository.findCurrentSettings()
                .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));

        if (loan.getRenovacoes() >= settings.getMaxRenovacoes()) {
            throw new BusinessException("Limite de renovações atingido");
        }

        // Verificar se há reservas para o livro
        long reservas = reservationRepository.countActiveByBook(loan.getBook().getIsbn());
        if (reservas > 0) {
            throw new BusinessException("Não é possível renovar: há reservas pendentes");
        }

        LocalDate novaData = loan.getDataDevolucaoPrevista().plusDays(settings.getDiasEmprestimo());
        loan.setDataDevolucaoPrevista(novaData);
        loan.setRenovacoes(loan.getRenovacoes() + 1);
        loan.setStatus(LoanStatus.RENOVADO);

        loan = loanRepository.save(loan);

        log.info("Empréstimo renovado. Nova data: {}", novaData);

        return toResponseDTO(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateFine(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", "id", loanId));

        if (!loan.getDataDevolucaoPrevista().isBefore(LocalDate.now())) {
            return BigDecimal.ZERO;
        }

        LibrarySettings settings = settingsRepository.findCurrentSettings()
                .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));

        long diasAtraso = ChronoUnit.DAYS.between(loan.getDataDevolucaoPrevista(), LocalDate.now());
        
        return settings.getTaxaMultaDiaria()
                .multiply(BigDecimal.valueOf(diasAtraso))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponseDTO getLoanById(UUID id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", "id", id));
        return toResponseDTO(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponseDTO> getAllLoans(Pageable pageable) {
        SortValidator.validateLoanSort(pageable);
        return loanRepository.findAll(pageable).map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponseDTO> getLoansByStudent(String matricula, Pageable pageable) {
        return loanRepository.findByStudentMatricula(matricula, pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponseDTO> getOverdueLoans(Pageable pageable) {
        return loanRepository.findOverdueLoansPageable(pageable)
                .map(this::toResponseDTO);
    }

    private void processarFilaReservas(String isbn) {
        reservationRepository.findFirstByBookIsbnAndStatusOrderByPosicaoFilaAsc(isbn, ReservationStatus.ATIVA)
                .ifPresent(reserva -> {
                    log.info("Notificando reserva: {}", reserva.getId());
                    // Implementar envio de notificação
                });
    }

    private LoanResponseDTO toResponseDTO(Loan loan) {
        LoanResponseDTO dto = new LoanResponseDTO();
        dto.setId(loan.getId());
        dto.setAlunoMatricula(loan.getStudent().getMatricula());
        dto.setAlunoNome(loan.getStudent().getNome());
        dto.setLivroIsbn(loan.getBook().getIsbn());
        dto.setLivroTitulo(loan.getBook().getTitulo());
        dto.setCopyId(loan.getCopy().getId().toString());
        dto.setCodigoBarras(loan.getCopy().getCodigoBarras());
        dto.setDataEmprestimo(loan.getDataEmprestimo());
        dto.setDataDevolucaoPrevista(loan.getDataDevolucaoPrevista());
        dto.setDataDevolucaoEfetiva(loan.getDataDevolucaoEfetiva());
        dto.setStatus(loan.getStatus().name());
        dto.setValorMulta(loan.getValorMulta());
        dto.setStatusMulta(loan.getStatusMulta() != null ? loan.getStatusMulta().name() : null);
        dto.setRenovacoes(loan.getRenovacoes());
        dto.setObservacoes(loan.getObservacoes());
        return dto;
    }
}
