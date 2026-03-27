# Visão Arquitetural do Sistema WISELY

## Modelo C4 - Context, Containers, Components, Code

---

## Nível 1: Diagrama de Contexto do Sistema (System Context)

```mermaid
flowchart TB
    subgraph "Usuários Externos"
        A[👤 Aluno<br/>Consulta acervo,<br/>faz reservas]
        B[👤 Bibliotecário<br/>Gerencia empréstimos,<br/>cadastra livros]
        C[👤 Administrador<br/>Configura sistema,<br/>gerencia usuários]
    end
    
    subgraph "Sistema WISELY"
        D[📚 Sistema de<br/>Gerenciamento<br/>de Biblioteca]
    end
    
    subgraph "Sistemas Externos"
        E[📧 Serviço de Email<br/>Notificações]
        F[📊 Sistema Acadêmico<br/>Dados de alunos]
        G[📖 API ISBN<br/>Dados de livros]
    end
    
    A -->|Consulta, Reserva| D
    B -->|Gerencia| D
    C -->|Administra| D
    D -->|Envia notificações| E
    D -->|Sincroniza alunos| F
    D -->|Busca metadados| G
```

### Descrição dos Atores

| Ator | Descrição | Interações Principais |
|------|-----------|----------------------|
| Aluno | Usuário final da biblioteca | Consultar catálogo, fazer reservas, ver histórico |
| Bibliotecário | Operador do sistema | Registrar empréstimos/devoluções, cadastrar livros |
| Administrador | Gestor do sistema | Configurar parâmetros, gerenciar usuários, relatórios |

---

## Nível 2: Diagrama de Containers (Containers)

```mermaid
flowchart TB
    subgraph "Cliente - Navegador"
        A[🌐 Aplicação Web<br/>Next.js 14 + React<br/>TypeScript, Tailwind]
    end
    
    subgraph "Servidor - Backend"
        B[⚙️ API REST<br/>Spring Boot 3.2<br/>Java 17]
        C[🔐 Módulo de Segurança<br/>Spring Security + JWT]
        D[📋 Módulo de Negócio<br/>Services & Domain]
    end
    
    subgraph "Persistência"
        E[🗄️ Banco de Dados<br/>PostgreSQL 15]
        F[💾 Cache<br/>Redis Opcional]
    end
    
    subgraph "Infraestrutura"
        G[🔄 Reverse Proxy<br/>Nginx]
        H[📊 Monitoramento<br/>Spring Actuator]
    end
    
    A -->|HTTPS / JSON| B
    B --> C
    B --> D
    D --> E
    D -.->|Cache| F
    G --> A
    G --> B
    B --> H
```

### Especificação dos Containers

| Container | Tecnologia | Responsabilidade | Porta |
|-----------|------------|------------------|-------|
| Web App | Next.js 14, React 18, TypeScript | Interface do usuário, SSR/SSG | 3000 |
| API REST | Spring Boot 3.2, Java 17 | Endpoints REST, lógica de aplicação | 8080 |
| Database | PostgreSQL 15 | Persistência de dados | 5432 |
| Cache (opcional) | Redis 7 | Cache de sessão e consultas | 6379 |
| Proxy | Nginx | Roteamento, SSL, compressão | 80/443 |

---

## Nível 3: Diagrama de Componentes (Backend)

```mermaid
flowchart TB
    subgraph "API Layer - Controllers"
        A[AuthController<br/>/api/auth]
        B[UserController<br/>/api/users]
        C[BookController<br/>/api/books]
        D[StudentController<br/>/api/students]
        E[LoanController<br/>/api/loans]
        F[ReservationController<br/>/api/reservations]
        G[ReportController<br/>/api/reports]
        H[SettingsController<br/>/api/settings]
    end
    
    subgraph "Service Layer - Business Logic"
        I[AuthService<br/>Autenticação JWT]
        J[UserService<br/>Gestão de usuários]
        K[BookService<br/>Catálogo & estoque]
        L[StudentService<br/>Cadastro de alunos]
        M[LoanService<br/>Empréstimos & multas]
        N[ReservationService<br/>Fila de reservas]
        O[ReportService<br/>Relatórios]
        P[SettingsService<br/>Configurações]
    end
    
    subgraph "Repository Layer - Data Access"
        Q[UserRepository]
        R[BookRepository]
        S[StudentRepository]
        T[LoanRepository]
        U[ReservationRepository]
        V[SettingsRepository]
    end
    
    subgraph "Security Layer"
        W[JWT Filter<br/>Token validation]
        X[RBAC Filter<br/>Permission check]
    end
    
    A --> I
    B --> J
    C --> K
    D --> L
    E --> M
    F --> N
    G --> O
    H --> P
    
    I --> Q
    J --> Q
    K --> R
    L --> S
    M --> T
    N --> U
    O --> T
    P --> V
    
    W --> A
    W --> B
    X --> A
    X --> B
```

### Componentes do Backend

#### Controllers (REST API)
| Controller | Base Path | Endpoints Principais |
|------------|-----------|---------------------|
| AuthController | `/api/auth` | POST /login, POST /refresh, POST /logout |
| UserController | `/api/users` | CRUD usuários, atribuir roles |
| BookController | `/api/books` | CRUD livros, busca, cópias |
| StudentController | `/api/students` | CRUD alunos, histórico |
| LoanController | `/api/loans` | Empréstimo, devolução, renovação |
| ReservationController | `/api/reservations` | Reservar, cancelar, fila |
| ReportController | `/api/reports` | Estatísticas, exportações |
| SettingsController | `/api/settings` | Configurações do sistema |

#### Services (Regras de Negócio)
| Service | Responsabilidades |
|---------|-------------------|
| AuthService | Autenticação, geração/validação JWT, refresh tokens |
| UserService | CRUD usuários, ativação/desativação |
| BookService | Gestão de catálogo, controle de estoque |
| StudentService | Cadastro, vínculo com usuário, validações |
| LoanService | Empréstimo, devolução, cálculo de multas, renovação |
| ReservationService | Fila ordenada, notificações, expiração |
| ReportService | Geração de relatórios estatísticos |
| SettingsService | Configurações parametrizáveis |

---

## Nível 3: Diagrama de Componentes (Frontend)

```mermaid
flowchart TB
    subgraph "App Router - Next.js"
        A[Layout Principal<br/>AuthProvider]
    end
    
    subgraph "Páginas (Pages)"
        B[Login Page<br/>/login]
        C[Dashboard<br/>/dashboard]
        D[Catálogo<br/>/books]
        E[Detalhe Livro<br/>/books/[isbn]]
        F[Alunos<br/>/students]
        G[Empréstimos<br/>/loans]
        H[Reservas<br/>/reservations]
        I[Relatórios<br/>/reports]
        J[Configurações<br/>/settings]
    end
    
    subgraph "Componentes UI (shadcn/ui)"
        K[DataTable<br/>Tabelas com filtros]
        L[Form Components<br/>Inputs, selects]
        M[Modal/Dialog<br/>Confirmações]
        N[Toast<br/>Notificações]
        O[Charts<br/>Gráficos recharts]
    end
    
    subgraph "Hooks & Services"
        P[useAuth<br/>Contexto JWT]
        Q[useApi<br/>HTTP client]
        R[useQuery<br/>TanStack Query]
    end
    
    A --> B
    A --> C
    A --> D
    A --> E
    A --> F
    A --> G
    A --> H
    A --> I
    A --> J
    
    C --> K
    D --> K
    D --> L
    G --> O
    
    B --> P
    C --> P
    D --> Q
    G --> R
```

---

## Diagrama de Fluxo de Dados - Empréstimo

```mermaid
sequenceDiagram
    actor Bib as Bibliotecário
    participant UI as Frontend
    participant API as LoanController
    participant SVC as LoanService
    participant REP as LoanRepository
    participant DB as PostgreSQL
    
    Bib->>UI: Escaneia código do aluno
    UI->>API: GET /students/{matricula}
    API->>SVC: findStudent()
    SVC->>REP: findByMatricula()
    REP->>DB: SELECT
    DB-->>REP: Student
    REP-->>SVC: Student
    SVC-->>API: StudentDTO
    API-->>UI: 200 OK + Student
    
    Bib->>UI: Escaneia código do livro
    UI->>API: GET /books/{isbn}/copies/available
    API->>SVC: findAvailableCopies()
    SVC->>REP: findAvailableByIsbn()
    REP->>DB: SELECT
    DB-->>REP: BookCopy[]
    REP-->>SVC: BookCopy[]
    SVC-->>API: BookCopyDTO[]
    API-->>UI: 200 OK + Copies
    
    Bib->>UI: Confirma empréstimo
    UI->>API: POST /loans
    API->>SVC: createLoan(dto)
    SVC->>SVC: validateStudent()
    SVC->>SVC: validateCopy()
    SVC->>SVC: calculateDueDate()
    SVC->>REP: save(loan)
    REP->>DB: INSERT
    DB-->>REP: Loan
    REP-->>SVC: Loan
    SVC->>SVC: updateCopyStatus()
    SVC->>SVC: decrementAvailable()
    SVC-->>API: LoanDTO
    API-->>UI: 201 Created + Loan
    UI-->>Bib: Comprovante gerado
```

---

## Diagrama de Segurança - Autenticação JWT

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as Frontend
    participant Auth as AuthController
    participant SVC as AuthService
    participant JWT as JWT Provider
    participant DB as UserRepository
    
    User->>UI: Username + Password
    UI->>Auth: POST /auth/login
    Auth->>SVC: authenticate(credentials)
    SVC->>DB: findByUsername()
    DB-->>SVC: User
    SVC->>SVC: verifyPassword()
    SVC->>JWT: generateToken(user)
    JWT-->>SVC: AccessToken + RefreshToken
    SVC-->>Auth: AuthResponse
    Auth-->>UI: 200 OK + Tokens
    UI->>UI: Store tokens (httpOnly cookie)
    
    Note over UI,Auth: Requisições subsequentes
    
    UI->>Auth: GET /api/books (Authorization: Bearer {token})
    Auth->>JWT: validateToken()
    JWT-->>Auth: Valid / Invalid
    Auth->>SVC: getBooks()
    SVC-->>Auth: Books
    Auth-->>UI: 200 OK + Books
```

---

## Diagrama de Implantação (Deployment)

```mermaid
flowchart TB
    subgraph "Ambiente de Produção"
        subgraph "Docker Network: wisely-net"
            A[🌐 Nginx<br/>Porta 80/443<br/>Reverse Proxy]
            
            subgraph "Frontend Container"
                B[Next.js App<br/>Node.js 20<br/>Porta 3000]
            end
            
            subgraph "Backend Container"
                C[Spring Boot<br/>Java 17<br/>Porta 8080]
            end
            
            subgraph "Database Container"
                D[PostgreSQL 15<br/>Porta 5432<br/>Volume: pgdata]
            end
            
            subgraph "Cache Container (Opcional)"
                E[Redis 7<br/>Porta 6379]
            end
        end
    end
    
    subgraph "Volumes Persistentes"
        F[📁 pgdata<br/>Dados do banco]
        G[📁 uploads<br/>Arquivos/capas]
        H[📁 logs<br/>Logs da aplicação]
    end
    
    A --> B
    A --> C
    C --> D
    C -.-> E
    D --> F
    B --> G
    C --> H
```

---

## Stack Tecnológica Detalhada

### Backend (Spring Boot)
| Componente | Tecnologia | Versão | Propósito |
|------------|------------|--------|-----------|
| Framework | Spring Boot | 3.2.x | Base da aplicação |
| Segurança | Spring Security | 6.2.x | Autenticação/Autorização |
| JWT | jjwt | 0.12.x | Tokens JWT |
| Persistência | Spring Data JPA | 3.2.x | Acesso a dados |
| ORM | Hibernate | 6.4.x | Mapeamento objeto-relacional |
| Documentação | SpringDoc OpenAPI | 2.3.x | Swagger UI |
| Validação | Jakarta Validation | 3.0.x | Bean validation |
| Database | PostgreSQL Driver | 42.7.x | Driver JDBC |
| Build | Maven | 3.9.x | Gerenciamento de dependências |

### Frontend (Next.js)
| Componente | Tecnologia | Versão | Propósito |
|------------|------------|--------|-----------|
| Framework | Next.js | 14.x | React framework |
| UI Library | React | 18.x | Componentes |
| Language | TypeScript | 5.3.x | Tipagem estática |
| Styling | Tailwind CSS | 3.4.x | CSS utility-first |
| Components | shadcn/ui | latest | Componentes acessíveis |
| Forms | React Hook Form | 7.50.x | Gerenciamento de formulários |
| Validation | Zod | 3.22.x | Validação de schemas |
| HTTP Client | Axios | 1.6.x | Requisições HTTP |
| State | TanStack Query | 5.24.x | Cache e estado servidor |
| Charts | Recharts | 2.12.x | Gráficos |
| Icons | Lucide React | latest | Ícones |

---

## Decisões Arquiteturais (ADR)

### ADR-001: Arquitetura em Camadas
**Status**: Aceito

**Contexto**: Necessidade de separar responsabilidades e facilitar manutenção.

**Decisão**: Adotar arquitetura em 3 camadas (Controller → Service → Repository).

**Consequências**:
- ✅ Testabilidade facilitada
- ✅ Separação clara de responsabilidades
- ✅ Possibilidade de trocar implementações
- ⚠️ Mais código boilerplate

### ADR-002: Autenticação Stateless com JWT
**Status**: Aceito

**Contexto**: API RESTful precisa de autenticação sem estado de sessão.

**Decisão**: Usar JWT (JSON Web Tokens) com refresh tokens.

**Consequências**:
- ✅ Escalabilidade horizontal facilitada
- ✅ Compatível com múltiplos clientes
- ⚠️ Tokens não podem ser revogados imediatamente (usar blacklist curta)

### ADR-003: Banco de Dados Relacional
**Status**: Aceito

**Contexto**: Dados altamente estruturados com relacionamentos complexos.

**Decisão**: PostgreSQL como banco principal.

**Consequências**:
- ✅ ACID compliance para transações financeiras (multas)
- ✅ Suporte a JSON para campos flexíveis
- ✅ Extensões avançadas (full-text search)

### ADR-004: Frontend com Next.js App Router
**Status**: Aceito

**Contexto**: Necessidade de SEO, performance e experiência moderna.

**Decisão**: Next.js 14 com App Router e Server Components.

**Consequências**:
- ✅ SSR para SEO
- ✅ Streaming e parallel routes
- ⚠️ Curva de aprendizado da equipe

---

## Matriz de Comunicação entre Componentes

| Origem | Destino | Protocolo | Formato | Autenticação |
|--------|---------|-----------|---------|--------------|
| Frontend | Backend API | HTTPS | JSON | Bearer JWT |
| Backend | PostgreSQL | TCP | SQL | Usuário/Senha |
| Backend | Redis | TCP | Redis Protocol | Senha (opcional) |
| Nginx | Frontend | HTTP | - | - |
| Nginx | Backend | HTTP | JSON | - |

---

## Considerações de Escalabilidade

### Horizontal Scaling
- **Stateless Backend**: APIs sem estado permitem múltiplas instâncias
- **Load Balancer**: Nginx ou AWS ALB para distribuir carga
- **Database**: Read replicas para consultas, connection pooling

### Cache Strategy
| Camada | Tecnologia | TTL | Dados |
|--------|------------|-----|-------|
| CDN | CloudFlare/AWS CloudFront | 1h | Assets estáticos |
| Application | Redis | 5m | Catálogo de livros |
| Database | PostgreSQL | - | Query cache |

---

## Monitoramento e Observabilidade

### Métricas (Spring Boot Actuator + Micrometer)
- Tempo de resposta dos endpoints
- Taxa de erros (4xx, 5xx)
- Utilização de conexões do pool
- Memória e CPU

### Logs (Estruturados em JSON)
```json
{
  "timestamp": "2026-03-28T10:30:00Z",
  "level": "INFO",
  "traceId": "abc123",
  "spanId": "def456",
  "logger": "com.wisely.LoanService",
  "message": "Empréstimo criado",
  "context": {
    "loanId": "uuid",
    "studentMat": "2024001",
    "bookIsbn": "9788535914849"
  }
}
```

### Health Checks
- `/actuator/health`: Status geral da aplicação
- `/actuator/health/db`: Conectividade com banco
- `/actuator/metrics`: Métricas detalhadas
