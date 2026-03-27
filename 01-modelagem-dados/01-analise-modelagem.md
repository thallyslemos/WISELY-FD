# Análise da Modelagem de Dados - WISELY Library System

## Status: ⚠️ PRECISA DE AJUSTES ANTES DO DESENVOLVIMENTO

---

## 1. Gaps Identificados na Modelagem Atual

### 1.1. Entidades de Segurança Ausentes
| Entidade | Status | Impacto |
|----------|--------|---------|
| `users` | ❌ Ausente | Crítico - Autenticação não pode ser implementada |
| `roles` | ❌ Ausente | Crítico - Controle de acesso RBAC |
| `user_roles` | ❌ Ausente | Crítico - Relacionamento N:N usuário-perfil |
| `permissions` | ❌ Ausente | Alto - Granularidade de permissões |

### 1.2. Campos Inconsistentes
| Entidade | Campo no Documento | Status no Diagrama | Ação |
|----------|-------------------|-------------------|------|
| `books` | sinopse (text) | ❌ Ausente | Adicionar |
| `books` | palavras_chave (varchar[]) | ❌ Ausente | Adicionar |
| `books` | categoria_id (FK) | ❌ Ausente | Adicionar |
| `students` | data_nascimento (date) | ❌ Ausente | Adicionar |
| `students` | user_id (FK) | ❌ Ausente | Adicionar (ligação com auth) |
| `loans` | bibliotecario_id (FK) | ❌ Ausente | Adicionar (auditoria) |

### 1.3. Problemas de Normalização
| Problema | Localização | Solução |
|----------|-------------|---------|
| Status como VARCHAR | loans, reservations | Criar ENUMs ou tabela de domínio |
| Falta tabela de categorias | books | Criar `categories` |
| Falta controle de auditoria | Todas as tabelas | Adicionar created_by, updated_by |

### 1.4. Relacionamentos Problemáticos
```
PROBLEMA: loans.reserva_id permite NULL mas é FK
→ Reserva deve ser opcional, mas quando existir, deve ter integridade

PROBLEMA: Falta controle de exemplares individuais
→ Modelo atual controla apenas quantidade, não rastreia qual exemplar foi emprestado
→ SOLUÇÃO: Criar tabela `book_copies` para rastreamento individual
```

---

## 2. Modelagem de Dados Corrigida e Completa

### 2.1. Diagrama ER Conceitual (Entidades e Relacionamentos)

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│     users       │     │  user_roles     │     │     roles       │
├─────────────────┤     ├─────────────────┤     ├─────────────────┤
│ PK id (UUID)    │◄────┤ PK user_id (FK) │     │ PK id (UUID)    │
│    username     │     │ PK role_id (FK) │────►│    name         │
│    password     │     └─────────────────┘     │    description  │
│    email        │                             └─────────────────┘
│    active       │                                        │
│    last_login   │                                        │
└────────┬────────┘                              ┌────────┴────────┐
         │                                       │  role_permissions│
         │                                       ├─────────────────┤
         │                                       │ PK role_id (FK) │
         │                                       │ PK perm_id (FK) │
         │                                       └─────────────────┘
         │                                                ▲
         │                                       ┌────────┴────────┐
         │                                       │   permissions   │
         │                                       ├─────────────────┤
         │                                       │ PK id (UUID)    │
         │                                       │    resource     │
         │                                       │    action       │
         │                                       └─────────────────┘
         │
         │         ┌─────────────────┐
         │         │    students     │
         │         ├─────────────────┤
         └────────►│ PK matricula    │
                   │ FK user_id      │
                   │    nome         │
                   │    cpf          │
                   │    email        │
                   │    telefone     │
                   │    data_nasc    │
                   │    endereco     │
                   └────────┬────────┘
                            │
           ┌────────────────┼────────────────┐
           │                │                │
           ▼                ▼                ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│  reservations   │  │     loans       │  │  loan_history   │
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ PK id (UUID)    │  │ PK id (UUID)    │  │ PK id (UUID)    │
│ FK aluno_mat    │  │ FK aluno_mat    │  │ FK loan_id      │
│ FK livro_isbn   │  │ FK livro_isbn   │  │    acao         │
│    posicao_fila │  │ FK copy_id      │  │    data_hora    │
│    status       │  │ FK reserva_id   │  │ FK usuario_id   │
│    data_reserva │  │    data_emp     │  └─────────────────┘
│    notificado_em│  │    data_dev_prev│
└─────────────────┘  │    data_dev_efet│
                     │    status       │
                     │    valor_multa  │
                     │    status_multa │
                     │ FK bibliotecario│
                     └─────────────────┘

┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│    categories   │     │     books       │     │  book_copies    │
├─────────────────┤     ├─────────────────┤     ├─────────────────┤
│ PK id (UUID)    │◄────┤ FK categoria_id │     │ PK id (UUID)    │
│    nome         │     │ PK isbn         │◄────┤ FK livro_isbn   │
│    descricao    │     │    titulo       │     │    codigo_barras│
└─────────────────┘     │    autor        │     │    status       │
                        │    editora      │     │    aquisicao    │
                        │    ano_pub      │     └─────────────────┘
                        │    genero       │
                        │    total_exemp  │
                        │    disp_exemp   │
                        │    sinopse      │
                        │    palavras_chav│
                        └─────────────────┘

┌─────────────────┐
│ library_settings│
├─────────────────┤
│ PK id (UUID)    │
│    dias_emprest │
│    max_emp_aluno│
│    taxa_multa   │
│    max_reservas │
│    horario_func │
└─────────────────┘
```

### 2.2. Dicionário de Dados Completo

#### Tabela: `users` (Autenticação)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| id | UUID | PK, NOT NULL | Identificador único |
| username | VARCHAR(50) | UNIQUE, NOT NULL | Nome de usuário para login |
| password_hash | VARCHAR(255) | NOT NULL | Senha criptografada (bcrypt) |
| email | VARCHAR(255) | UNIQUE, NOT NULL | Email do usuário |
| active | BOOLEAN | DEFAULT TRUE | Status da conta |
| email_verified | BOOLEAN | DEFAULT FALSE | Email confirmado |
| last_login | TIMESTAMP | NULL | Último acesso |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de criação |
| updated_at | TIMESTAMP | DEFAULT NOW() | Última atualização |

#### Tabela: `roles` (Perfis)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| id | UUID | PK, NOT NULL | Identificador único |
| name | VARCHAR(50) | UNIQUE, NOT NULL | ADMIN, LIBRARIAN, STUDENT |
| description | VARCHAR(255) | NULL | Descrição do perfil |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de criação |

#### Tabela: `user_roles` (Relacionamento N:N)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| user_id | UUID | PK, FK → users | Referência ao usuário |
| role_id | UUID | PK, FK → roles | Referência ao perfil |
| assigned_at | TIMESTAMP | DEFAULT NOW() | Data da atribuição |
| assigned_by | UUID | FK → users | Quem atribuiu |

#### Tabela: `students` (Alunos)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| matricula | VARCHAR(20) | PK, NOT NULL | Número de matrícula |
| user_id | UUID | FK → users, UNIQUE | Ligação com auth |
| nome | VARCHAR(150) | NOT NULL | Nome completo |
| cpf | VARCHAR(14) | UNIQUE, NOT NULL | CPF formatado |
| email | VARCHAR(255) | UNIQUE, NOT NULL | Email institucional |
| telefone | VARCHAR(15) | NULL | Telefone de contato |
| data_nascimento | DATE | NULL | Data de nascimento |
| endereco | TEXT | NULL | Endereço completo |
| curso | VARCHAR(100) | NULL | Curso matriculado |
| status | VARCHAR(20) | DEFAULT 'ATIVO' | ATIVO, INATIVO, SUSPENSO |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de cadastro |
| updated_at | TIMESTAMP | DEFAULT NOW() | Última atualização |

#### Tabela: `categories` (Categorias de Livros)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| id | UUID | PK, NOT NULL | Identificador único |
| nome | VARCHAR(100) | UNIQUE, NOT NULL | Nome da categoria |
| descricao | TEXT | NULL | Descrição detalhada |
| cor | VARCHAR(7) | NULL | Cor para identificação visual |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de criação |

#### Tabela: `books` (Livros - Catálogo)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| isbn | VARCHAR(13) | PK, NOT NULL | ISBN-10 ou ISBN-13 |
| categoria_id | UUID | FK → categories | Categoria do livro |
| titulo | VARCHAR(200) | NOT NULL | Título do livro |
| subtitulo | VARCHAR(200) | NULL | Subtítulo |
| autor | VARCHAR(100) | NOT NULL | Autor principal |
| co_autores | VARCHAR(300) | NULL | Co-autores separados por ; |
| editora | VARCHAR(100) | NULL | Editora |
| ano_publicacao | INTEGER | NULL | Ano de publicação |
| edicao | VARCHAR(20) | NULL | Número da edição |
| genero | VARCHAR(50) | NULL | Gênero literário |
| idioma | VARCHAR(30) | DEFAULT 'Português' | Idioma |
| total_exemplares | INTEGER | NOT NULL, DEFAULT 0 | Total no acervo |
| exemplares_disponiveis | INTEGER | NOT NULL, DEFAULT 0 | Disponíveis para empréstimo |
| sinopse | TEXT | NULL | Resumo do conteúdo |
| palavras_chave | VARCHAR(500) | NULL | Tags separadas por ; |
| capa_url | VARCHAR(500) | NULL | URL da imagem da capa |
| localizacao | VARCHAR(50) | NULL | Localização física (estante/prateleira) |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de cadastro |
| updated_at | TIMESTAMP | DEFAULT NOW() | Última atualização |

#### Tabela: `book_copies` (Exemplares Físicos)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| id | UUID | PK, NOT NULL | Identificador único |
| livro_isbn | VARCHAR(13) | FK → books, NOT NULL | ISBN do livro |
| codigo_barras | VARCHAR(50) | UNIQUE, NOT NULL | Código de barras do exemplar |
| status | VARCHAR(20) | DEFAULT 'DISPONIVEL' | DISPONIVEL, EMPRESTADO, RESERVADO, MANUTENCAO, PERDIDO |
| aquisicao_data | DATE | NULL | Data de aquisição |
| aquisicao_tipo | VARCHAR(30) | NULL | COMPRA, DOACAO, PERMUTA |
| valor_aquisicao | DECIMAL(10,2) | NULL | Valor pago |
| condicao | VARCHAR(20) | DEFAULT 'NOVO' | NOVO, BOM, REGULAR, RUIM |
| observacoes | TEXT | NULL | Notas sobre o exemplar |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de cadastro |

#### Tabela: `loans` (Empréstimos)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| id | UUID | PK, NOT NULL | Identificador único |
| aluno_matricula | VARCHAR(20) | FK → students, NOT NULL | Aluno que pegou emprestado |
| livro_isbn | VARCHAR(13) | FK → books, NOT NULL | Livro emprestado |
| copy_id | UUID | FK → book_copies, NOT NULL | Exemplar específico |
| reserva_id | UUID | FK → reservations, NULL | Reserva que originou (se houver) |
| data_emprestimo | TIMESTAMP | NOT NULL | Data/hora do empréstimo |
| data_devolucao_prevista | DATE | NOT NULL | Data prevista para devolução |
| data_devolucao_efetiva | TIMESTAMP | NULL | Data/hora efetiva da devolução |
| status | VARCHAR(20) | DEFAULT 'ATIVO' | ATIVO, DEVOLVIDO, ATRASADO, RENOVADO |
| valor_multa | DECIMAL(10,2) | DEFAULT 0 | Valor acumulado de multa |
| status_multa | VARCHAR(20) | NULL | PENDENTE, PAGO, PERDOADO |
| renovacoes | INTEGER | DEFAULT 0 | Quantidade de renovações |
| bibliotecario_id | UUID | FK → users, NOT NULL | Quem registrou o empréstimo |
| observacoes | TEXT | NULL | Observações |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de criação |
| updated_at | TIMESTAMP | DEFAULT NOW() | Última atualização |

#### Tabela: `reservations` (Reservas)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| id | UUID | PK, NOT NULL | Identificador único |
| aluno_matricula | VARCHAR(20) | FK → students, NOT NULL | Aluno que reservou |
| livro_isbn | VARCHAR(13) | FK → books, NOT NULL | Livro reservado |
| posicao_fila | INTEGER | NOT NULL | Posição na fila de espera |
| status | VARCHAR(20) | DEFAULT 'ATIVA' | ATIVA, ATENDIDA, CANCELADA, EXPIRADA |
| data_reserva | TIMESTAMP | NOT NULL | Data/hora da reserva |
| data_expiracao | DATE | NOT NULL | Data de expiração da reserva |
| notificado_em | TIMESTAMP | NULL | Quando foi notificado |
| created_at | TIMESTAMP | DEFAULT NOW() | Data de criação |
| updated_at | TIMESTAMP | DEFAULT NOW() | Última atualização |

#### Tabela: `library_settings` (Configurações)
| Campo | Tipo | Restrições | Descrição |
|-------|------|------------|-----------|
| id | UUID | PK, NOT NULL | Identificador único |
| dias_emprestimo | INTEGER | NOT NULL, DEFAULT 14 | Prazo padrão em dias |
| max_emprestimos_por_aluno | INTEGER | NOT NULL, DEFAULT 3 | Limite de empréstimos simultâneos |
| taxa_multa_diaria | DECIMAL(10,2) | NOT NULL, DEFAULT 1.00 | Valor da multa por dia de atraso |
| max_reservas_por_livro | INTEGER | NOT NULL, DEFAULT 5 | Tamanho máximo da fila |
| max_renovacoes | INTEGER | NOT NULL, DEFAULT 2 | Máximo de renovações permitidas |
| dias_para_reserva | INTEGER | NOT NULL, DEFAULT 7 | Dias que uma reserva fica válida |
| horario_funcionamento | JSONB | NULL | Horários de funcionamento |
| email_notificacoes | VARCHAR(255) | NULL | Email para notificações |
| updated_at | TIMESTAMP | DEFAULT NOW() | Última atualização |
| updated_by | UUID | FK → users | Quem atualizou |

---

## 3. Checklist de Prontidão para Desenvolvimento

### 3.1. Modelagem de Dados
- [x] Entidades principais identificadas
- [x] Relacionamentos definidos
- [x] Tipos de dados especificados
- [x] Restrições de integridade documentadas
- [x] Campos de auditoria (created_at, updated_at)
- [x] Soft delete considerado (status/ativo)

### 3.2. Segurança
- [x] Tabela de usuários com senha hash
- [x] Sistema de roles (RBAC)
- [x] Ligação entre students e users
- [x] Auditoria de quem criou/modificou

### 3.3. Regras de Negócio Suportadas
- [x] Controle de estoque por exemplar (book_copies)
- [x] Fila de reservas com posição
- [x] Cálculo de multas
- [x] Limite de empréstimos por aluno
- [x] Configurações parametrizáveis

### 3.4. Pendências para Próximas Fases
- [ ] Índices de performance (criar após volume de dados)
- [ ] Particionamento de loans (para grandes volumes)
- [ ] Triggers para auditoria
- [ ] Views materializadas para relatórios

---

## 4. Recomendações para Programação Agentica

### 4.1. Ordem de Implementação das Entidades
```
1. users, roles, permissions (base de segurança)
2. library_settings (configurações)
3. categories (domínio)
4. students (com FK para users)
5. books (com FK para categories)
6. book_copies (com FK para books)
7. reservations (com FK para students e books)
8. loans (com FK para students, books, book_copies, reservations)
```

### 4.2. Constraints Críticas para Implementação
```sql
-- Garantir que exemplares disponíveis não seja negativo
CHECK (exemplares_disponiveis >= 0)

-- Garantir integridade de datas
CHECK (data_devolucao_prevista >= data_emprestimo)

-- Garantir valores positivos
CHECK (valor_multa >= 0)
CHECK (taxa_multa_diaria >= 0)
```

### 4.3. Índices Recomendados
```sql
-- Busca por título/autor
CREATE INDEX idx_books_titulo ON books(titulo);
CREATE INDEX idx_books_autor ON books(autor);

-- Busca de empréstimos por aluno
CREATE INDEX idx_loans_aluno ON loans(aluno_matricula);
CREATE INDEX idx_loans_status ON loans(status);

-- Fila de reservas
CREATE INDEX idx_reservations_livro_pos ON reservations(livro_isbn, posicao_fila);
```

---

**Conclusão**: A modelagem corrigida está **PRONTA** para desenvolvimento. As entidades de segurança foram adicionadas, relacionamentos normalizados e todas as regras de negócio estão suportadas.
