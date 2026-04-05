# Frameworks de Desenvolvimento: Spring Boot & Next.js

> **WISELY - Sistema de Gerenciamento de Biblioteca**  
> Documentação técnica para apresentação acadêmica de Frameworks de Desenvolvimento

---

## 📋 Sumário

1. [Introdução](#introdução)
2. [Spring Boot (Backend)](#spring-boot-backend)
   - O que é e quais problemas resolve
   - Arquitetura e Componentes
   - Padrões de Projeto Implementados
   - Exemplos do Código WISELY
3. [Next.js (Frontend)](#nextjs-frontend)
   - O que é e quais problemas resolve
   - Arquitetura e Componentes
   - Padrões de Projeto Implementados
   - Exemplos do Código WISELY
4. [Integração entre Frameworks](#integração-entre-frameworks)
5. [Referências](#referências)

---

## Introdução

Este documento apresenta uma análise técnica dos dois principais frameworks utilizados no desenvolvimento do **WISELY - Sistema de Gerenciamento de Biblioteca**:

| Camada | Framework | Versão | Propósito |
|--------|-----------|--------|-----------|
| **Backend** | Spring Boot | 3.2.3 | API REST, segurança, persistência |
| **Frontend** | Next.js | 14.x | Interface do usuário, SSR, SPA |

A escolha desses frameworks reflete a arquitetura moderna de desenvolvimento web baseada em **separação de responsabilidades** e **APIs RESTful**.

---

## Spring Boot (Backend)

### O que é Spring Boot?

> "Spring Boot makes it easy to create stand-alone, production-grade Spring based Applications that you can 'just run'." — [Spring.io](https://spring.io/projects/spring-boot)

Spring Boot é um framework Java que simplifica o desenvolvimento de aplicações baseadas em Spring, eliminando a necessidade de configuração manual extensiva (convention over configuration).

### 🎯 Problemas que o Spring Boot Resolve

| Problema Tradicional | Solução do Spring Boot |
|---------------------|------------------------|
| Configuração XML complexa | Auto-configuration via anotações |
| Gerenciamento manual de dependências | Spring Initializr + Starter POMs |
| Deploy complicado em servidores | Embedded servers (Tomcat, Jetty) |
| Configuração de banco de dados | Spring Data JPA + auto-config |
| Segurança complexa | Spring Security auto-config |
| Dificuldade em criar APIs REST | Spring Web MVC / WebFlux |

### 🏗️ Arquitetura do Spring Boot

```
┌─────────────────────────────────────────────────────────────┐
│                    CLIENT (Browser/App)                     │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP/REST
┌──────────────────────▼──────────────────────────────────────┐
│                     SPRING BOOT                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Controller Layer (@RestController)                  │  │
│  │  - Recebe requisições HTTP                           │  │
│  │  - Validação de entrada (@Valid)                     │  │
│  │  - Mapeamento de URLs (@RequestMapping)              │  │
│  └──────────────────────────────────────────────────────┘  │
│                        │                                     │
│  ┌─────────────────────▼────────────────────────────────┐  │
│  │  Service Layer (@Service)                            │  │
│  │  - Regras de negócio                                 │  │
│  │  - Transações (@Transactional)                       │  │
│  │  - Integração entre camadas                          │  │
│  └──────────────────────────────────────────────────────┘  │
│                        │                                     │
│  ┌─────────────────────▼────────────────────────────────┐  │
│  │  Repository Layer (@Repository)                      │  │
│  │  - Acesso a dados (Spring Data JPA)                  │  │
│  │  - Queries derivadas do nome do método               │  │
│  └──────────────────────────────────────────────────────┘  │
│                        │                                     │
│  ┌─────────────────────▼────────────────────────────────┐  │
│  │  Database (PostgreSQL)                               │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### 📐 Padrões de Projeto no Spring Boot

#### 1. **Inversion of Control (IoC) / Dependency Injection (DI)**

O Spring gerencia o ciclo de vida dos objetos (beans) e suas dependências.

```java
// Exemplo do WISELY: LoanServiceImpl.java
@Service
@RequiredArgsConstructor  // Lombok gera construtor com injeção
public class LoanServiceImpl implements LoanService {
    
    // O Spring injeta automaticamente essas dependências
    private final LoanRepository loanRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LibrarySettingsRepository settingsRepository;
    
    // Não precisa de @Autowired - injeção via construtor é a melhor prática
}
```

**Vantagens:**
- Desacoplamento entre classes
- Testabilidade (mocking fácil)
- Single Responsibility Principle (SRP)

#### 2. **Repository Pattern**

Abstrai o acesso a dados, permitindo trocar o banco sem alterar a lógica de negócio.

```java
// Exemplo do WISELY: LoanRepository.java
@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {
    
    // Query derivada do nome - Spring gera automaticamente
    List<Loan> findByAlunoMatricula(String matricula);
    
    // Query personalizada com JPQL
    @Query("SELECT l FROM Loan l WHERE l.status = 'ATIVO' OR l.status = 'RENOVADO'")
    List<Loan> findActiveLoans();
    
    // Query com parâmetros
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.aluno.matricula = :matricula AND l.status IN ('ATIVO', 'RENOVADO')")
    long countActiveByStudent(@Param("matricula") String matricula);
}
```

#### 3. **Singleton Pattern**

Por padrão, todos os beans Spring são singletons (uma única instância por contexto).

```java
// Exemplo do WISELY: DataSeeder.java
@Component
public class DataSeeder implements CommandLineRunner {
    
    // Apenas uma instância desta classe existe na aplicação
    // Usada para popular o banco na inicialização
    
    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            seedDatabase();
        }
    }
}
```

#### 4. **Strategy Pattern**

Permite alternar implementações de uma interface em tempo de execução.

```java
// Exemplo do WISELY: Service interfaces
public interface LoanService {
    LoanResponseDTO createLoan(LoanRequestDTO request);
    LoanResponseDTO returnBook(UUID loanId, LoanReturnDTO returnDTO);
    LoanResponseDTO renewLoan(UUID loanId);
}

// Diferentes estratégias podem ser implementadas:
// - LoanServiceImpl (produção)
// - LoanServiceMock (testes)
// - LoanServiceExternal (integração externa)
```

#### 5. **Template Method Pattern**

O Spring usa extensivamente em classes como `JpaRepository`, `CrudRepository`.

```java
// O JpaRepository define o esqueleto das operações CRUD
// Nossa implementação apenas usa, sem reescrever
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);  // Método template
    Optional<User> findByEmail(String email);
}
```

#### 6. **Factory Pattern**

Spring cria e gerencia objetos através de factories.

```java
// Exemplo do WISELY: Criação de DTOs
public class LoanMapper {
    
    public static LoanResponseDTO toResponseDTO(Loan loan) {
        return LoanResponseDTO.builder()
            .id(loan.getId())
            .alunoMatricula(loan.getAluno().getMatricula())
            .livroTitulo(loan.getLivro().getTitulo())
            // ... mapeamento de campos
            .build();
    }
}
```

#### 7. **Observer Pattern (Event-driven)**

```java
// Exemplo do WISELY: Empréstimo criado pode disparar eventos
@Service
public class NotificationService {
    
    @EventListener
    public void handleLoanCreated(LoanCreatedEvent event) {
        // Notificar usuário sobre novo empréstimo
    }
}
```

### 🔐 Spring Security & JWT

```java
// Exemplo do WISELY: SecurityConfig.java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    // Configuração de filtros de segurança
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

**Funcionalidades:**
- Autenticação via JWT tokens
- Autorização baseada em roles (ADMIN, LIBRARIAN, STUDENT)
- Proteção CSRF desabilitada para APIs REST
- Stateless sessions (escalabilidade horizontal)

### 📊 Spring Data JPA

```java
// Exemplo do WISELY: Entidade Loan
@Entity
@Table(name = "loans")
@Data
public class Loan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_matricula", nullable = false)
    private Student aluno;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_isbn", nullable = false)
    private Book livro;
    
    @Enumerated(EnumType.STRING)
    private LoanStatus status = LoanStatus.ATIVO;
    
    // Relacionamentos, validações, mapeamentos automáticos
}
```

**Recursos:**
- Mapeamento objeto-relacional (ORM)
- Lazy loading de relacionamentos
- Cascading de operações
- Validações (@NotNull, @Size, etc.)

---

## Next.js (Frontend)

### O que é Next.js?

> "Next.js is a React framework for building full-stack web applications. You use React Components to build user interfaces, and Next.js for additional features and optimizations." — [Next.js Documentation](https://nextjs.org/docs)

Next.js é um framework React criado pela Vercel que adiciona funcionalidades essenciais para aplicações de produção.

### 🎯 Problemas que o Next.js Resolve

| Problema Tradicional | Solução do Next.js |
|---------------------|-------------------|
| SEO ruim em SPAs React | Server-Side Rendering (SSR) e Static Generation (SSG) |
| Configuração complexa de rotas | File-based routing automático |
| Performance de carregamento | Code splitting automático, Image optimization |
| Dificuldade com Meta Tags | Head management integrado |
| Necessidade de backend separado | API Routes (backend no mesmo projeto) |
| Configuração de TypeScript | Suporte nativo sem configuração |
| Hot reload lento | Turbopack (700x mais rápido que Webpack) |

### 🏗️ Arquitetura do Next.js

```
┌─────────────────────────────────────────────────────────────┐
│                    NEXT.JS APPLICATION                       │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  APP ROUTER (Next.js 13+) - Recomendado              │  │
│  │                                                      │  │
│  │  app/                                                │  │
│  │  ├── layout.tsx      # Layout raiz (Server Component)│  │
│  │  ├── page.tsx        # Página inicial (SSG por padrão│  │
│  │  ├── loading.tsx     # UI de loading (Suspense)      │  │
│  │  ├── error.tsx       # Error boundaries              │  │
│  │  ├── dashboard/                                    │  │
│  │  │   ├── page.tsx    # /dashboard                   │  │
│  │  │   └── layout.tsx  # Layout específico            │  │
│  │  └── api/                                          │  │
│  │      └── route.ts    # API Routes (Edge/Node)       │  │
│  │                                                      │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  RENDERING STRATEGIES                                │  │
│  │                                                      │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  │  │
│  │  │     SSG     │  │     SSR     │  │     CSR     │  │  │
│  │  │  (Static)   │  │  (Dynamic)  │  │  (Client)   │  │  │
│  │  │             │  │             │  │             │  │  │
│  │  │ Build-time  │  │ Request-time│  │ Browser     │  │  │
│  │  │ Cacheável   │  │  Dinâmico   │  │ Interativo  │  │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### 📐 Padrões de Projeto no Next.js

#### 1. **Server Components (React Server Components)**

Por padrão no App Router, todos os componentes são Server Components.

```tsx
// Exemplo do WISELY: app/dashboard/page.tsx
// Server Component - executa no servidor, zero JavaScript no cliente

import { dashboardApi } from '@/lib/api';

export default async function DashboardPage() {
  // Fetch direto no servidor!
  const stats = await dashboardApi.getStats();
  
  return (
    <div className="grid grid-cols-4 gap-4">
      <StatCard 
        title="Total de Livros" 
        value={stats.totalLivros} 
        icon={<BookIcon />}
      />
      <StatCard 
        title="Empréstimos Ativos" 
        value={stats.emprestimosAtivos}
        icon={<LoanIcon />}
      />
      {/* ... */}
    </div>
  );
}
```

**Vantagens:**
- Zero bundle size (não envia JS para o cliente)
- Acesso direto a APIs/bancos de dados
- SEO otimizado
- Renderização mais rápida

#### 2. **Client Components**

Quando interatividade é necessária, usa-se a diretiva `'use client'`.

```tsx
// Exemplo do WISELY: app/loans/components/LoanFormModal.tsx
'use client';

import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';

export function LoanFormModal({ open, onOpenChange }: LoanFormModalProps) {
  const [step, setStep] = useState<'student' | 'book' | 'confirm'>('student');
  const [selectedStudent, setSelectedStudent] = useState<Student | null>(null);
  
  const queryClient = useQueryClient();
  
  const createMutation = useMutation({
    mutationFn: loansApi.create,
    onSuccess: () => {
      // Invalida cache após criação
      queryClient.invalidateQueries({ queryKey: ['loans'] });
      onOpenChange(false);
    },
  });
  
  // Lógica interativa, event handlers, estado...
}
```

**Quando usar:**
- Event handlers (`onClick`, `onSubmit`)
- Hooks React (`useState`, `useEffect`)
- Browser APIs (`localStorage`, `window`)
- Third-party libraries que usam browser

#### 3. **Composition Pattern / Layouts Aninhados**

```tsx
// Exemplo do WISELY: app/layout.tsx (Layout Raiz)
export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt-BR">
      <body className={inter.className}>
        <Providers>
          {children}
        </Providers>
      </body>
    </html>
  );
}

// app/dashboard/layout.tsx (Layout Específico)
export default function DashboardLayout({ children }) {
  return (
    <div className="flex">
      <Sidebar />
      <main className="flex-1">{children}</main>
    </div>
  );
}
```

**Benefícios:**
- UI compartilhada entre páginas
- Preservação de estado durante navegação
- Loading granular por segmento

#### 4. **Data Fetching com React Query (TanStack Query)**

Padrão moderno para gerenciamento de estado servidor.

```tsx
// Exemplo do WISELY: Custom hook para empréstimos
export function useLoans(params: LoanSearchParams) {
  return useQuery({
    queryKey: ['loans', params],
    queryFn: () => loansApi.getAll(params),
    // Configurações avançadas:
    staleTime: 5 * 60 * 1000,     // Dados ficam "frescos" por 5 min
    gcTime: 10 * 60 * 1000,       // Garbage collection após 10 min
    refetchOnWindowFocus: false,   // Não refetch ao voltar para aba
  });
}

// Uso no componente
function LoansPage() {
  const { data, isLoading, error } = useLoans({ page: 0, size: 10 });
  
  if (isLoading) return <Skeleton />;
  if (error) return <ErrorMessage error={error} />;
  
  return <LoanTable loans={data.content} />;
}
```

**Padrões implementados:**
- **Cache automático** com invalidação
- **Background refetching** para dados atualizados
- **Optimistic updates** para UI responsiva
- **Retry automático** em falhas de rede

#### 5. **Error Boundaries**

```tsx
// Exemplo do WISELY: error.tsx (Error Boundary automática)
'use client';

export default function ErrorBoundary({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <Alert variant="destructive">
      <AlertTitle>Algo deu errado!</AlertTitle>
      <AlertDescription>{error.message}</AlertDescription>
      <Button onClick={reset}>Tentar novamente</Button>
    </Alert>
  );
}
```

**Funcionalidade:**
- Captura erros em componentes filhos
- UI de fallback personalizada
- Não quebra a aplicação inteira

#### 6. **Loading States (Suspense)**

```tsx
// Exemplo do WISELY: loading.tsx
export default function Loading() {
  return (
    <div className="space-y-4">
      <Skeleton className="h-8 w-1/3" />
      <Skeleton className="h-64 w-full" />
    </div>
  );
}
```

**Streaming:** Next.js envia o HTML gradualmente, mostrando loading states enquanto dados carregam.

#### 7. **Route Groups**

```
app/
├── (marketing)/          # Grupo: páginas de marketing
│   ├── page.tsx          # / (homepage)
│   └── about/
│       └── page.tsx      # /about
├── (dashboard)/          # Grupo: páginas do sistema
│   ├── layout.tsx        # Layout compartilhado
│   ├── dashboard/
│   │   └── page.tsx      # /dashboard
│   ├── loans/
│   │   └── page.tsx      # /loans
│   └── students/
│       └── page.tsx      # /students
```

**Vantagem:** Organização sem afetar URLs.

#### 8. **Dynamic Routes**

```tsx
// Exemplo do WISELY: app/students/[matricula]/page.tsx
// Rota dinâmica: /students/2024001

interface StudentPageProps {
  params: { matricula: string };
}

export default async function StudentPage({ params }: StudentPageProps) {
  const { matricula } = params;
  const history = await studentsApi.getHistory(matricula);
  
  return (
    <StudentProfile 
      student={history.aluno} 
      stats={history.estatisticas}
    />
  );
}
```

### 🎨 Tailwind CSS + shadcn/ui

```tsx
// Exemplo do WISELY: Componente de UI com Tailwind
import { Button } from '@/components/ui/button';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/card';

export function StatCard({ title, value, icon }: StatCardProps) {
  return (
    <Card className="hover:shadow-md transition-shadow">
      <CardHeader className="flex flex-row items-center justify-between pb-2">
        <CardTitle className="text-sm font-medium text-slate-600">
          {title}
        </CardTitle>
        <div className="p-2 bg-indigo-50 rounded-lg">
          {icon}
        </div>
      </CardHeader>
      <CardContent>
        <div className="text-3xl font-bold text-slate-900">
          {value}
        </div>
      </CardContent>
    </Card>
  );
}
```

**Padrões:**
- **Utility-first CSS:** Classes atômicas (`flex`, `p-4`, `bg-indigo-50`)
- **Design System:** Componentes reutilizáveis (shadcn/ui)
- **Dark mode:** Suporte nativo via `dark:` prefix
- **Responsivo:** Breakpoints (`sm:`, `md:`, `lg:`)

---

## Integração entre Frameworks

### Arquitetura Completa

```
┌─────────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                                 │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  BROWSER                                                      │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │  │
│  │  │ Next.js App │  │    React    │  │    React Query      │  │  │
│  │  │  (Server)   │──│   (Client)  │──│   (State Mgmt)      │  │  │
│  │  └─────────────┘  └─────────────┘  └─────────────────────┘  │  │
│  │                                                               │  │
│  └────────────────────────┬──────────────────────────────────────┘  │
└───────────────────────────┼─────────────────────────────────────────┘
                            │ HTTP/REST (JSON)
┌───────────────────────────┼─────────────────────────────────────────┐
│                     API LAYER │                                      │
│  ┌────────────────────────────▼──────────────────────────────────┐ │
│  │  SPRING BOOT                                                   │ │
│  │  ┌─────────────────────────────────────────────────────────┐  │ │
│  │  │  Controllers (@RestController)                          │  │ │
│  │  │  ├── AuthController     (/api/auth/**)                  │  │ │
│  │  │  ├── LoanController     (/api/loans/**)                 │  │ │
│  │  │  ├── BookController     (/api/books/**)                 │  │ │
│  │  │  └── StudentController  (/api/students/**)              │  │ │
│  │  └─────────────────────────────────────────────────────────┘  │ │
│  │                           │                                    │ │
│  │  ┌────────────────────────▼──────────────────────────────┐    │ │
│  │  │  Services (@Service)                                   │    │ │
│  │  │  - Regras de negócio                                   │    │ │
│  │  │  - Validações                                          │    │ │
│  │  └────────────────────────────────────────────────────────┘    │ │
│  │                           │                                    │ │
│  │  ┌────────────────────────▼──────────────────────────────┐    │ │
│  │  │  Repositories (JPA)                                    │    │ │
│  │  │  - Acesso a dados                                      │    │ │
│  │  └────────────────────────────────────────────────────────┘    │ │
│  └───────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
                            │ JDBC
┌───────────────────────────▼─────────────────────────────────────────┐
│                     DATA LAYER                                       │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  POSTGRESQL                                                   │  │
│  │  - loans, books, students, users                             │  │
│  └──────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────┘
```

### Fluxo de Dados

```
1. USUÁRIO clica "Registrar Empréstimo"
         │
         ▼
2. NEXT.JS (Client) → POST /api/loans
   - React Query: mutation
   - Token JWT no header
         │
         ▼
3. SPRING BOOT (Server)
   ├─ JwtAuthenticationFilter: valida token
   ├─ LoanController: recebe DTO
   ├─ LoanService: regras de negócio
   │  ├─ Valida aluno ativo
   │  ├─ Valida livro disponível  
   │  └─ Calcula data de devolução
   ├─ LoanRepository: salva no PostgreSQL
   └─ Retorna LoanResponseDTO (JSON)
         │
         ▼
4. NEXT.JS atualiza cache (React Query)
   - Invalida lista de empréstimos
   - Atualiza UI automaticamente
```

### Comunicação API

```typescript
// Exemplo do WISELY: lib/api.ts
import axios from 'axios';

const api = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor para adicionar token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Interceptor para tratar erros 401
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

---

## 📊 Comparação: Spring Boot vs Next.js

| Aspecto | Spring Boot | Next.js |
|---------|-------------|---------|
| **Tipo** | Framework Backend | Framework Frontend (Full-stack) |
| **Linguagem** | Java/Kotlin | TypeScript/JavaScript |
| **Runtime** | JVM | Node.js / Browser |
| **Paradigma** | Orientado a Objetos | Funcional / Componentes |
| **Principal Problema** | Configuração complexa Java | SEO e performance em SPAs |
| **Padrão Principal** | Inversão de Controle (IoC) | Server Components |
| **Gerenciamento Estado** | Spring Context (beans) | React Query / Context |
| **Roteamento** | Anotações (@RequestMapping) | File-based routing |
| **Renderização** | JSON (API) | SSG, SSR, CSR, ISR |
| **Segurança** | Spring Security + JWT | Middleware + JWT |
| **Banco de Dados** | Spring Data JPA | Via API (indireto) |
| **Escalabilidade** | Horizontal (microservices) | Edge/CDN (Vercel) |

---

## 🎯 Benefícios da Arquitetura WISELY

### 1. **Separação de Responsabilidades**
- Backend focado em regras de negócio e persistência
- Frontend focado em UX e apresentação
- Comunicação clara via API REST

### 2. **Escalabilidade Independente**
- Backend pode escalar horizontalmente (múltiplas instâncias)
- Frontend pode ser servido via CDN (conteúdo estático)
- Cache distribuído com React Query

### 3. **Manutenibilidade**
- Código organizado em camadas (Service, Repository, Controller)
- Componentes reutilizáveis no frontend
- Testabilidade facilitada por injeção de dependências

### 4. **Developer Experience**
- Hot reload em ambos os lados (Spring DevTools, Next.js Fast Refresh)
- Type safety (Java + TypeScript)
- Autocomplete e IntelliSense

### 5. **Performance**
- Server Components reduzem JavaScript no cliente
- SSR melhora SEO e LCP (Largest Contentful Paint)
- Spring Boot otimizado para alta carga

---

## 📚 Referências

### Spring Boot
1. [Spring Boot Official Documentation](https://spring.io/projects/spring-boot)
2. [Spring Framework Documentation](https://docs.spring.io/spring-framework/reference/)
3. [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/reference/)
4. [Spring Security Documentation](https://spring.io/projects/spring-security)
5. [Baeldung - Spring Boot Tutorials](https://www.baeldung.com/spring-boot)

### Next.js
1. [Next.js Official Documentation](https://nextjs.org/docs)
2. [React Documentation](https://react.dev/)
3. [React Query (TanStack Query)](https://tanstack.com/query/latest)
4. [Tailwind CSS Documentation](https://tailwindcss.com/docs)
5. [shadcn/ui Components](https://ui.shadcn.com/)

### Padrões de Projeto
1. [Design Patterns - Refactoring Guru](https://refactoring.guru/design-patterns)
2. [Spring Design Patterns - ByteGoblin](https://bytegoblin.io/blog/understanding-design-patterns-in-spring-boot)
3. [Next.js Patterns - Patterns.dev](https://www.patterns.dev/react/nextjs/)

---

## 📝 Notas para Apresentação

### Pontos Importantes para Demonstrar:

1. **Live Coding - Criar um Empréstimo:**
   - Mostrar o fluxo do modal no React
   - Debugar a requisição no Spring Boot
   - Verificar persistência no PostgreSQL

2. **Diferença SSG vs SSR:**
   - Dashboard (SSR) - dados sempre atualizados
   - Página estática (SSG) - cacheada no build

3. **Injeção de Dependências:**
   - Mostrar como o Spring resolve automaticamente as dependências
   - Comparar com `new Service()` manual

4. **Hot Reload:**
   - Alterar um componente React e ver a mudança instantânea
   - Alterar um endpoint Java e ver reinicialização rápida

---

*Documento criado para apresentação acadêmica de Frameworks de Desenvolvimento*  
*WISELY - Sistema de Gerenciamento de Biblioteca*  
*2026*
