# Especificação de Requisitos de Software (SRS)

## WISELY - Sistema de Gerenciamento de Biblioteca

**Versão:** 1.0  
**Data:** 29/03/2026  
**Baseado em:** IEEE 830-1998

---

## 1. Introdução

### 1.1 Propósito

Este documento especifica os requisitos funcionais e não-funcionais do sistema WISELY, fornecendo uma base completa para desenvolvimento, testes e aceitação do produto.

### 1.2 Escopo

Ver Documento de Visão do Produto.

### 1.3 Definições e Acrônimos

Ver Documento de Visão do Produto.

### 1.4 Referências

1. Documento de Visão do Produto - WISELY
2. Documento de Casos de Uso - WISELY
3. Documentação Arquitetural C4 - WISELY

---

## 2. Descrição Geral

### 2.1 Perspectiva do Produto

Sistema web autônomo para gerenciamento de bibliotecas acadêmicas, com arquitetura cliente-servidor e persistência em banco de dados relacional.

### 2.2 Funcionalidades do Produto


| Código | Funcionalidade     | Descrição                          |
| ------ | ------------------ | ---------------------------------- |
| F-001  | Autenticação       | Login, logout e controle de sessão |
| F-002  | Gestão de Usuários | CRUD de usuários do sistema        |
| F-003  | Gestão de Alunos   | CRUD de alunos e histórico         |
| F-004  | Gestão de Acervo   | CRUD de livros e exemplares        |
| F-005  | Empréstimos        | Registro, devolução e renovação    |
| F-006  | Reservas           | Fila de espera ordenada            |
| F-007  | Relatórios         | Estatísticas e dashboards          |
| F-008  | Configurações      | Parâmetros do sistema              |


### 2.3 Características dos Usuários


| Perfil    | Características                             | Permissões                              |
| --------- | ------------------------------------------- | --------------------------------------- |
| ADMIN     | Gestor do sistema, conhecimento técnico     | Todas as funcionalidades                |
| LIBRARIAN | Operador da biblioteca, treinado no sistema | Acervo, Empréstimos, Alunos, Relatórios |
| STUDENT   | Usuário final, acesso limitado              | Consulta, Reservas, Próprio histórico   |


### 2.4 Ambiente de Operação

- **Servidor:** Linux/Windows com Java 17, Spring Boot 3.2
- **Cliente:** Navegador moderno com JavaScript habilitado
- **Rede:** Intranet ou Internet com HTTPS
- **Banco de Dados:** PostgreSQL 15+

---

## 3. Requisitos Funcionais

### 3.1 Módulo: Autenticação (F-001)

#### RF-001.1 - Login no Sistema

**Prioridade:** Alta  
**Descrição:** O sistema deve permitir que usuários autentiquem-se com username e senha.  
**Entradas:** Username, Senha  
**Processamento:**

1. Validar se usuário existe
2. Verificar senha criptografada
3. Gerar tokens JWT (access + refresh)
4. Registrar último login

**Saídas:** Access Token, Refresh Token, Dados do usuário

#### RF-001.2 - Logout

**Prioridade:** Média  
**Descrição:** O sistema deve permitir que usuários encerrem sua sessão.  
**Processamento:** Invalidar tokens (blacklist)

#### RF-001.3 - Renovação de Token

**Prioridade:** Alta  
**Descrição:** O sistema deve permitir renovar o access token usando o refresh token.  
**Entradas:** Refresh Token  
**Saídas:** Novo Access Token

### 3.2 Módulo: Gestão de Usuários (F-002)

#### RF-002.1 - Cadastrar Usuário

**Prioridade:** Alta  
**Ator:** ADMIN  
**Descrição:** Permitir cadastro de novos usuários do sistema.  
**Campos:** Username, Email, Senha, Perfil (Role), Ativo  
**Validações:**

- Username único (mínimo 3 caracteres)
- Email válido e único
- Senha forte (mínimo 8 caracteres, letras, números)

#### RF-002.2 - Listar Usuários

**Prioridade:** Média  
**Ator:** ADMIN  
**Descrição:** Listar todos os usuários com filtros e paginação.  
**Filtros:** Username, Email, Ativo, Perfil

#### RF-002.3 - Atualizar Usuário

**Prioridade:** Média  
**Ator:** ADMIN  
**Descrição:** Alterar dados de um usuário.  
**Restrições:** Não permitir alteração de username

#### RF-002.4 - Ativar/Desativar Usuário

**Prioridade:** Média  
**Ator:** ADMIN  
**Descrição:** Habilitar ou desabilitar acesso de um usuário.

### 3.3 Módulo: Gestão de Alunos (F-003)

#### RF-003.1 - Cadastrar Aluno

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN  
**Descrição:** Cadastrar novo aluno na biblioteca.  
**Campos:** Matrícula, Nome, CPF, Email, Telefone, Data Nascimento, Curso  
**Validações:**

- Matrícula única
- CPF válido e único
- Email válido e único

#### RF-003.2 - Listar Alunos

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN  
**Filtros:** Nome, Matrícula, Curso, Status

#### RF-003.3 - Atualizar Aluno

**Prioridade:** Média  
**Ator:** ADMIN, LIBRARIAN

#### RF-003.4 - Consultar Histórico

**Prioridade:** Média  
**Ator:** ADMIN, LIBRARIAN, STUDENT (próprio)  
**Descrição:** Visualizar histórico completo de empréstimos de um aluno.

### 3.4 Módulo: Gestão de Acervo (F-004)

#### RF-004.1 - Cadastrar Livro

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN  
**Campos:** ISBN, Título, Subtítulo, Autor, Editora, Ano, Categoria, Sinopse, Palavras-chave

#### RF-004.2 - Cadastrar Exemplar

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN  
**Campos:** Código de Barras, Condição, Data Aquisição  
**RN:** Atualizar contador de exemplares disponíveis

#### RF-004.3 - Consultar Acervo

**Prioridade:** Alta  
**Ator:** Todos  
**Busca:** Título, Autor, ISBN, Palavras-chave  
**Filtros:** Categoria, Disponibilidade, Ano

#### RF-004.4 - Atualizar Livro

**Prioridade:** Média  
**Ator:** ADMIN, LIBRARIAN

#### RF-004.5 - Remover Livro

**Prioridade:** Baixa  
**Ator:** ADMIN  
**Restrição:** Só permitir se não houver empréstimos ativos

### 3.5 Módulo: Empréstimos (F-005)

#### RF-005.1 - Registrar Empréstimo

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN  
**Entradas:** Matrícula Aluno, ISBN Livro, Código Exemplar  
**Processamento:**

1. Validar aluno ativo
2. Verificar limite de empréstimos (RN-001)
3. Verificar disponibilidade do exemplar
4. Criar registro de empréstimo
5. Atualizar status do exemplar
6. Calcular data de devolução (RN-002)

#### RF-005.2 - Registrar Devolução

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN  
**Processamento:**

1. Localizar empréstimo ativo
2. Verificar atraso e calcular multa (RN-003)
3. Atualizar status do empréstimo
4. Liberar exemplar
5. Verificar fila de reservas

#### RF-005.3 - Renovar Empréstimo

**Prioridade:** Média  
**Ator:** ADMIN, LIBRARIAN, STUDENT (próprio)  
**Restrições (RN-004):**

- Máximo de 2 renovações
- Não permitir se houver reserva para o livro
- Não permitir se em atraso

#### RF-005.4 - Listar Empréstimos

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN  
**Filtros:** Aluno, Livro, Status, Atrasados

#### RF-005.5 - Quittar Multa

**Prioridade:** Média  
**Ator:** ADMIN, LIBRARIAN  
**Descrição:** Registrar pagamento de multa.

### 3.6 Módulo: Reservas (F-006)

#### RF-006.1 - Criar Reserva

**Prioridade:** Alta  
**Ator:** ADMIN, LIBRARIAN, STUDENT  
**Entradas:** Matrícula, ISBN  
**Processamento:**

1. Verificar se livro existe
2. Verificar se não há exemplares disponíveis
3. Adicionar à fila (RN-006)
4. Calcular data de expiração (RN-005)

#### RF-006.2 - Cancelar Reserva

**Prioridade:** Média  
**Ator:** ADMIN, LIBRARIAN, STUDENT (própria)  
**Processamento:**

1. Remover reserva
2. Reorganizar fila (atualizar posições)

#### RF-006.3 - Listar Reservas

**Prioridade:** Média  
**Filtros:** Aluno, Livro, Status

#### RF-006.4 - Notificar Disponibilidade

**Prioridade:** Média  
**Descrição:** Quando exemplar for devolvido e houver reserva, notificar próximo da fila (RN-010).

### 3.7 Módulo: Relatórios (F-007)

#### RF-007.1 - Dashboard Estatístico

**Prioridade:** Alta  
**Métricas:**

- Total de livros
- Total de alunos ativos
- Empréstimos ativos
- Multas pendentes
- Empréstimos atrasados (top 5)
- Livros mais emprestados (top 5)

#### RF-007.2 - Relatório de Empréstimos

**Prioridade:** Média  
**Filtros:** Período, Aluno, Livro, Status

#### RF-007.3 - Relatório Financeiro

**Prioridade:** Média  
**Descrição:** Multas cobradas, pendentes, perdoadas.

### 3.8 Módulo: Configurações (F-008)

#### RF-008.1 - Configurar Parâmetros

**Prioridade:** Média  
**Ator:** ADMIN  
**Parâmetros:**

- Dias de empréstimo (padrão: 14)
- Taxa de multa diária (padrão: R$ 1,00)
- Máximo de empréstimos por aluno (padrão: 5)
- Máximo de renovações (padrão: 2)
- Dias para reserva (padrão: 3)

---

## 4. Requisitos Não-Funcionais

### 4.1 Requisitos de Interface

#### RNF-001 - Interface Web

O sistema deve ser acessível via navegador web moderno.

#### RNF-002 - Responsividade

A interface deve se adaptar a telas de 320px (mobile) até 1920px (desktop).

#### RNF-003 - Acessibilidade

Conformidade com WCAG 2.1 nível AA.

### 4.2 Requisitos de Performance

#### RNF-004 - Tempo de Resposta

95% das requisições devem responder em menos de 2 segundos.

#### RNF-005 - Concorrência

Suportar até 100 usuários simultâneos.

#### RNF-006 - Disponibilidade

99.5% de uptime mensal.

### 4.3 Requisitos de Segurança

#### RNF-007 - Autenticação

Uso de JWT com expiração de 1 hora (access token) e 7 dias (refresh token).

#### RNF-008 - Autorização

Controle de acesso baseado em papéis (RBAC).

#### RNF-009 - Senhas

Armazenamento com BCrypt (custo 12).

#### RNF-010 - Comunicação

HTTPS obrigatório em produção.

#### RNF-011 - Proteção de Dados

Dados sensíveis (CPF) criptografados no banco.

### 4.4 Requisitos de Manutenibilidade

#### RNF-012 - Código

Cobertura de testes mínima de 70%.

#### RNF-013 - Documentação

Código documentado com JavaDoc.

#### RNF-014 - Logs

Logs estruturados em JSON para auditoria.

### 4.5 Requisitos de Portabilidade

#### RNF-015 - Containers

Suporte a deploy via Docker.

#### RNF-016 - Banco de Dados

Compatível com PostgreSQL 15+.

---

## 5. Regras de Negócio


| ID     | Regra                  | Descrição                                                  | Implementado |
| ------ | ---------------------- | ---------------------------------------------------------- | ------------ |
| RN-001 | Limite de Empréstimos  | Aluno só pode ter N empréstimos simultâneos (configurável) | ✅            |
| RN-002 | Prazo de Empréstimo    | Empréstimo tem prazo de 14 dias (configurável)             | ✅            |
| RN-003 | Multa por Atraso       | Multa de R$ 1,00 por dia de atraso (configurável)          | ✅            |
| RN-004 | Limite de Renovações   | Máximo 2 renovações por empréstimo                         | ✅            |
| RN-005 | Expiração de Reserva   | Reserva expira em 3 dias (configurável)                    | ✅            |
| RN-006 | Ordenação da Fila      | Fila de reserva ordenada por data de criação               | ✅            |
| RN-007 | Aluno Ativo            | Apenas alunos ATIVOS podem pegar emprestado                | ❌            |
| RN-008 | Disponibilidade        | Livro só pode ser emprestado se houver exemplar disponível | ✅            |
| RN-009 | Notificação de Atraso  | Sistema deve notificar aluno em atraso                     | ❌            |
| RN-010 | Notificação de Reserva | Sistema deve notificar quando reserva estiver disponível   | ❌            |


---

## 6. Matriz de Rastreabilidade


| Requisito | Caso de Uso | Componente            | Status |
| --------- | ----------- | --------------------- | ------ |
| RF-001.1  | UC-001      | AuthController        | ✅      |
| RF-001.2  | UC-002      | AuthController        | ✅      |
| RF-001.3  | UC-003      | AuthController        | ✅      |
| RF-002.1  | UC-004      | UserController        | ✅      |
| RF-002.2  | UC-005      | UserController        | ✅      |
| RF-002.3  | UC-006      | UserController        | ✅      |
| RF-002.4  | UC-007      | UserController        | ✅      |
| RF-003.1  | UC-009      | StudentController     | ✅      |
| RF-003.2  | UC-010      | StudentController     | ✅      |
| RF-003.3  | UC-011      | StudentController     | ✅      |
| RF-003.4  | UC-012      | -                     | ❌      |
| RF-004.1  | UC-014      | BookController        | ✅      |
| RF-004.2  | UC-018      | -                     | ⚠️     |
| RF-004.3  | UC-015      | BookController        | ✅      |
| RF-005.1  | UC-020      | LoanController        | ⚠️     |
| RF-005.2  | UC-021      | LoanController        | ⚠️     |
| RF-005.3  | UC-022      | LoanController        | ⚠️     |
| RF-005.4  | UC-023      | LoanController        | ✅      |
| RF-006.1  | UC-027      | ReservationController | ⚠️     |
| RF-006.2  | UC-028      | ReservationController | ✅      |
| RF-007.1  | UC-031      | ReportController      | ⚠️     |
| RF-008.1  | UC-036-038  | SettingsController    | ✅      |


**Legenda:**

- ✅ Implementado completamente
- ⚠️ Parcialmente implementado
- ❌ Não implementado

---

## 7. Apêndices

### 7.1 Modelo de Dados

Ver documento `01-modelagem-dados/01-analise-modelagem.md`

### 7.2 Contrato de API

Ver documento `05-api-contracts/01-openapi-spec.yaml`

---

**Histórico de Revisões**


| Versão | Data       | Autor         | Alterações     |
| ------ | ---------- | ------------- | -------------- |
| 1.0    | 29/03/2026 | Equipe WISELY | Versão inicial |


