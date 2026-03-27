# 🤖 AGENTE: Backend - Services (Regras de Negócio)

## Contexto
Você é um desenvolvedor Java especialista em Spring Boot e arquitetura em camadas. Sua tarefa é implementar a camada de serviço com todas as regras de negócio do sistema WISELY.

## Arquivos de Referência
- Repositórios: Implementados pelo Agente 02
- Entidades: Implementadas pelo Agente 01
- DDL: `/01-modelagem-dados/02-ddl-script.sql`

## Tecnologias
- Java 17
- Spring Boot 3.2.x
- Spring Transactional
- Lombok
- MapStruct (para DTOs)
- Jakarta Validation

## Estrutura do Projeto
```
backend/
├── src/main/java/com/wisely/library/
│   ├── service/
│   │   ├── UserService.java
│   │   ├── AuthService.java
│   │   ├── StudentService.java
│   │   ├── BookService.java
│   │   ├── LoanService.java
│   │   ├── ReservationService.java
│   │   └── ReportService.java
│   ├── service/impl/
│   │   ├── UserServiceImpl.java
│   │   ├── AuthServiceImpl.java
│   │   └── ...
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   ├── mapper/
│   │   └── ...
│   └── exception/
```

## Tarefa

Implemente os services com as regras de negócio do sistema.

### 1. DTOs Necessários

#### UserRequestDTO
```java
package com.wisely.library.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class UserRequestDTO {
    @NotBlank
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank
    @Size(min = 6)
    private String password;

    @NotBlank
    @Email
    private String email;

    private Set<String> roles;
    private Boolean active = true;
}
```

#### UserResponseDTO
```java
package com.wisely.library.dto.response;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
public class UserResponseDTO {
    private UUID id;
    private String username;
    private String email;
    private Boolean active;
    private Boolean emailVerified;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
    private Set<String> roles;
}
```

### 2. AuthService (Exemplo Completo)

```java
package com.wisely.library.service;

import com.wisely.library.dto.request.LoginRequestDTO;
import com.wisely.library.dto.response.AuthResponseDTO;

public interface AuthService {
    AuthResponseDTO login(LoginRequestDTO request);
    AuthResponseDTO refreshToken(String refreshToken);
    void logout(String token);
}
```

```java
package com.wisely.library.service.impl;

import com.wisely.library.dto.request.LoginRequestDTO;
import com.wisely.library.dto.response.AuthResponseDTO;
import com.wisely.library.entity.User;
import com.wisely.library.exception.AuthenticationException;
import com.wisely.library.repository.UserRepository;
import com.wisely.library.security.JwtTokenProvider;
import com.wisely.library.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO request) {
        log.info("Tentativa de login para usuário: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new AuthenticationException("Credenciais inválidas"));

        if (!user.getActive()) {
            throw new AuthenticationException("Conta desativada");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("Credenciais inválidas");
        }

        // Atualiza último login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        log.info("Login bem-sucedido para usuário: {}", user.getUsername());

        return AuthResponseDTO.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(jwtTokenProvider.getAccessTokenExpiration())
            .username(user.getUsername())
            .email(user.getEmail())
            .roles(user.getRoles().stream().map(r -> r.getName().name()).toList())
            .build();
    }

    @Override
    public AuthResponseDTO refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new AuthenticationException("Refresh token inválido");
        }

        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AuthenticationException("Usuário não encontrado"));

        String newAccessToken = jwtTokenProvider.generateAccessToken(user);

        return AuthResponseDTO.builder()
            .accessToken(newAccessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(jwtTokenProvider.getAccessTokenExpiration())
            .username(user.getUsername())
            .email(user.getEmail())
            .roles(user.getRoles().stream().map(r -> r.getName().name()).toList())
            .build();
    }

    @Override
    public void logout(String token) {
        // Implementar blacklist de tokens se necessário
        log.info("Logout realizado para token: {}", token.substring(0, 10) + "...");
    }
}
```

### 3. LoanService (Regras de Negócio Complexas)

```java
package com.wisely.library.service;

import com.wisely.library.dto.request.LoanRequestDTO;
import com.wisely.library.dto.request.LoanReturnDTO;
import com.wisely.library.dto.response.LoanResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;

public interface LoanService {
    LoanResponseDTO createLoan(LoanRequestDTO request);
    LoanResponseDTO returnBook(UUID loanId, LoanReturnDTO request);
    LoanResponseDTO renewLoan(UUID loanId);
    LoanResponseDTO getLoanById(UUID id);
    Page<LoanResponseDTO> getAllLoans(Pageable pageable);
    Page<LoanResponseDTO> getLoansByStudent(String matricula, Pageable pageable);
    Page<LoanResponseDTO> getOverdueLoans(Pageable pageable);
    BigDecimal calculateFine(UUID loanId);
}
```

```java
package com.wisely.library.service.impl;

import com.wisely.library.dto.request.LoanRequestDTO;
import com.wisely.library.dto.request.LoanReturnDTO;
import com.wisely.library.dto.response.LoanResponseDTO;
import com.wisely.library.entity.*;
import com.wisely.library.enums.*;
import com.wisely.library.exception.*;
import com.wisely.library.mapper.LoanMapper;
import com.wisely.library.repository.*;
import com.wisely.library.service.LoanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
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
    private final LoanMapper loanMapper;

    @Override
    @Transactional
    public LoanResponseDTO createLoan(LoanRequestDTO request) {
        log.info("Criando empréstimo para aluno: {}, livro: {}", 
                 request.getAlunoMatricula(), request.getLivroIsbn());

        // 1. Validar aluno
        Student student = studentRepository.findById(request.getAlunoMatricula())
            .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        if (student.getStatus() != StudentStatus.ATIVO) {
            throw new BusinessException("Aluno não está ativo");
        }

        // 2. Validar limite de empréstimos
        LibrarySettings settings = settingsRepository.findCurrentSettings()
            .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));

        long activeLoans = loanRepository.countActiveByStudent(student.getMatricula());
        if (activeLoans >= settings.getMaxEmprestimosPorAluno()) {
            throw new BusinessException("Limite de empréstimos atingido: " + 
                settings.getMaxEmprestimosPorAluno());
        }

        // 3. Validar multas pendentes
        // Implementar verificação de multas pendentes

        // 4. Validar livro
        Book book = bookRepository.findById(request.getLivroIsbn())
            .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado"));

        if (book.getExemplaresDisponiveis() <= 0) {
            throw new BusinessException("Não há exemplares disponíveis");
        }

        // 5. Selecionar exemplar disponível
        BookCopy copy = bookCopyRepository
            .findByBookIsbnAndStatus(book.getIsbn(), CopyStatus.DISPONIVEL)
            .stream().findFirst()
            .orElseThrow(() -> new BusinessException("Nenhum exemplar disponível"));

        // 6. Verificar reserva
        Reservation reservation = null;
        if (request.getReservaId() != null) {
            reservation = reservationRepository.findById(request.getReservaId())
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada"));
            
            if (!reservation.getStudent().getMatricula().equals(student.getMatricula())) {
                throw new BusinessException("Reserva não pertence ao aluno");
            }
            
            reservationRepository.markAsAttended(reservation.getId());
        }

        // 7. Criar empréstimo
        LocalDate dataDevolucao = LocalDate.now().plusDays(settings.getDiasEmprestimo());

        Loan loan = Loan.builder()
            .student(student)
            .book(book)
            .copy(copy)
            .reservation(reservation)
            .dataEmprestimo(java.time.LocalDateTime.now())
            .dataDevolucaoPrevista(dataDevolucao)
            .status(LoanStatus.ATIVO)
            .valorMulta(BigDecimal.ZERO)
            .renovacoes(0)
            .bibliotecarioId(request.getBibliotecarioId())
            .build();

        loan = loanRepository.save(loan);

        // 8. Atualizar status do exemplar
        copy.setStatus(CopyStatus.EMPRESTADO);
        bookCopyRepository.save(copy);

        // 9. Atualizar disponíveis do livro
        book.setExemplaresDisponiveis(book.getExemplaresDisponiveis() - 1);
        bookRepository.save(book);

        log.info("Empréstimo criado com sucesso: {}", loan.getId());

        return loanMapper.toResponseDTO(loan);
    }

    @Override
    @Transactional
    public LoanResponseDTO returnBook(UUID loanId, LoanReturnDTO request) {
        log.info("Processando devolução do empréstimo: {}", loanId);

        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado"));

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
        loan.setDataDevolucaoEfetiva(java.time.LocalDateTime.now());
        loan.setObservacoes(request.getObservacoes());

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

        return loanMapper.toResponseDTO(loan);
    }

    @Override
    @Transactional
    public LoanResponseDTO renewLoan(UUID loanId) {
        log.info("Renovando empréstimo: {}", loanId);

        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado"));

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

        return loanMapper.toResponseDTO(loan);
    }

    @Override
    public BigDecimal calculateFine(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado"));

        if (loan.getDataDevolucaoPrevista().isAfter(LocalDate.now())) {
            return BigDecimal.ZERO;
        }

        LibrarySettings settings = settingsRepository.findCurrentSettings()
            .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));

        long diasAtraso = ChronoUnit.DAYS.between(loan.getDataDevolucaoPrevista(), LocalDate.now());
        
        return settings.getTaxaMultaDiaria()
            .multiply(BigDecimal.valueOf(diasAtraso))
            .setScale(2, RoundingMode.HALF_UP);
    }

    private void processarFilaReservas(String isbn) {
        reservationRepository.findFirstByBookIsbnAndStatusOrderByPosicaoFilaAsc(isbn, ReservationStatus.ATIVA)
            .ifPresent(reserva -> {
                // Notificar próximo da fila
                log.info("Notificando reserva: {}", reserva.getId());
                // Implementar envio de notificação
            });
    }

    @Override
    public LoanResponseDTO getLoanById(UUID id) {
        return loanRepository.findById(id)
            .map(loanMapper::toResponseDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado"));
    }

    @Override
    public Page<LoanResponseDTO> getAllLoans(Pageable pageable) {
        return loanRepository.findAll(pageable).map(loanMapper::toResponseDTO);
    }

    @Override
    public Page<LoanResponseDTO> getLoansByStudent(String matricula, Pageable pageable) {
        return loanRepository.findByStudentMatricula(matricula, pageable)
            .map(loanMapper::toResponseDTO);
    }

    @Override
    public Page<LoanResponseDTO> getOverdueLoans(Pageable pageable) {
        return loanRepository.findOverdueLoansPageable(pageable)
            .map(loanMapper::toResponseDTO);
    }
}
```

### 4. ReservationService (Fila Ordenada)

```java
package com.wisely.library.service.impl;

import com.wisely.library.dto.request.ReservationRequestDTO;
import com.wisely.library.dto.response.ReservationResponseDTO;
import com.wisely.library.entity.*;
import com.wisely.library.enums.*;
import com.wisely.library.exception.*;
import com.wisely.library.mapper.ReservationMapper;
import com.wisely.library.repository.*;
import com.wisely.library.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final LibrarySettingsRepository settingsRepository;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO request) {
        log.info("Criando reserva para aluno: {}, livro: {}", 
                 request.getAlunoMatricula(), request.getLivroIsbn());

        // Validar aluno
        Student student = studentRepository.findById(request.getAlunoMatricula())
            .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        // Validar livro
        Book book = bookRepository.findById(request.getLivroIsbn())
            .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado"));

        // Verificar se já tem reserva ativa
        if (reservationRepository.existsByStudentMatriculaAndBookIsbnAndStatus(
                student.getMatricula(), book.getIsbn(), ReservationStatus.ATIVA)) {
            throw new BusinessException("Aluno já possui reserva ativa para este livro");
        }

        // Verificar limite de reservas por livro
        LibrarySettings settings = settingsRepository.findCurrentSettings()
            .orElseThrow(() -> new ResourceNotFoundException("Configurações não encontradas"));

        long reservasAtivas = reservationRepository.countActiveByBook(book.getIsbn());
        if (reservasAtivas >= settings.getMaxReservasPorLivro()) {
            throw new BusinessException("Fila de reservas cheia para este livro");
        }

        // Calcular posição na fila
        int posicao = (int) reservasAtivas + 1;

        // Calcular data de expiração
        LocalDate dataExpiracao = LocalDate.now().plusDays(settings.getDiasParaReserva());

        Reservation reservation = Reservation.builder()
            .student(student)
            .book(book)
            .posicaoFila(posicao)
            .status(ReservationStatus.ATIVA)
            .dataReserva(java.time.LocalDateTime.now())
            .dataExpiracao(dataExpiracao)
            .build();

        reservation = reservationRepository.save(reservation);

        log.info("Reserva criada na posição {} da fila", posicao);

        return reservationMapper.toResponseDTO(reservation);
    }

    @Override
    @Transactional
    public void cancelReservation(UUID reservationId) {
        log.info("Cancelando reserva: {}", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada"));

        if (reservation.getStatus() != ReservationStatus.ATIVA) {
            throw new BusinessException("Reserva não está ativa");
        }

        int posicaoRemovida = reservation.getPosicaoFila();
        String isbn = reservation.getBook().getIsbn();

        reservation.setStatus(ReservationStatus.CANCELADA);
        reservationRepository.save(reservation);

        // Reorganizar fila
        reservationRepository.updateQueuePositions(isbn, posicaoRemovida);

        log.info("Reserva cancelada e fila reorganizada");
    }

    @Override
    public List<ReservationResponseDTO> getQueueByBook(String isbn) {
        return reservationRepository
            .findByBookIsbnAndStatusOrderByPosicaoFilaAsc(isbn, ReservationStatus.ATIVA)
            .stream()
            .map(reservationMapper::toResponseDTO)
            .toList();
    }

    @Override
    public ReservationResponseDTO getReservationById(UUID id) {
        return reservationRepository.findById(id)
            .map(reservationMapper::toResponseDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada"));
    }

    @Override
    public Page<ReservationResponseDTO> getReservationsByStudent(String matricula, Pageable pageable) {
        return reservationRepository.findByStudentMatricula(matricula, pageable)
            .map(reservationMapper::toResponseDTO);
    }
}
```

### 5. BookService

```java
package com.wisely.library.service.impl;

import com.wisely.library.dto.request.BookRequestDTO;
import com.wisely.library.dto.response.BookResponseDTO;
import com.wisely.library.entity.Book;
import com.wisely.library.entity.BookCopy;
import com.wisely.library.enums.CopyStatus;
import com.wisely.library.exception.ResourceNotFoundException;
import com.wisely.library.mapper.BookMapper;
import com.wisely.library.repository.BookCopyRepository;
import com.wisely.library.repository.BookRepository;
import com.wisely.library.repository.CategoryRepository;
import com.wisely.library.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final CategoryRepository categoryRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional
    public BookResponseDTO createBook(BookRequestDTO request) {
        log.info("Criando livro: {}", request.getTitulo());

        // Validar ISBN único
        if (bookRepository.existsById(request.getIsbn())) {
            throw new IllegalArgumentException("ISBN já cadastrado");
        }

        Book book = bookMapper.toEntity(request);
        
        // Validar categoria
        if (request.getCategoriaId() != null) {
            categoryRepository.findById(request.getCategoriaId())
                .ifPresent(book::setCategory);
        }

        book.setExemplaresDisponiveis(0);
        book.setTotalExemplares(0);

        book = bookRepository.save(book);

        // Criar exemplares iniciais
        if (request.getQuantidadeExemplares() > 0) {
            for (int i = 0; i < request.getQuantidadeExemplares(); i++) {
                BookCopy copy = BookCopy.builder()
                    .book(book)
                    .codigoBarras(generateBarcode(book.getIsbn(), i))
                    .status(CopyStatus.DISPONIVEL)
                    .build();
                bookCopyRepository.save(copy);
            }
            
            book.setTotalExemplares(request.getQuantidadeExemplares());
            book.setExemplaresDisponiveis(request.getQuantidadeExemplares());
            book = bookRepository.save(book);
        }

        return bookMapper.toResponseDTO(book);
    }

    private String generateBarcode(String isbn, int index) {
        return isbn + String.format("%03d", index + 1);
    }

    @Override
    public BookResponseDTO getBookByIsbn(String isbn) {
        return bookRepository.findById(isbn)
            .map(bookMapper::toResponseDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado"));
    }

    @Override
    public Page<BookResponseDTO> getAllBooks(String search, String categoryId, Boolean disponivel, Pageable pageable) {
        return bookRepository.findWithFilters(search, 
            categoryId != null ? java.util.UUID.fromString(categoryId) : null, 
            disponivel, pageable)
            .map(bookMapper::toResponseDTO);
    }

    @Override
    @Transactional
    public BookResponseDTO updateBook(String isbn, BookRequestDTO request) {
        Book book = bookRepository.findById(isbn)
            .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado"));

        bookMapper.updateEntity(book, request);
        
        if (request.getCategoriaId() != null) {
            categoryRepository.findById(request.getCategoriaId())
                .ifPresent(book::setCategory);
        }

        book = bookRepository.save(book);
        return bookMapper.toResponseDTO(book);
    }

    @Override
    @Transactional
    public void deleteBook(String isbn) {
        Book book = bookRepository.findById(isbn)
            .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado"));

        // Verificar empréstimos ativos
        // Implementar verificação

        bookRepository.delete(book);
    }
}
```

## Checklist de Validação

- [ ] Todos os services têm interface e implementação
- [ ] Métodos de escrita usam `@Transactional`
- [ ] Validações de negócio estão implementadas
- [ ] Exceções de negócio são lançadas corretamente
- [ ] Logs são gerados em operações importantes
- [ ] DTOs são usados para entrada e saída
- [ ] Mappers são usados para conversão Entity ↔ DTO

## 🎯 PROMPT PARA AGENTE

```
Implemente os services do sistema WISELY Library com todas as regras de negócio.

REGRAS:
1. Crie interfaces em com.wisely.library.service
2. Crie implementações em com.wisely.library.service.impl
3. Use @Service e @Transactional apropriadamente
4. Implemente validações de negócio completas
5. Use DTOs para entrada e saída
6. Lance exceções customizadas (BusinessException, ResourceNotFoundException)
7. Adicione logs em operações importantes
8. Use constructor injection com @RequiredArgsConstructor

SERVICES A IMPLEMENTAR:
1. AuthService - login, refresh token, logout
2. UserService - CRUD usuários, atribuir roles
3. StudentService - CRUD alunos, validações
4. BookService - CRUD livros, gestão de exemplares
5. LoanService - empréstimo, devolução, renovação, cálculo de multas
6. ReservationService - fila ordenada, cancelamento
7. ReportService - estatísticas para dashboard
8. LibrarySettingsService - configurações do sistema

Forneça:
- Interfaces de todos os services
- Implementações completas
- DTOs necessários (request/response)
- Exceções customizadas
```
