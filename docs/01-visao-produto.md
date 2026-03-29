# Documento de Visão do Produto
## WISELY - Sistema de Gerenciamento de Biblioteca

**Versão:** 1.0  
**Data:** 29/03/2026  
**Status:** Aprovado

---

## 1. Introdução

### 1.1 Propósito
Este documento define a visão de alto nível do sistema WISELY, descrevendo o problema a ser resolvido, o escopo da solução, os stakeholders envolvidos e as funcionalidades principais.

### 1.2 Escopo
O WISELY é um sistema web completo para gerenciamento de bibliotecas acadêmicas, abrangendo:
- Controle de acervo e exemplares físicos
- Gestão de empréstimos e devoluções
- Fila de reservas ordenada
- Cálculo automático de multas por atraso
- Autenticação e autorização baseada em papéis
- Relatórios estatísticos para tomada de decisões

### 1.3 Definições e Acrônimos

| Termo | Definição |
|-------|-----------|
| WISELY | Nome do produto - Sistema de Gerenciamento de Biblioteca |
| ISBN | International Standard Book Number |
| JWT | JSON Web Token |
| RBAC | Role-Based Access Control |
| UC | Use Case (Caso de Uso) |
| RN | Regra de Negócio |

---

## 2. Posicionamento

### 2.1 Oportunidade de Negócio
Instituições de ensino enfrentam desafios no gerenciamento de bibliotecas:
- Processos manuais propensos a erros
- Falta de controle em tempo real do acervo
- Dificuldade em rastrear empréstimos e atrasos
- Ausência de integração entre catálogo e disponibilidade
- Segurança insuficiente nos dados dos usuários

### 2.2 Instrução do Problema

| Elemento | Descrição |
|----------|-----------|
| **O problema é** | A falta de um sistema integrado e seguro para gestão de bibliotecas acadêmicas |
| **Afeta** | Bibliotecários, alunos e administradores de instituições de ensino |
| **Cujo impacto é** | Atrasos no atendimento, perda de livros, multas não calculadas corretamente, insatisfação dos usuários |
| **Uma solução bem-sucedida seria** | Um sistema web moderno, seguro e fácil de usar que automatize os processos da biblioteca |

### 2.3 Instrução de Posição do Produto

| Elemento | Descrição |
|----------|-----------|
| **Para** | Bibliotecas de instituições de ensino (faculdades, universidades, escolas) |
| **Que** | Precisam gerenciar acervo, empréstimos e reservas de forma eficiente |
| **O WISELY** | É um sistema de gerenciamento de biblioteca |
| **Que** | Oferece controle completo do acervo, empréstimos automatizados, fila de reservas e relatórios estatísticos |
| **Diferente de** | Planilhas, sistemas legados ou soluções genéricas |
| **Nosso produto** | Foi projetado especificamente para bibliotecas acadêmicas, com foco em segurança, usabilidade e integração |

---

## 3. Stakeholders

### 3.1 Stakeholders Primários

| Stakeholder | Interesse | Papel no Sistema |
|-------------|-----------|------------------|
| **Aluno** | Consultar catálogo, fazer reservas, acompanhar empréstimos | Usuário final do serviço da biblioteca |
| **Bibliotecário** | Gerenciar empréstimos, cadastrar livros, atender usuários | Operador do sistema no dia a dia |
| **Administrador** | Configurar parâmetros, gerenciar usuários, visualizar relatórios | Gestor do sistema e tomador de decisões |

### 3.2 Stakeholders Secundários

| Stakeholder | Interesse |
|-------------|-----------|
| **Direção da Instituição** | Relatórios gerenciais, controle de recursos |
| **Equipe de TI** | Manutenção, segurança, disponibilidade |
| **Equipe de Desenvolvimento** | Evolução do produto, correções |

---

## 4. Visão Geral do Produto

### 4.1 Perspectiva do Produto
O WISELY é um sistema web composto por:
- **Frontend:** Aplicação Next.js 14 com interface moderna e responsiva
- **Backend:** API REST em Spring Boot 3.2 com autenticação JWT
- **Banco de Dados:** PostgreSQL 15 para persistência relacional

### 4.2 Arquitetura de Alto Nível

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENTE                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  Navegador Web (Chrome, Firefox, Safari, Edge)          │   │
│  │  - Interface responsiva                                 │   │
│  │  - Acessibilidade WCAG 2.1                              │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │ HTTPS
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      FRONTEND (Next.js)                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │  Páginas     │  │  Componentes │  │  Hooks & Serviços    │  │
│  │  - Login     │  │  - Tabelas   │  │  - useAuth           │  │
│  │  - Dashboard │  │  - Formulários│  │  - useApi           │  │
│  │  - Acervo    │  │  - Modais    │  │  - TanStack Query    │  │
│  └──────────────┘  └──────────────┘  └──────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │ JSON/HTTPS
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     BACKEND (Spring Boot)                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │  Controllers │  │   Services   │  │    Repositories      │  │
│  │  REST API    │  │  Regras Neg. │  │    Spring Data JPA   │  │
│  │  - /api/auth │  │  - Emprést.  │  │    - PostgreSQL      │  │
│  │  - /api/books│  │  - Reservas  │  │                      │  │
│  └──────────────┘  └──────────────┘  └──────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### 4.3 Funcionalidades Principais

#### Módulo 1: Autenticação e Segurança
- Login com usuário e senha
- Autenticação JWT (access token + refresh token)
- Controle de acesso baseado em papéis (ADMIN, LIBRARIAN, STUDENT)
- Proteção de rotas e endpoints

#### Módulo 2: Gerenciamento de Acervo
- Cadastro de livros com metadados completos
- Controle de exemplares físicos individuais
- Categorização e busca avançada
- Controle de disponibilidade em tempo real

#### Módulo 3: Gerenciamento de Alunos
- Cadastro de alunos com dados pessoais
- Vinculação com conta de usuário
- Controle de status (ATIVO, INATIVO, SUSPENSO)
- Histórico de empréstimos

#### Módulo 4: Empréstimos e Devoluções
- Registro de empréstimos com data de devolução
- Cálculo automático de multas por atraso
- Renovação de empréstimos (limite configurável)
- Controle de exemplares específicos

#### Módulo 5: Reservas
- Fila de espera ordenada por data
- Notificação quando livro disponível
- Expiração automática de reservas
- Cancelamento de reservas

#### Módulo 6: Relatórios
- Dashboard com KPIs em tempo real
- Empréstimos atrasados
- Livros mais emprestados
- Alunos mais ativos
- Relatório financeiro de multas

#### Módulo 7: Configurações
- Prazo de empréstimo
- Taxa de multa diária
- Limite de empréstimos por aluno
- Limite de renovações

---

## 5. Restrições e Premissas

### 5.1 Restrições Técnicas

| ID | Restrição | Descrição |
|----|-----------|-----------|
| R-001 | Navegador | Suporte a Chrome 90+, Firefox 88+, Safari 14+, Edge 90+ |
| R-002 | Resolução | Interface otimizada para 1366x768 ou superior |
| R-003 | Conectividade | Requer conexão com internet/intranet |
| R-004 | Banco de Dados | PostgreSQL 15 ou superior |
| R-005 | Java | JDK 17 ou superior para backend |
| R-006 | Node.js | Versão 18 ou superior para frontend |

### 5.2 Restrições de Negócio

| ID | Restrição | Descrição |
|----|-----------|-----------|
| R-007 | Horário de Funcionamento | Empréstimos apenas durante horário configurado |
| R-008 | Limite de Empréstimos | Máximo 5 livros por aluno (configurável) |
| R-009 | Prazo de Empréstimo | Padrão de 14 dias (configurável) |
| R-010 | Multa | R$ 1,00 por dia de atraso (configurável) |

### 5.3 Premissas

| ID | Premissa | Descrição |
|----|----------|-----------|
| P-001 | Disponibilidade | Sistema deve estar disponível 24/7 |
| P-002 | Backup | Backup diário do banco de dados |
| P-003 | Treinamento | Bibliotecários serão treinados no sistema |
| P-004 | Hardware | Servidor adequado para carga esperada |

---

## 6. Critérios de Sucesso

### 6.1 Métricas de Negócio

| Métrica | Meta | Medição |
|---------|------|---------|
| Tempo médio de atendimento | < 3 minutos | Tempo de empréstimo no sistema |
| Taxa de erro em empréstimos | < 1% | Erros de digitação/registro |
| Satisfação dos usuários | > 4.0/5.0 | Pesquisa de satisfação |
| Redução de atrasos | 30% | Comparativo com sistema anterior |

### 6.2 Métricas Técnicas

| Métrica | Meta | Medição |
|---------|------|---------|
| Disponibilidade | 99.5% | Uptime do sistema |
| Tempo de resposta | < 2s | 95% das requisições |
| Cobertura de testes | > 70% | Testes unitários e integração |
| Vulnerabilidades críticas | 0 | Scan de segurança |

---

## 7. Riscos

| ID | Risco | Probabilidade | Impacto | Mitigação |
|----|-------|---------------|---------|-----------|
| RS-001 | Resistência à mudança dos usuários | Média | Alto | Treinamento, comunicação, suporte |
| RS-002 | Indisponibilidade do sistema | Baixa | Alto | Monitoramento, backup, redundância |
| RS-003 | Perda de dados | Baixa | Crítico | Backup diário, DR plan |
| RS-004 | Vulnerabilidades de segurança | Média | Alto | Code review, scan, atualizações |
| RS-005 | Performance com grande volume | Média | Médio | Testes de carga, otimização |

---

## 8. Referências

1. Documento de Especificação de Requisitos - WISELY
2. Documento de Casos de Uso - WISELY
3. Documentação Arquitetural C4 - WISELY
4. Especificação OpenAPI 3.0 - WISELY API

---

**Histórico de Revisões**

| Versão | Data | Autor | Alterações |
|--------|------|-------|------------|
| 1.0 | 29/03/2026 | Equipe WISELY | Versão inicial |
