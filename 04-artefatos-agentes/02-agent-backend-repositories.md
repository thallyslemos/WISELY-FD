# 🤖 AGENTE: Backend - Repositórios Spring Data JPA

## Contexto
Você é um desenvolvedor Java especialista em Spring Data JPA. Sua tarefa é implementar os repositórios para acesso a dados do sistema WISELY.

## Arquivos de Referência
- Entidades: Implementadas pelo Agente 01
- DDL: `/01-modelagem-dados/02-ddl-script.sql`

## Tecnologias
- Java 17
- Spring Data JPA
- Hibernate 6.4.x
- QueryDSL (opcional para queries complexas)

## Estrutura do Projeto
```
backend/
├── src/main/java/com/wisely/library/
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── RoleRepository.java
│   │   ├── StudentRepository.java
│   │   ├── BookRepository.java
│   │   ├── BookCopyRepository.java
│   │   ├── LoanRepository.java
│   │   ├── ReservationRepository.java
│   │   ├── CategoryRepository.java
│   │   └── LibrarySettingsRepository.java
│   └── repository/custom/
│       ├── BookRepositoryCustom.java
│       ├── BookRepositoryImpl.java
│       └── ...
```

## Tarefa

Implemente os repositórios Spring Data JPA com métodos de consulta customizados.

### 1. UserRepository (Exemplo Completo)

```java
package com.wisely.library.repository;

import com.wisely.library.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // Busca por username
    Optional<User> findByUsername(String username);

    // Busca por email
    Optional<User> findByEmail(String email);

    // Verifica se username existe
    boolean existsByUsername(String username);

    // Verifica se email existe
    boolean existsByEmail(String email);

    // Busca usuários ativos
    Page<User> findByActiveTrue(Pageable pageable);

    // Busca usuários por role
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    Page<User> findByRoleName(@Param("roleName") String roleName, Pageable pageable);

    // Atualiza último login
    @Modifying
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") UUID userId, @Param("lastLogin") LocalDateTime lastLogin);

    // Busca com paginação e filtros
    @Query("SELECT u FROM User u WHERE " +
           "(:search IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:active IS NULL OR u.active = :active)")
    Page<User> findWithFilters(@Param("search") String search, 
                                @Param("active") Boolean active, 
                                Pageable pageable);
}
```

### 2. StudentRepository

```java
package com.wisely.library.repository;

import com.wisely.library.entity.Student;
import com.wisely.library.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, String> {

    // Busca por CPF
    Optional<Student> findByCpf(String cpf);

    // Busca por email
    Optional<Student> findByEmail(String email);

    // Busca por user_id
    Optional<Student> findByUserId(UUID userId);

    // Busca por status
    Page<Student> findByStatus(StudentStatus status, Pageable pageable);

    // Busca com filtros
    @Query("SELECT s FROM Student s WHERE " +
           "(:search IS NULL OR LOWER(s.nome) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "s.matricula LIKE CONCAT('%', :search, '%') OR " +
           "s.cpf LIKE CONCAT('%', :search, '%')) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:curso IS NULL OR LOWER(s.curso) LIKE LOWER(CONCAT('%', :curso, '%')))")
    Page<Student> findWithFilters(@Param("search") String search,
                                   @Param("status") StudentStatus status,
                                   @Param("curso") String curso,
                                   Pageable pageable);

    // Verifica se aluno tem empréstimos ativos
    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.student.matricula = :matricula AND l.status = 'ATIVO'")
    boolean hasActiveLoans(@Param("matricula") String matricula);

    // Conta empréstimos ativos do aluno
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.student.matricula = :matricula AND l.status = 'ATIVO'")
    long countActiveLoans(@Param("matricula") String matricula);
}
```

### 3. BookRepository

```java
package com.wisely.library.repository;

import com.wisely.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, String> {

    // Busca por título (contém)
    Page<Book> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);

    // Busca por autor (contém)
    Page<Book> findByAutorContainingIgnoreCase(String autor, Pageable pageable);

    // Busca por categoria
    Page<Book> findByCategoryId(UUID categoryId, Pageable pageable);

    // Busca com disponibilidade
    Page<Book> findByExemplaresDisponiveisGreaterThan(int minDisponiveis, Pageable pageable);

    // Busca completa com filtros
    @Query("SELECT b FROM Book b WHERE " +
           "(:search IS NULL OR LOWER(b.titulo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(b.autor) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "b.isbn LIKE CONCAT('%', :search, '%')) AND " +
           "(:categoryId IS NULL OR b.category.id = :categoryId) AND " +
           "(:disponivel IS NULL OR (b.exemplaresDisponiveis > 0) = :disponivel)")
    Page<Book> findWithFilters(@Param("search") String search,
                                @Param("categoryId") UUID categoryId,
                                @Param("disponivel") Boolean disponivel,
                                Pageable pageable);

    // Busca por palavras-chave (full-text)
    @Query(value = "SELECT * FROM books WHERE to_tsvector('portuguese', palavras_chave) @@ plainto_tsquery('portuguese', :query)", nativeQuery = true)
    List<Book> searchByKeywords(@Param("query") String query);

    // Atualiza contagem de disponíveis
    @Modifying
    @Query("UPDATE Book b SET b.exemplaresDisponiveis = b.exemplaresDisponiveis + :delta WHERE b.isbn = :isbn")
    void updateDisponiveis(@Param("isbn") String isbn, @Param("delta") int delta);

    // Livros mais emprestados
    @Query("SELECT b, COUNT(l) as loanCount FROM Book b LEFT JOIN Loan l ON b.isbn = l.book.isbn " +
           "GROUP BY b ORDER BY loanCount DESC")
    Page<Object[]> findMostLoaned(Pageable pageable);
}
```

### 4. BookCopyRepository

```java
package com.wisely.library.repository;

import com.wisely.library.entity.BookCopy;
import com.wisely.library.enums.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookCopyRepository extends JpaRepository<BookCopy, UUID> {

    // Busca por código de barras
    Optional<BookCopy> findByCodigoBarras(String codigoBarras);

    // Busca exemplares disponíveis de um livro
    List<BookCopy> findByBookIsbnAndStatus(String isbn, CopyStatus status);

    // Busca todos os exemplares de um livro
    List<BookCopy> findByBookIsbn(String isbn);

    // Conta exemplares por status
    long countByBookIsbnAndStatus(String isbn, CopyStatus status);

    // Atualiza status do exemplar
    @Modifying
    @Query("UPDATE BookCopy bc SET bc.status = :status WHERE bc.id = :id")
    void updateStatus(@Param("id") UUID id, @Param("status") CopyStatus status);
}
```

### 5. LoanRepository (Complexo)

```java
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
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {

    // Busca empréstimos por aluno
    Page<Loan> findByStudentMatricula(String matricula, Pageable pageable);

    // Busca empréstimos ativos por aluno
    List<Loan> findByStudentMatriculaAndStatus(String matricula, LoanStatus status);

    // Busca empréstimos por livro
    Page<Loan> findByBookIsbn(String isbn, Pageable pageable);

    // Busca empréstimos ativos
    Page<Loan> findByStatus(LoanStatus status, Pageable pageable);

    // Busca empréstimos atrasados
    @Query("SELECT l FROM Loan l WHERE l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE")
    List<Loan> findOverdueLoans();

    // Busca empréstimos atrasados com paginação
    @Query("SELECT l FROM Loan l WHERE l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE")
    Page<Loan> findOverdueLoansPageable(Pageable pageable);

    // Conta empréstimos ativos do aluno
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.student.matricula = :matricula AND l.status = 'ATIVO'")
    long countActiveByStudent(@Param("matricula") String matricula);

    // Busca empréstimos com filtros
    @Query("SELECT l FROM Loan l WHERE " +
           "(:matricula IS NULL OR l.student.matricula = :matricula) AND " +
           "(:isbn IS NULL OR l.book.isbn = :isbn) AND " +
           "(:status IS NULL OR l.status = :status) AND " +
           "(:atrasado IS NULL OR (l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE) = :atrasado)")
    Page<Loan> findWithFilters(@Param("matricula") String matricula,
                                @Param("isbn") String isbn,
                                @Param("status") LoanStatus status,
                                @Param("atrasado") Boolean atrasado,
                                Pageable pageable);

    // Atualiza multa
    @Modifying
    @Query("UPDATE Loan l SET l.valorMulta = :valor WHERE l.id = :loanId")
    void updateMulta(@Param("loanId") UUID loanId, @Param("valor") BigDecimal valor);

    // Marca como devolvido
    @Modifying
    @Query("UPDATE Loan l SET l.status = 'DEVOLVIDO', l.dataDevolucaoEfetiva = CURRENT_TIMESTAMP WHERE l.id = :loanId")
    void markAsReturned(@Param("loanId") UUID loanId);

    // Renova empréstimo
    @Modifying
    @Query("UPDATE Loan l SET l.dataDevolucaoPrevista = :novaData, l.renovacoes = l.renovacoes + 1, l.status = 'RENOVADO' WHERE l.id = :loanId")
    void renewLoan(@Param("loanId") UUID loanId, @Param("novaData") LocalDate novaData);

    // Estatísticas para dashboard
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = 'ATIVO'")
    long countActiveLoans();

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = 'ATIVO' AND l.dataDevolucaoPrevista < CURRENT_DATE")
    long countOverdueLoans();

    @Query("SELECT SUM(l.valorMulta) FROM Loan l WHERE l.statusMulta = 'PENDENTE'")
    BigDecimal sumPendingFines();
}
```

### 6. ReservationRepository

```java
package com.wisely.library.repository;

import com.wisely.library.entity.Reservation;
import com.wisely.library.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    // Busca reservas por aluno
    Page<Reservation> findByStudentMatricula(String matricula, Pageable pageable);

    // Busca reservas por livro
    List<Reservation> findByBookIsbn(String isbn);

    // Busca reservas ativas por livro ordenadas por posição
    List<Reservation> findByBookIsbnAndStatusOrderByPosicaoFilaAsc(String isbn, ReservationStatus status);

    // Busca primeira posição da fila
    Optional<Reservation> findFirstByBookIsbnAndStatusOrderByPosicaoFilaAsc(String isbn, ReservationStatus status);

    // Conta reservas ativas por livro
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.book.isbn = :isbn AND r.status = 'ATIVA'")
    long countActiveByBook(@Param("isbn") String isbn);

    // Verifica se aluno já tem reserva ativa para o livro
    boolean existsByStudentMatriculaAndBookIsbnAndStatus(String matricula, String isbn, ReservationStatus status);

    // Busca reservas expiradas
    @Query("SELECT r FROM Reservation r WHERE r.status = 'ATIVA' AND r.dataExpiracao < CURRENT_DATE")
    List<Reservation> findExpiredReservations();

    // Atualiza posições da fila (decrementa após atendimento/cancelamento)
    @Modifying
    @Query("UPDATE Reservation r SET r.posicaoFila = r.posicaoFila - 1 " +
           "WHERE r.book.isbn = :isbn AND r.status = 'ATIVA' AND r.posicaoFila > :posicao")
    void updateQueuePositions(@Param("isbn") String isbn, @Param("posicao") int posicao);

    // Marca como atendida
    @Modifying
    @Query("UPDATE Reservation r SET r.status = 'ATENDIDA' WHERE r.id = :id")
    void markAsAttended(@Param("id") UUID id);

    // Estatísticas
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = 'ATIVA'")
    long countActiveReservations();
}
```

### 7. CategoryRepository

```java
package com.wisely.library.repository;

import com.wisely.library.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findByNome(String nome);

    boolean existsByNome(String nome);
}
```

### 8. LibrarySettingsRepository

```java
package com.wisely.library.repository;

import com.wisely.library.entity.LibrarySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LibrarySettingsRepository extends JpaRepository<LibrarySettings, UUID> {

    // Busca configurações atuais (único registro)
    @Query("SELECT ls FROM LibrarySettings ls ORDER BY ls.updatedAt DESC")
    Optional<LibrarySettings> findCurrentSettings();
}
```

## Checklist de Validação

- [ ] Todos os repositórios estendem `JpaRepository<Entity, ID>`
- [ ] Métodos de consulta seguem convenção de nomes do Spring Data
- [ ] Queries JPQL usam `@Query` com `@Param`
- [ ] Queries de modificação usam `@Modifying`
- [ ] Paginação usa `Pageable` e retorna `Page<T>`
- [ ] Métodos de busca retornam `Optional<T>` quando apropriado
- [ ] Anotação `@Repository` está presente

## 🎯 PROMPT PARA AGENTE

```
Implemente os repositórios Spring Data JPA para o sistema WISELY Library.

REGRAS:
1. Crie interfaces no pacote com.wisely.library.repository
2. Estenda JpaRepository<Entity, ID> para cada entidade
3. Implemente métodos de consulta customizados conforme necessário
4. Use @Query para queries JPQL complexas
5. Use @Param para nomear parâmetros
6. Use @Modifying para queries de UPDATE/DELETE
7. Retorne Optional<T> para buscas por ID único
8. Use Pageable para paginação

REPOSITÓRIOS A IMPLEMENTAR:
1. UserRepository - busca por username, email, filtros
2. RoleRepository, PermissionRepository
3. StudentRepository - busca por CPF, filtros, contagem de empréstimos
4. BookRepository - busca por título, autor, filtros avançados
5. BookCopyRepository - busca por código de barras, status
6. LoanRepository - empréstimos atrasados, filtros, estatísticas
7. ReservationRepository - fila ordenada, reservas expiradas
8. CategoryRepository, LibrarySettingsRepository

Forneça o código completo de cada interface.
```
