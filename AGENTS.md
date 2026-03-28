# AGENTS.md - WISELY Library System

> Documentação para Agentes de Código - Sistema de Gerenciamento de Biblioteca
> 
> **Idioma Principal**: Português (documentação e código em português quando aplicável)
> **Data de Geração**: 28/03/2026
> **Versão**: 1.0

---

## 1. Visão Geral do Projeto

### 1.1 O que é o WISELY?

WISELY é um **Sistema de Gerenciamento de Biblioteca** desenvolvido como projeto acadêmico para a disciplina de Frameworks de Desenvolvimento. É um sistema web completo para controle de acervo, empréstimos, reservas e gestão de usuários em bibliotecas acadêmicas.

### 1.2 Objetivos do Sistema

- Gerenciar catálogo de livros com controle de estoque por exemplar
- Controlar empréstimos com cálculo automático de multas por atraso
- Gerenciar fila de reservas ordenada por livro
- Cadastrar e gerenciar alunos e seus históricos
- Implementar segurança com autenticação JWT e autorização RBAC
- Gerar relatórios estatísticos para tomada de decisões

### 1.3 Tecnologias Utilizadas

| Camada | Tecnologia | Versão | Propósito |
|--------|------------|--------|-----------|
| **Backend** | Spring Boot | 3.2.x | Framework Java para APIs REST |
| **Backend** | Java | 17 | Linguagem principal |
| **Backend** | Spring Security | 6.2.x | Autenticação e autorização |
| **Backend** | JWT (jjwt) | 0.12.x | Tokens para autenticação stateless |
| **Backend** | Spring Data JPA | 3.2.x | Acesso a dados |
| **Backend** | Hibernate | 6.4.x | ORM |
| **Backend** | PostgreSQL | 15+ | Banco de dados relacional |
| **Backend** | Maven | 3.9.x | Gerenciamento de dependências |
| **Frontend** | Next.js | 14.x | Framework React com App Router |
| **Frontend** | React | 18.x | Biblioteca de UI |
| **Frontend** | TypeScript | 5.3.x | Tipagem estática |
| **Frontend** | Tailwind CSS | 3.4.x | Framework CSS utility-first |
| **Frontend** | shadcn/ui | latest | Componentes acessíveis |
| **Frontend** | TanStack Query | 5.24.x | Cache e estado servidor |
| **Docs** | OpenAPI | 3.0.x | Especificação da API |

---

## 2. Estrutura do Projeto

Este repositório contém **documentação e especificações** para o desenvolvimento do sistema. NÃO contém código fonte implementado.

```
WISELY-FD/
├── 01-modelagem-dados/          # Modelagem de dados e DDL
│   ├── 01-analise-modelagem.md  # Análise e gaps identificados
│   └── 02-ddl-script.sql        # Script SQL completo (PostgreSQL)
├── 02-arquitetura/              # Documentação arquitetural
│   └── 01-visao-arquitetural-c4.md  # Diagramas C4 (Níveis 1, 2, 3)
├── 03-wireframes/               # Especificação de interfaces
│   └── 01-wireframes-documentacao.md  # Wireframes e Design System
├── 04-artefatos-agentes/        # Prompts para geração de código
│   ├── 01-agent-backend-entities.md   # Entidades JPA
│   ├── 02-agent-backend-repositories.md  # Repositórios Spring Data
│   ├── 03-agent-backend-services.md      # Services (regras de negócio)
│   ├── 04-agent-backend-controllers.md   # Controllers REST
│   └── 05-agent-frontend.md              # Frontend Next.js
├── 05-api-contracts/            # Contratos de API
│   └── 01-openapi-spec.yaml     # Especificação OpenAPI 3.0 completa
├── README.md                    # Documentação principal
├── AGENTS.md                    # Este arquivo
└── Sistema de Gerenciamento de Biblioteca.md  # Documento acadêmico
```

---

## 3. Arquitetura do Sistema

### 3.1 Diagrama de Containers (C4 Nível 2)

```
┌─────────────────┐      HTTPS/JSON      ┌─────────────────────────┐
│   Navegador     │ ◄──────────────────► │  Frontend (Next.js)     │
│   (Usuário)     │                      │  - Porta: 3000          │
└─────────────────┘                      └─────────────────────────┘
                                                    │
                                                    │ HTTPS/JSON
                                                    ▼
┌─────────────────┐                      ┌─────────────────────────┐
│   PostgreSQL    │ ◄────── JDBC ───────►│  Backend (Spring Boot)  │
│   - Porta: 5432 │                      │  - Porta: 8080          │
└─────────────────┘                      │  - API REST /api/*      │
                                         └─────────────────────────┘
```

### 3.2 Arquitetura em Camadas (Backend)

```
┌─────────────────────────────────────────┐
│  Controller Layer  (REST API)           │
│  - AuthController, BookController, etc. │
├─────────────────────────────────────────┤
│  Service Layer     (Regras de Negócio)  │
│  - AuthService, LoanService, etc.       │
├─────────────────────────────────────────┤
│  Repository Layer  (Acesso a Dados)     │
│  - Spring Data JPA Repositories         │
├─────────────────────────────────────────┤
│  Entity Layer      (Modelos JPA)        │
│  - User, Book, Loan, etc.               │
├─────────────────────────────────────────┤
│  PostgreSQL 15                          │
└─────────────────────────────────────────┘
```

### 3.3 Frontend Architecture (Next.js App Router)

```
app/
├── layout.tsx              # Layout raiz com providers
├── page.tsx                # Página de login (/)
├── dashboard/page.tsx      # Dashboard principal
├── books/                  # Gestão de acervo
├── students/               # Gestão de alunos
├── loans/                  # Empréstimos
├── reservations/           # Reservas
└── settings/               # Configurações

components/
├── ui/                     # Componentes shadcn/ui
├── layout/                 # Sidebar, Header, MainLayout
├── forms/                  # Formulários reutilizáveis
└── tables/                 # Tabelas com DataTable

lib/
├── api.ts                  # Cliente Axios com interceptors
├── auth.ts                 # Funções de autenticação
└── utils.ts                # Utilidades

types/
└── index.ts                # Tipos TypeScript

contexts/
└── AuthContext.tsx         # Contexto de autenticação
```

---

## 4. Modelo de Dados

### 4.1 Principais Entidades

| Entidade | Descrição | Chave Primária |
|----------|-----------|----------------|
| `users` | Usuários do sistema (autenticação) | UUID |
| `roles` | Perfis de acesso (ADMIN, LIBRARIAN, STUDENT) | UUID |
| `students` | Alunos da biblioteca | matricula (VARCHAR) |
| `categories` | Categorias de livros | UUID |
| `books` | Catálogo de livros | ISBN (VARCHAR) |
| `book_copies` | Exemplares físicos individuais | UUID |
| `loans` | Empréstimos | UUID |
| `reservations` | Reservas em fila | UUID |
| `library_settings` | Configurações do sistema | UUID |

### 4.2 Enums do Sistema

```sql
user_role: ADMIN, LIBRARIAN, STUDENT
loan_status: ATIVO, DEVOLVIDO, ATRASADO, RENOVADO
fine_status: PENDENTE, PAGO, PERDOADO
reservation_status: ATIVA, ATENDIDA, CANCELADA, EXPIRADA
copy_status: DISPONIVEL, EMPRESTADO, RESERVADO, MANUTENCAO, PERDIDO
student_status: ATIVO, INATIVO, SUSPENSO
copy_condition: NOVO, BOM, REGULAR, RUIM
```

### 4.3 DDL

O script SQL completo está em `01-modelagem-dados/02-ddl-script.sql`. Principais características:

- Usa extensões `uuid-ossp` e `pgcrypto`
- Triggers para atualização automática de `updated_at`
- Índices para performance em buscas frequentes
- Constraints de integridade referencial
- Views para relatórios (`vw_loans_active`, `vw_books_most_loaned`, `vw_students_overdue`)
- Dados iniciais (seed) para roles, permissões e categorias

---

## 5. API REST

### 5.1 Base URL

```
Desenvolvimento: http://localhost:8080/api
Produção:        https://api.wisely.library/api
```

### 5.2 Endpoints Principais

| Método | Endpoint | Descrição | Permissão |
|--------|----------|-----------|-----------|
| POST | `/auth/login` | Autenticação | Público |
| POST | `/auth/refresh` | Renovar token | Público |
| GET | `/api/users` | Listar usuários | ADMIN |
| GET | `/api/books` | Listar livros | Qualquer role |
| POST | `/api/books` | Cadastrar livro | ADMIN, LIBRARIAN |
| GET | `/api/loans` | Listar empréstimos | ADMIN, LIBRARIAN |
| POST | `/api/loans` | Registrar empréstimo | ADMIN, LIBRARIAN |
| POST | `/api/loans/{id}/return` | Registrar devolução | ADMIN, LIBRARIAN |
| GET | `/api/reports/dashboard` | Estatísticas | ADMIN, LIBRARIAN |

### 5.3 Autenticação

A API usa **JWT (JSON Web Tokens)**:

1. Faça login em `POST /auth/login` com username/password
2. Receba `accessToken` (válido por 1 hora) e `refreshToken` (7 dias)
3. Inclua o token em todas as requisições: `Authorization: Bearer {token}`

### 5.4 Especificação OpenAPI

O contrato completo está em `05-api-contracts/01-openapi-spec.yaml`. Pode ser importado no Swagger UI ou Postman.

---

## 6. Convenções de Código

### 6.1 Java (Backend)

```java
// Nomenclatura
// - Classes: PascalCase
// - Métodos/variáveis: camelCase
// - Constantes: UPPER_SNAKE_CASE
// - Pacotes: lowercase

package com.wisely.library.entity;

@Entity
@Table(name = "users")  // snake_case para tabelas
public class User {     // PascalCase para classes
    
    @Id
    @UuidGenerator
    private UUID id;
    
    @Column(name = "username")  // snake_case para colunas
    private String username;    // camelCase para campos
    
    // Getters e Setters com Lombok
}

// Enums em UPPER_CASE
public enum LoanStatus {
    ATIVO, DEVOLVIDO, ATRASADO, RENOVADO
}
```

### 6.2 TypeScript (Frontend)

```typescript
// Interfaces em PascalCase
interface Book {
  isbn: string;
  titulo: string;
  exemplaresDisponiveis: number;
}

// Funções em camelCase
const fetchBooks = async (): Promise<Book[]> => {
  // ...
};

// Componentes em PascalCase
const BookCard: React.FC<{ book: Book }> = ({ book }) => {
  return <div>{book.titulo}</div>;
};
```

### 6.3 Banco de Dados

```sql
-- Tabelas: snake_case, plural
CREATE TABLE book_copies (
    -- Colunas: snake_case
    livro_isbn VARCHAR(13) NOT NULL,
    codigo_barras VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Índices: prefixo idx_
CREATE INDEX idx_books_titulo ON books(titulo);

-- Constraints: prefixo chk_, fk_, pk_, uk_
CONSTRAINT chk_exemplares CHECK (exemplares_disponiveis >= 0)
```

---

## 7. Padrões de Projeto

### 7.1 Backend (Spring Boot)

| Padrão | Implementação |
|--------|---------------|
| **Repository Pattern** | Interfaces estendendo `JpaRepository<Entity, ID>` |
| **DTO Pattern** | Classes `*RequestDTO` e `*ResponseDTO` |
| **Dependency Injection** | Constructor injection com `@RequiredArgsConstructor` (Lombok) |
| **Service Layer** | Interface + Implementação (`Service` e `ServiceImpl`) |
| **Mapper** | MapStruct para conversão Entity ↔ DTO |
| **Global Exception Handler** | `@ControllerAdvice` com `GlobalExceptionHandler` |

### 7.2 Frontend (Next.js)

| Padrão | Implementação |
|--------|---------------|
| **Container/Presentational** | Pages (container) + Components (presentational) |
| **Custom Hooks** | `useAuth`, `useApi` para lógica reutilizável |
| **Context API** | `AuthContext` para estado global de autenticação |
| **API Client** | Axios com interceptors para token e refresh automático |

---

## 8. Artefatos para Agentes (Prompts)

O diretório `04-artefatos-agentes/` contém prompts detalhados para geração de código:

### 8.1 Ordem de Implementação Recomendada

#### Fase 1: Backend - Fundação
1. **Entidades JPA** → Use `01-agent-backend-entities.md`
2. **Repositórios** → Use `02-agent-backend-repositories.md`
3. **Configuração de Segurança** → JWT + Spring Security

#### Fase 2: Backend - Negócio
4. **Services** → Use `03-agent-backend-services.md`
5. **Controllers** → Use `04-agent-backend-controllers.md`
6. **Tratamento de Exceções** → GlobalExceptionHandler

#### Fase 3: Frontend
7. **Configuração do Projeto** → Use `05-agent-frontend.md`
8. **Páginas Principais** → Dashboard, Login
9. **CRUDs** → Books, Students, Loans

#### Fase 4: Integração
10. **Testes de API** → Use OpenAPI spec
11. **Integração Frontend-Backend**
12. **Testes End-to-End**

### 8.2 Mapeamento de Responsáveis

| Membro | Área | Artefato de Referência |
|--------|------|------------------------|
| Mirian | Modelagem BD | `01-modelagem-dados/` |
| Rogério | Backend Entidades | `01-agent-backend-entities.md` |
| Khian | Backend Segurança | `01-agent-backend-entities.md` (User, Role) |
| Cristóvão | Backend Services | `03-agent-backend-services.md` |
| Brendon | Backend API | `04-agent-backend-controllers.md` |
| Magno | Frontend UI | `05-agent-frontend.md` |
| Thallys | Frontend Integração | `05-agent-frontend.md` |

---

## 9. Comandos Úteis

### 9.1 Backend (Spring Boot)

```bash
# Iniciar projeto
cd backend
./mvnw spring-boot:run

# Compilar
./mvnw clean package

# Testes
./mvnw test

# Perfil de desenvolvimento
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### 9.2 Frontend (Next.js)

```bash
# Iniciar projeto
cd frontend
npm install
npm run dev

# Build de produção
npm run build

# Testes
npm test

# Lint
npm run lint
```

### 9.3 Banco de Dados (PostgreSQL)

```bash
# Executar DDL
psql -U postgres -d wisely_library -f 01-modelagem-dados/02-ddl-script.sql

# Conectar ao banco
psql -U postgres -d wisely_library

# Backup
pg_dump -U postgres -d wisely_library > backup.sql

# Restore
psql -U postgres -d wisely_library < backup.sql
```

### 9.4 Docker (Futuro)

```bash
# Construir e iniciar todos os containers
docker-compose up -d

# Ver logs
docker-compose logs -f backend
docker-compose logs -f frontend

# Parar
docker-compose down
```

---

## 10. Configurações

### 10.1 Backend (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/wisely_library
    username: postgres
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate  # Nunca use 'create' em produção
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  
jwt:
  secret: ${JWT_SECRET}  # Mínimo 256 bits
  access-token-expiration: 3600000  # 1 hora
  refresh-token-expiration: 604800000  # 7 dias
```

### 10.2 Frontend (.env.local)

```bash
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

---

## 11. Testes

### 11.1 Estratégia de Testes

| Tipo | Ferramenta | Cobertura |
|------|------------|-----------|
| Unitários | JUnit 5, Mockito | Services, Utils |
| Integração | Spring Boot Test | Repositories, Controllers |
| API | RestAssured | Endpoints REST |
| Frontend | Jest, React Testing Library | Components, Hooks |
| E2E | Cypress | Fluxos críticos |

### 11.2 Execução de Testes

```bash
# Backend - Todos os testes
./mvnw test

# Backend - Testes específicos
./mvnw test -Dtest=LoanServiceTest

# Frontend - Todos os testes
npm test

# Frontend - Watch mode
npm test -- --watch

# Frontend - Cobertura
npm test -- --coverage
```

---

## 12. Segurança

### 12.1 Considerações de Segurança

| Aspecto | Implementação |
|---------|---------------|
| **Senhas** | BCrypt com custo 12 |
| **JWT** | HS256, expiração curta (1h) + refresh token (7d) |
| **CORS** | Configurado para origens específicas |
| **Validação** | Jakarta Validation em todos os DTOs |
| **SQL Injection** | Prevenido por JPA/Hibernate (prepared statements) |
| **XSS** | Prevenido por framework (escapamento automático) |

### 12.2 Roles e Permissões

| Role | Permissões |
|------|------------|
| **ADMIN** | Acesso total ao sistema |
| **LIBRARIAN** | Gerencia acervo, empréstimos, alunos, relatórios |
| **STUDENT** | Consulta livros, faz reservas, vê próprio histórico |

---

## 13. Deploy

### 13.1 Requisitos de Produção

- Java 17+ (JDK)
- Node.js 20+ (para build do frontend)
- PostgreSQL 15+
- Nginx (reverse proxy)
- Docker (opcional)

### 13.2 Pipeline de Deploy

```
1. Build do Backend
   ./mvnw clean package -DskipTests
   
2. Build do Frontend
   npm run build
   
3. Deploy
   - Backend: java -jar target/wisely-library.jar
   - Frontend: next start (ou export estático)
   - Nginx: configurar proxy reverso
```

---

## 14. Troubleshooting

### 14.1 Problemas Comuns

| Problema | Solução |
|----------|---------|
| Erro de conexão com banco | Verificar `application.yml`, credenciais, se PostgreSQL está rodando |
| JWT inválido | Verificar `JWT_SECRET`, formato do token, expiração |
| CORS bloqueado | Verificar configuração CORS no backend |
| Porta 8080 em uso | `lsof -i :8080` e matar processo, ou mudar porta |
| Frontend não encontra API | Verificar `NEXT_PUBLIC_API_URL` |

### 14.2 Logs

```bash
# Backend
./mvnw spring-boot:run | grep -E "(ERROR|WARN)"

# Frontend
npm run dev 2>&1 | tee frontend.log
```

---

## 15. Recursos Adicionais

### 15.1 Documentação Oficial

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Next.js Documentation](https://nextjs.org/docs)
- [shadcn/ui Components](https://ui.shadcn.com/)
- [OpenAPI Specification](https://swagger.io/specification/)
- [C4 Model](https://c4model.com/)

### 15.2 Checklist de Prontidão

- [ ] Todas as entidades JPA implementadas
- [ ] Repositórios com métodos necessários
- [ ] Services com validações de negócio
- [ ] Controllers documentados com OpenAPI
- [ ] Frontend com autenticação funcionando
- [ ] Integração frontend-backend testada
- [ ] Script DDL executado no banco
- [ ] Roles e permissões configuradas
- [ ] Configurações de segurança aplicadas

---

## 16. Notas para Agentes

### 16.1 Ao Implementar Código

1. **Sempre consulte o DDL** em `01-modelagem-dados/02-ddl-script.sql` para tipos de dados exatos
2. **Siga os wireframes** em `03-wireframes/` para comportamento da UI
3. **Use a OpenAPI spec** em `05-api-contracts/` para contratos de API
4. **Mantenha a consistência** com as convenções de código estabelecidas
5. **Adicione logs** em operações importantes (INFO para sucesso, ERROR para falhas)
6. **Valide entradas** em todos os endpoints (use `@Valid` e Jakarta Validation)

### 16.2 Ao Gerar Prompts para Outros Agentes

1. Forneça contexto completo (arquivos de referência)
2. Especifique tecnologias e versões exatas
3. Liste entidades/arquivos na ordem de dependência
4. Inclua exemplos de código quando possível
5. Adicione checklist de validação

---

**Fim do Documento**

Para dúvidas ou atualizações, consulte os arquivos originais nas pastas numeradas.
