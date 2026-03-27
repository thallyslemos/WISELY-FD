# 🤖 AGENTE: Backend - Entidades JPA

## Contexto
Você é um desenvolvedor Java especialista em Spring Boot e JPA. Sua tarefa é implementar as entidades do sistema WISELY - Sistema de Gerenciamento de Biblioteca.

## Arquivos de Referência
- DDL: `/01-modelagem-dados/02-ddl-script.sql`
- Arquitetura: `/02-arquitetura/01-visao-arquitetural-c4.md`

## Tecnologias
- Java 17
- Spring Boot 3.2.x
- Spring Data JPA
- Hibernate 6.4.x
- PostgreSQL 15
- Lombok
- Jakarta Validation

## Estrutura do Projeto
```
backend/
├── src/main/java/com/wisely/library/
│   ├── entity/
│   │   ├── User.java
│   │   ├── Role.java
│   │   ├── Permission.java
│   │   ├── Student.java
│   │   ├── Book.java
│   │   ├── BookCopy.java
│   │   ├── Category.java
│   │   ├── Loan.java
│   │   ├── Reservation.java
│   │   └── LibrarySettings.java
│   ├── enums/
│   │   ├── UserRole.java
│   │   ├── LoanStatus.java
│   │   ├── FineStatus.java
│   │   ├── ReservationStatus.java
│   │   ├── CopyStatus.java
│   │   ├── StudentStatus.java
│   │   └── CopyCondition.java
│   └── config/
└── src/main/resources/
```

## Tarefa

Implemente as seguintes entidades JPA seguindo estritamente o DDL fornecido:

### 1. Enums (Primeiro)
Crie todos os enums em `com.wisely.library.enums`:

```java
package com.wisely.library.enums;

public enum UserRole {
    ADMIN, LIBRARIAN, STUDENT
}

public enum LoanStatus {
    ATIVO, DEVOLVIDO, ATRASADO, RENOVADO
}

// ... outros enums
```

### 2. Entidade User (Exemplo Completo)

```java
package com.wisely.library.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank
    @Size(max = 50)
    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @NotBlank
    @Size(max = 255)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "email_verified", nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}
```

### 3. Entidades a Implementar

Implemente na seguinte ordem (devido às dependências):

1. **Role.java** - Perfil de usuário
2. **Permission.java** - Permissão granular
3. **Category.java** - Categoria de livros
4. **LibrarySettings.java** - Configurações do sistema
5. **Student.java** - Aluno (depende de User opcional)
6. **Book.java** - Livro (depende de Category)
7. **BookCopy.java** - Exemplar físico (depende de Book)
8. **Reservation.java** - Reserva (depende de Student e Book)
9. **Loan.java** - Empréstimo (depende de Student, Book, BookCopy, Reservation opcional)

### 4. Requisitos Obrigatórios

- ✅ Usar `@UuidGenerator` para IDs UUID
- ✅ Usar `@CreationTimestamp` e `@UpdateTimestamp` para auditoria
- ✅ Usar `@Builder` do Lombok
- ✅ Usar `@Enumerated(EnumType.STRING)` para enums
- ✅ Usar `@Column` com `nullable = false` onde aplicável
- ✅ Usar `@JoinColumn` com `foreignKey = @ForeignKey(name = "...")`
- ✅ Usar `@Table` com nome da tabela em minúsculas
- ✅ Adicionar validações Jakarta Validation (@NotBlank, @Size, @Email)
- ✅ Usar `BigDecimal` para valores monetários
- ✅ Usar `LocalDate` para datas sem hora
- ✅ Usar `LocalDateTime` para datas com hora

### 5. Exemplo de Relacionamento Many-to-Many

```java
@ManyToMany(fetch = FetchType.EAGER)
@JoinTable(
    name = "user_roles",
    joinColumns = @JoinColumn(name = "user_id"),
    inverseJoinColumns = @JoinColumn(name = "role_id")
)
@Builder.Default
private Set<Role> roles = new HashSet<>();
```

### 6. Exemplo de Relacionamento Many-to-One

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(
    name = "categoria_id",
    foreignKey = @ForeignKey(name = "fk_book_category")
)
private Category category;
```

## Checklist de Validação

- [ ] Todas as entidades estão no pacote `com.wisely.library.entity`
- [ ] Todos os enums estão no pacote `com.wisely.library.enums`
- [ ] Cada entidade tem `@Entity` e `@Table`
- [ ] Cada entidade tem `@Id` com gerador UUID
- [ ] Campos obrigatórios têm `nullable = false`
- [ ] Relacionamentos têm `FetchType.LAZY` (exceto quando necessário EAGER)
- [ ] Constraints de Foreign Key estão nomeadas
- [ ] Validações Jakarta estão presentes
- [ ] Lombok annotations estão corretas
- [ ] Tipos de dados correspondem ao DDL

## Saída Esperada

Arquivos Java em `src/main/java/com/wisely/library/entity/` e `src/main/java/com/wisely/library/enums/`.

---

## 🎯 PROMPT PARA AGENTE

```
Implemente as entidades JPA para o sistema WISELY Library seguindo o DDL fornecido.

REGRAS:
1. Use Java 17, Spring Boot 3.2, JPA/Hibernate
2. Todas as entidades devem usar UUID como chave primária
3. Use Lombok para reduzir boilerplate
4. Adicione validações Jakarta Validation
5. Siga estritamente os tipos de dados do DDL
6. Use FetchType.LAZY para relacionamentos
7. Nomeie todas as constraints de FK

ENTIDADES A IMPLEMENTAR (na ordem):
1. Enums: UserRole, LoanStatus, FineStatus, ReservationStatus, CopyStatus, StudentStatus, CopyCondition
2. Role, Permission, Category, LibrarySettings
3. Student, Book, BookCopy
4. Reservation, Loan

Forneça o código completo de cada arquivo Java.
```
