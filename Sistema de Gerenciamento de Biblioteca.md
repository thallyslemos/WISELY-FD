**Disciplina: Frameworks de Desenvolvimento**

**Professor: Andrique F. Amorim**

**ETAPA 1**

**PROJETO: DESENVOLVIMENTO BASEADO EM FRAMEWORKS**

**Nome dos membros do grupo:**

MAGNO DOS SANTOS, CRISTÓVÃO MURILO XAVIER DA SILVA, KHIAN GABRIEL BRITO FORTUNATO, MIRIAN MOREIRA MENDONÇA DA COSTA, Rogério Barreto Brasil Dos Santos, Thallys Viana Lemos, BRENDON SOUSA LIMA

**APLICATIVO/SISTEMA A SER DESENVOLVIDO:**

WISELY \- Sistema de Gerenciamento de Biblioteca

# **1\. Fase de Concecao e Planejamento**

## **Justificativa e Objetivos**

O projeto WISELY nasce da identificacao de uma necessidade real em instituicoes de ensino: a falta de um sistema moderno e eficiente para gerenciamento de bibliotecas academicas. Atualmente, muitas bibliotecas ainda operam com processos manuais ou sistemas legados que apresentam limitacoes significativas no controle de acervo, emprestimos, reservas e gerenciamento de usuarios.

Alem disso, a seguranca da informacao e um aspecto critico que muitas vezes e negligenciado em sistemas academicos. A ausencia de controle de acesso, autenticacao robusta e gerenciamento de permissoes expoe dados sensiveis de alunos e operacoes da biblioteca.

A justificativa social e academica para este projeto inclui:

• Reduzir o tempo de atendimento aos usuarios da biblioteca

• Minimizar erros humanos no controle de emprestimos e devolucoes

• Proporcionar acesso rapido e eficiente as informacoes do acervo

• Gerar relatorios estatisticos para apoio a tomada de decisoes

• Implementar seguranca com autenticacao e controle de acesso

• Garantir a confidencialidade e integridade dos dados dos usuarios

**Objetivo Geral:**

Desenvolver um sistema web completo para gerenciamento de biblioteca, utilizando frameworks modernos (Spring Boot e Next.js), que permita o controle eficiente de acervo, emprestimos, reservas e inclua mecanismos de seguranca com autenticacao e autorizacao.

**Objetivos Especificos:**

1. Implementar cadastro e gerenciamento de livros com controle de estoque

2. Desenvolver modulo de controle de emprestimos com calculo automatico de multas

3. Criar sistema de reservas com fila ordenada por livro

4. Implementar gerenciamento de alunos e seus historicos

5. Desenvolver modulo de autenticacao e autorizacao de usuarios

6. Implementar controle de permissoes (administrador, bibliotecario, aluno)

7. Criar sistema de relatorios estatisticos

## **Definicao da Inovacao**

O diferencial inovador do projeto WISELY esta na integracao de uma arquitetura moderna com preocupacoes de seguranca desde o inicio do desenvolvimento:

| Aspecto | Descricao |
| ----- | ----- |
| Arquitetura Limpa | Separacao clara entre camadas (Controller, Service, Repository) |
| Seguranca Integrada | Autenticacao JWT e autorizacao baseada em roles desde o inicio |
| API RESTful | Endpoints bem definidos seguindo padroes HTTP e JSON |
| Interface Moderna | Uso de shadcn/ui com Tailwind CSS para UI responsiva |
| Estruturas Customizadas | Fila ordenada para reservas e controle de estado |

# **2\. Fase de definicao tecnica e de recursos**

## **Levantamento dos dados a serem utilizados**

O sistema consumira e gerenciara os seguintes conjuntos de dados:

| Entidade | Dados Gerenciados |
| ----- | ----- |
| Book (Livro) | ISBN, titulo, autor, quantidade, sinopse, palavras-chave |
| Student (Aluno) | Matricula, nome, CPF, email, telefone, data de nascimento |
| Loan (Emprestimo) | Data do emprestimo, data de devolucao, status, valor da multa |
| Reservation (Reserva) | Data da reserva, posicao na fila, status da reserva |
| LibrarySettings | Prazo de devolucao, valor da multa por dia, limite de emprestimos |

**Dados de Seguranca e Autenticacao:**

| Entidade | Dados de Seguranca |
| ----- | ----- |
| User (Usuario) | Username, senha criptografada, email, status da conta |
| Role (Perfil) | Nome do perfil (ADMIN, LIBRARIAN, STUDENT), permissoes |
| User\_Role | Relacionamento many-to-many entre usuarios e perfis |

## **Selecao de tecnologias**

**Linguagens de estilo e marcacao:**

• HTML5 \- Estrutura das paginas web

• CSS3 / Tailwind CSS \- Estilizacao e responsividade

**Linguagens de programacao:**

• Java 17 \- Linguagem principal do backend

• TypeScript \- Linguagem do frontend com tipagem estatica

**Frameworks back-end e front-end:**

| Tipo | Tecnologia | Descricao |
| ----- | ----- | ----- |
| Backend | Spring Boot 3.2 | Framework Java para criacao de APIs REST |
| Backend | Spring Security | Framework de seguranca e autenticacao |
| Backend | JWT (jjwt) | Tokens JSON Web para autenticacao stateless |
| Frontend | Next.js 14 | Framework React com App Router |
| Frontend | Tailwind CSS 4 | Framework CSS utility-first |
| Frontend | shadcn/ui | Componentes React reutilizaveis e acessiveis |

**Sistemas de Gerencia de Dados:**

• PostgreSQL 15+ \- Banco de dados relacional principal

• Spring Data JPA \- Abstracao de persistencia

• Hibernate \- Implementacao JPA para ORM

# **3\. DESCRICAO DAS ATIVIDADES DO GRUPO**

A divisao de atividades do grupo foi planejada considerando as 7 areas principais do projeto, incluindo a nova camada de seguranca e autenticacao:

| Membro | Papel | Area Principal | Habilidades |
| ----- | ----- | ----- | ----- |
| 1 | Eng. Dados | Modelagem BD | SQL, PostgreSQL, Modelagem ER |
| 2 | Backend Dev | Entidades | Java, JPA, Hibernate |
| 3 | Backend Dev | Seguranca | Spring Security, JWT |
| 4 | Backend Dev | Services | Java, Logica de Negocio |
| 5 | Backend Dev | API REST | REST, Swagger, Controllers |
| 6 | Frontend Dev | UI/UX | React, Tailwind, shadcn/ui |
| 7 | Frontend Dev | Integracao | TypeScript, Auth Context |

**Detalhamento das funcionalidades por membro:**

**Mirian \- Modelagem de Dados e Arquitetura:**

• Modelagem do banco de dados (diagrama ER)

• Criacao de scripts DDL (tabelas, constraints, indices)

• Configuracao do ambiente de desenvolvimento

• Definicao da arquitetura em camadas

**Rogério \- Backend \- Entidades e Repositorios:**

• Implementacao das entidades JPA (Book, Student, Loan, Reservation)

• Desenvolvimento dos repositories (Spring Data JPA)

• Mapeamento objeto-relacional

• Testes unitarios das entidades

**Khian \- Backend \- Seguranca e Autenticacao:**

• Implementacao da entidade User e perfis (Role)

• Configuracao do Spring Security

• Implementacao de JWT para autenticacao stateless

• Controle de acesso baseado em roles (ADMIN, LIBRARIAN, STUDENT)

**Cristóvão  \- Backend \- Servicos e Regras de Negocio:**

• Implementacao da camada de servicos

• Regras de negocio de emprestimos e reservas

• Logica de calculo de multas e prazos

• Validacoes de negocio

**Brendon \- Backend \- API REST:**

• Desenvolvimento dos controllers REST

• Configuracao de CORS

• Documentacao da API com OpenAPI/Swagger

• Tratamento de excecoes globais

**Magno \- Frontend \- Interface e Componentes:**

• Configuracao do projeto Next.js com TypeScript

• Implementacao de componentes com shadcn/ui

• Criacao das paginas (login, dashboard, acervo, emprestimos)

• Implementacao de responsividade e acessibilidade

**Thallys \- Frontend \- Integracao e Autenticacao:**

• Implementacao do contexto de autenticacao

• Gerenciamento de estado de sessao (JWT)

• Integracao frontend-backend (API services)

• Protecao de rotas baseada em permissoes