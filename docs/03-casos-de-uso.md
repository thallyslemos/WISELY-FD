# Documento de Casos de Uso
## WISELY - Sistema de Gerenciamento de Biblioteca

**Versão:** 1.0  
**Data:** 29/03/2026

---

## Sumário Executivo

Este documento descreve os casos de uso do sistema WISELY, organizados por módulos funcionais, com seus fluxos principais, alternativos e status de implementação.

**Legenda de Status:**
- ✅ **Implementado** - Funcionalidade completa
- ⚠️ **Parcial** - Funcionalidade parcial ou com bugs
- ❌ **Não Implementado** - Ainda não desenvolvido

---

## 1. Módulo: Autenticação

### UC-001: Login no Sistema
| Campo | Descrição |
|-------|-----------|
| **Nome** | Login no Sistema |
| **Código** | UC-001 |
| **Ator Principal** | Usuário (ADMIN, LIBRARIAN, STUDENT) |
| **Pré-condições** | Usuário possui credenciais válidas |
| **Pós-condições** | Sessão iniciada, tokens JWT gerados |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Usuário acessa página de login
2. Usuário informa username e senha
3. Sistema valida credenciais
4. Sistema gera access token e refresh token
5. Sistema registra último login
6. Sistema redireciona para dashboard

**Fluxos Alternativos:**
- **3a. Credenciais inválidas:** Sistema exibe mensagem de erro
- **3b. Usuário inativo:** Sistema informa conta desativada

---

### UC-002: Logout do Sistema
| Campo | Descrição |
|-------|-----------|
| **Nome** | Logout |
| **Código** | UC-002 |
| **Ator Principal** | Usuário autenticado |
| **Pós-condições** | Tokens invalidados |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Usuário clica em "Sair"
2. Sistema invalida tokens
3. Sistema redireciona para página de login

---

### UC-003: Renovar Token
| Campo | Descrição |
|-------|-----------|
| **Nome** | Renovar Token de Acesso |
| **Código** | UC-003 |
| **Ator Principal** | Sistema (automático) |
| **Pré-condições** | Refresh token válido |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Access token expira
2. Sistema automaticamente envia refresh token
3. Sistema recebe novo access token
4. Requisição original é executada

---

## 2. Módulo: Gerenciamento de Usuários

### UC-004: Cadastrar Usuário
| Campo | Descrição |
|-------|-----------|
| **Nome** | Cadastrar Usuário |
| **Código** | UC-004 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN acessa tela de usuários
2. Clica em "Novo Usuário"
3. Preenche: username, email, senha, perfil
4. Sistema valida dados
5. Sistema criptografa senha
6. Sistema salva usuário

**Validações:**
- Username único, mínimo 3 caracteres
- Email válido e único
- Senha: mínimo 8 caracteres, letras e números

---

### UC-005: Listar Usuários
| Campo | Descrição |
|-------|-----------|
| **Nome** | Listar Usuários |
| **Código** | UC-005 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN acessa tela de usuários
2. Sistema exibe lista paginada
3. ADMIN pode filtrar por: username, email, status, perfil
4. ADMIN pode ordenar por colunas

---

### UC-006: Atualizar Usuário
| Campo | Descrição |
|-------|-----------|
| **Nome** | Atualizar Usuário |
| **Código** | UC-006 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN seleciona usuário na lista
2. Clica em "Editar"
3. Altera dados permitidos
4. Sistema valida
5. Sistema salva alterações

---

### UC-007: Desativar/Ativar Usuário
| Campo | Descrição |
|-------|-----------|
| **Nome** | Desativar/Ativar Usuário |
| **Código** | UC-007 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN seleciona usuário
2. Clica em "Desativar" ou "Ativar"
3. Sistema altera flag 'active'
4. Usuário desativado não consegue mais logar

---

## 3. Módulo: Gerenciamento de Alunos

### UC-009: Cadastrar Aluno
| Campo | Descrição |
|-------|-----------|
| **Nome** | Cadastrar Aluno |
| **Código** | UC-009 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Ator acessa tela de alunos
2. Clica em "Novo Aluno"
3. Preenche: matrícula, nome, CPF, email, telefone, data nascimento, curso
4. Sistema valida dados
5. Sistema salva aluno

**Validações:**
- Matrícula única
- CPF válido (formato e dígitos verificadores)
- Email válido e único

---

### UC-010: Listar Alunos
| Campo | Descrição |
|-------|-----------|
| **Nome** | Listar Alunos |
| **Código** | UC-010 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Ator acessa tela de alunos
2. Sistema exibe lista com: nome, matrícula, curso, status
3. Ator pode buscar por nome, matrícula
4. Ator pode filtrar por curso, status

---

### UC-011: Atualizar Aluno
| Campo | Descrição |
|-------|-----------|
| **Nome** | Atualizar Aluno |
| **Código** | UC-011 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Ator seleciona aluno
2. Clica em "Editar"
3. Altera dados permitidos (não pode alterar matrícula)
4. Sistema valida e salva

---

### UC-012: Visualizar Histórico do Aluno
| Campo | Descrição |
|-------|-----------|
| **Nome** | Visualizar Histórico de Empréstimos |
| **Código** | UC-012 |
| **Ator Principal** | ADMIN, LIBRARIAN, STUDENT (próprio) |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. Ator seleciona aluno
2. Clica em "Ver Histórico"
3. Sistema exibe lista de todos os empréstimos do aluno
4. Sistema mostra estatísticas: total, ativos, atrasados, multas

---

### UC-013: Suspender Aluno
| Campo | Descrição |
|-------|-----------|
| **Nome** | Suspender Aluno |
| **Código** | UC-013 |
| **Ator Principal** | ADMIN |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. ADMIN seleciona aluno
2. Clica em "Suspender"
3. Sistema altera status para SUSPENSO
4. Sistema bloqueia novos empréstimos
5. Sistema exige quitação de pendências para reativar

---

## 4. Módulo: Gerenciamento de Acervo

### UC-014: Cadastrar Livro
| Campo | Descrição |
|-------|-----------|
| **Nome** | Cadastrar Livro |
| **Código** | UC-014 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Ator acessa tela de acervo
2. Clica em "Novo Livro"
3. Preenche: ISBN, título, subtítulo, autor, editora, ano, categoria, gênero, sinopse
4. Sistema valida ISBN
5. Sistema salva livro

---

### UC-015: Listar Livros
| Campo | Descrição |
|-------|-----------|
| **Nome** | Listar Livros |
| **Código** | UC-015 |
| **Ator Principal** | Todos |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Usuário acessa tela de acervo
2. Sistema exibe lista com: título, autor, categoria, disponíveis
3. Usuário pode buscar por: título, autor, ISBN
4. Usuário pode filtrar por: categoria, disponibilidade

---

### UC-016: Atualizar Livro
| Campo | Descrição |
|-------|-----------|
| **Nome** | Atualizar Livro |
| **Código** | UC-016 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Ator seleciona livro
2. Clica em "Editar"
3. Altera dados permitidos (não pode alterar ISBN)
4. Sistema valida e salva

---

### UC-017: Excluir Livro
| Campo | Descrição |
|-------|-----------|
| **Nome** | Excluir Livro |
| **Código** | UC-017 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN seleciona livro
2. Clica em "Excluir"
3. Sistema verifica se há empréstimos ativos
4. Se não houver, sistema remove livro

**Fluxo Alternativo:**
- **3a. Há empréstimos ativos:** Sistema exibe erro e não permite exclusão

---

### UC-018: Cadastrar Exemplar
| Campo | Descrição |
|-------|-----------|
| **Nome** | Cadastrar Exemplar Físico |
| **Código** | UC-018 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ⚠️ Parcial (via seeder apenas) |

**Fluxo Principal:**
1. Ator seleciona livro
2. Clica em "Adicionar Exemplar"
3. Preenche: código de barras, condição, data aquisição
4. Sistema incrementa contador de exemplares
5. Sistema salva exemplar

---

## 5. Módulo: Empréstimos

### UC-020: Registrar Empréstimo
| Campo | Descrição |
|-------|-----------|
| **Nome** | Registrar Empréstimo |
| **Código** | UC-020 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ⚠️ Parcial (Backend OK, falta UI completa) |

**Fluxo Principal:**
1. Bibliotecário escaneia matrícula do aluno
2. Sistema busca e exibe dados do aluno
3. Bibliotecário escaneia código do livro/exemplar
4. Sistema verifica disponibilidade
5. Sistema verifica limite de empréstimos do aluno (RN-001)
6. Sistema verifica status do aluno (RN-007)
7. Sistema calcula data de devolução (RN-002)
8. Sistema registra empréstimo
9. Sistema atualiza status do exemplar
10. Sistema gera comprovante

**Fluxos Alternativos:**
- **4a. Livro indisponível:** Sistema sugere reserva
- **5a. Limite excedido:** Sistema bloqueia e informa limite
- **6a. Aluno suspenso:** Sistema bloqueia e informa motivo

---

### UC-021: Registrar Devolução
| Campo | Descrição |
|-------|-----------|
| **Nome** | Registrar Devolução |
| **Código** | UC-021 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ⚠️ Parcial (Backend OK, falta UI completa) |

**Fluxo Principal:**
1. Bibliotecário escaneia código do exemplar
2. Sistema localiza empréstimo ativo
3. Sistema verifica se há atraso
4. Se houver atraso, calcula multa (RN-003)
5. Sistema atualiza empréstimo como devolvido
6. Sistema libera exemplar
7. Sistema verifica se há reserva para o livro
8. Se houver, notifica próximo da fila (RN-010)

---

### UC-022: Renovar Empréstimo
| Campo | Descrição |
|-------|-----------|
| **Nome** | Renovar Empréstimo |
| **Código** | UC-022 |
| **Ator Principal** | ADMIN, LIBRARIAN, STUDENT (próprio) |
| **Status** | ⚠️ Parcial (Backend OK, falta UI) |

**Fluxo Principal:**
1. Usuário seleciona empréstimo ativo
2. Clica em "Renovar"
3. Sistema verifica limite de renovações (RN-004)
4. Sistema verifica se há reserva para o livro
5. Sistema verifica se não está em atraso
6. Sistema estende data de devolução
7. Sistema incrementa contador de renovações

**Fluxos Alternativos:**
- **3a. Limite atingido:** Sistema informa limite excedido
- **4a. Há reserva:** Sistema não permite renovação
- **5a. Em atraso:** Sistema exige devolução primeiro

---

### UC-023: Listar Empréstimos
| Campo | Descrição |
|-------|-----------|
| **Nome** | Listar Empréstimos |
| **Código** | UC-023 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Ator acessa tela de empréstimos
2. Sistema exibe lista com: aluno, livro, data empréstimo, devolução prevista, status, multa
3. Ator pode filtrar por: aluno, livro, status, atrasados
4. Ator pode ordenar por colunas

---

### UC-024: Calcular Multa
| Campo | Descrição |
|-------|-----------|
| **Nome** | Calcular Multa |
| **Código** | UC-024 |
| **Ator Principal** | Sistema (automático) |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Sistema verifica diariamente empréstimos atrasados
2. Para cada empréstimo atrasado:
   - Calcula dias de atraso
   - Multiplica por taxa diária (RN-003)
   - Atualiza valor da multa

---

### UC-025: Quittar Multa
| Campo | Descrição |
|-------|-----------|
| **Nome** | Registrar Pagamento de Multa |
| **Código** | UC-025 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. Ator localiza empréstimo com multa
2. Clica em "Quitar Multa"
3. Sistema registra pagamento
4. Sistema atualiza status da multa para PAGO
5. Sistema gera recibo

---

### UC-026: Notificar Atraso
| Campo | Descrição |
|-------|-----------|
| **Nome** | Notificar Atraso |
| **Código** | UC-026 |
| **Ator Principal** | Sistema (automático) |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. Sistema identifica empréstimos atrasados
2. Envia email para aluno (RN-009)
3. Registra envio da notificação
4. Repete a cada X dias configurável

---

## 6. Módulo: Reservas

### UC-027: Criar Reserva
| Campo | Descrição |
|-------|-----------|
| **Nome** | Criar Reserva |
| **Código** | UC-027 |
| **Ator Principal** | ADMIN, LIBRARIAN, STUDENT |
| **Status** | ⚠️ Parcial (Backend OK, falta UI) |

**Fluxo Principal:**
1. Usuário busca livro no acervo
2. Se não houver exemplares disponíveis, clica em "Reservar"
3. Sistema verifica se aluno já não tem reserva para o mesmo livro
4. Sistema adiciona aluno à fila (RN-006)
5. Sistema calcula data de expiração (RN-005)
6. Sistema confirma reserva com posição na fila

---

### UC-028: Cancelar Reserva
| Campo | Descrição |
|-------|-----------|
| **Nome** | Cancelar Reserva |
| **Código** | UC-028 |
| **Ator Principal** | ADMIN, LIBRARIAN, STUDENT (própria) |
| **Status** | ✅ Implementado (bug corrigido) |

**Fluxo Principal:**
1. Usuário/localiza reserva
2. Clica em "Cancelar"
3. Sistema remove reserva
4. Sistema reorganiza fila (atualiza posições)
5. Sistema confirma cancelamento

---

### UC-029: Listar Fila de Reservas
| Campo | Descrição |
|-------|-----------|
| **Nome** | Listar Fila de Reservas |
| **Código** | UC-029 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. Ator seleciona livro
2. Clica em "Ver Fila"
3. Sistema exibe lista ordenada: posição, aluno, data reserva, data expiração

---

### UC-030: Notificar Disponibilidade
| Campo | Descrição |
|-------|-----------|
| **Nome** | Notificar Reserva Disponível |
| **Código** | UC-030 |
| **Ator Principal** | Sistema (automático) |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. Livro é devolvido
2. Sistema verifica se há reserva ativa
3. Sistema identifica próximo da fila
4. Sistema envia email de notificação (RN-010)
5. Sistema registra notificação
6. Reserva fica disponível por 3 dias para retirada

---

## 7. Módulo: Relatórios

### UC-031: Dashboard Estatístico
| Campo | Descrição |
|-------|-----------|
| **Nome** | Visualizar Dashboard |
| **Código** | UC-031 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ⚠️ Parcial (com bugs corrigidos) |

**Fluxo Principal:**
1. Ator acessa dashboard
2. Sistema exibe cards: Total Livros, Alunos Ativos, Empréstimos Ativos, Multas Pendentes
3. Sistema exibe lista: Empréstimos Atrasados (top 5)
4. Sistema exibe ranking: Livros Mais Emprestados (top 5)

---

### UC-032: Relatório de Empréstimos
| Campo | Descrição |
|-------|-----------|
| **Nome** | Gerar Relatório de Empréstimos |
| **Código** | UC-032 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. Ator acessa relatórios
2. Seleciona período (data início, data fim)
3. Seleciona filtros opcionais: aluno, livro, status
4. Sistema gera relatório com:
   - Total de empréstimos
   - Por status (ativo, devolvido, atrasado)
   - Por período
   - Por categoria
5. Sistema permite exportar PDF/Excel

---

### UC-033: Relatório de Multas
| Campo | Descrição |
|-------|-----------|
| **Nome** | Gerar Relatório Financeiro |
| **Código** | UC-033 |
| **Ator Principal** | ADMIN |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. ADMIN acessa relatórios financeiros
2. Seleciona período
3. Sistema exibe:
   - Total de multas aplicadas
   - Total recebido
   - Total pendente
   - Lista de débitos por aluno
4. Sistema permite exportar

---

### UC-034: Livros Mais Emprestados
| Campo | Descrição |
|-------|-----------|
| **Nome** | Ranking de Livros |
| **Código** | UC-034 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ⚠️ Parcial (apenas no dashboard) |

**Fluxo Principal:**
1. Ator acessa relatório
2. Seleciona período e limite (top 10, 20, etc.)
3. Sistema exibe ranking com: posição, título, autor, quantidade de empréstimos

---

### UC-035: Alunos Mais Ativos
| Campo | Descrição |
|-------|-----------|
| **Nome** | Ranking de Alunos |
| **Código** | UC-035 |
| **Ator Principal** | ADMIN, LIBRARIAN |
| **Status** | ❌ Não Implementado |

**Fluxo Principal:**
1. Ator acessa relatório
2. Seleciona período
3. Sistema exibe ranking com: posição, nome, matrícula, curso, quantidade de empréstimos

---

## 8. Módulo: Configurações

### UC-036: Configurar Prazo de Empréstimo
| Campo | Descrição |
|-------|-----------|
| **Nome** | Configurar Prazo de Empréstimo |
| **Código** | UC-036 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN acessa configurações
2. Altera valor "Dias de Empréstimo" (padrão: 14)
3. Sistema valida (valor positivo)
4. Sistema salva configuração

---

### UC-037: Configurar Taxa de Multa
| Campo | Descrição |
|-------|-----------|
| **Nome** | Configurar Taxa de Multa |
| **Código** | UC-037 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN acessa configurações
2. Altera valor "Taxa de Multa Diária" (padrão: R$ 1,00)
3. Sistema valida (valor >= 0)
4. Sistema salva configuração

---

### UC-038: Configurar Limite de Empréstimos
| Campo | Descrição |
|-------|-----------|
| **Nome** | Configurar Limite por Aluno |
| **Código** | UC-038 |
| **Ator Principal** | ADMIN |
| **Status** | ✅ Implementado |

**Fluxo Principal:**
1. ADMIN acessa configurações
2. Altera valor "Máximo de Empréstimos por Aluno" (padrão: 5)
3. Sistema valida (valor > 0)
4. Sistema salva configuração

---

## 9. Resumo de Implementação

### Por Módulo

| Módulo | Total | ✅ Implementado | ⚠️ Parcial | ❌ Não Implementado | % Completo |
|--------|-------|-----------------|------------|---------------------|------------|
| Autenticação | 3 | 3 | 0 | 0 | 100% |
| Usuários | 4 | 4 | 0 | 0 | 100% |
| Alunos | 5 | 2 | 0 | 3 | 40% |
| Acervo | 5 | 3 | 1 | 1 | 60% |
| Empréstimos | 6 | 2 | 3 | 1 | 42% |
| Reservas | 4 | 2 | 1 | 1 | 63% |
| Relatórios | 5 | 0 | 2 | 3 | 20% |
| Configurações | 3 | 3 | 0 | 0 | 100% |
| **TOTAL** | **35** | **19** | **7** | **9** | **54%** |

### Prioridades Pendentes

**Alta Prioridade:**
1. UC-012 - Visualizar Histórico do Aluno
2. UC-020 - Registrar Empréstimo (UI)
3. UC-021 - Registrar Devolução (UI)

**Média Prioridade:**
4. UC-025 - Quittar Multa
5. UC-032 - Relatório de Empréstimos
6. UC-033 - Relatório de Multas

**Baixa Prioridade:**
7. UC-013 - Suspender Aluno
8. UC-018 - Cadastrar Exemplar (UI)
9. UC-026, UC-030 - Notificações por email

---

**Histórico de Revisões**

| Versão | Data | Autor | Alterações |
|--------|------|-------|------------|
| 1.0 | 29/03/2026 | Equipe WISELY | Versão inicial com status de implementação |
