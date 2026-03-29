# WISELY Library System - Documentação Completa

## 📋 Resumo do Projeto

Sistema de Gerenciamento de Biblioteca desenvolvido como projeto acadêmico para a disciplina de Frameworks de Desenvolvimento.

<!-- GIF em /docs/assets/wisely.gif-->
![Demonstração interface](/docs/assets/wisely.gif)


### Tecnologias
- **Backend**: Spring Boot 3.2, Java 17, PostgreSQL 15
- **Frontend**: Next.js 14, React 18, TypeScript, Tailwind CSS
- **Segurança**: JWT, Spring Security, RBAC

---

## 📁 Estrutura da Documentação

```
wisely-library-docs/
├── 01-modelagem-dados/
│   ├── 01-analise-modelagem.md    # Análise e gaps identificados
│   └── 02-ddl-script.sql          # Script SQL completo
├── 02-arquitetura/
│   └── 01-visao-arquitetural-c4.md # Diagramas C4
├── 03-wireframes/
│   └── 01-wireframes-documentacao.md # Especificação de telas
├── 04-artefatos-agentes/
│   ├── 01-agent-backend-entities.md   # Prompt: Entidades JPA
│   ├── 02-agent-backend-repositories.md # Prompt: Repositórios
│   ├── 03-agent-backend-services.md     # Prompt: Services
│   ├── 04-agent-backend-controllers.md  # Prompt: Controllers
│   └── 05-agent-frontend.md             # Prompt: Frontend
└── 05-api-contracts/
    └── 01-openapi-spec.yaml       # Especificação OpenAPI
```

---

## ✅ Checklist de Prontidão para Desenvolvimento

### Modelagem de Dados
- [x] Entidades principais identificadas e documentadas
- [x] Entidades de segurança (User, Role, Permission) incluídas
- [x] Relacionamentos N:N corretamente modelados
- [x] Tipos ENUM definidos para status
- [x] Constraints de integridade documentadas
- [x] Índices de performance especificados
- [x] Triggers de auditoria definidos
- [x] Script DDL completo e executável

### Arquitetura
- [x] Diagrama de Contexto (C4 Nível 1)
- [x] Diagrama de Containers (C4 Nível 2)
- [x] Diagrama de Componentes Backend (C4 Nível 3)
- [x] Diagrama de Fluxo de Dados (Empréstimo)
- [x] Diagrama de Segurança (JWT)
- [x] Diagrama de Implantação (Docker)
- [x] Stack tecnológica detalhada
- [x] Decisões arquiteturais documentadas (ADRs)

### Interface
- [x] Wireframes de todas as telas principais
- [x] Especificação de Design System (cores, tipografia)
- [x] Fluxos de navegação documentados
- [x] Componentes identificados

### API
- [x] Especificação OpenAPI 3.0 completa
- [x] Todos os endpoints documentados
- [x] Schemas de request/response definidos
- [x] Códigos de resposta mapeados
- [x] Segurança (JWT) configurada

### Artefatos para Agentes
- [x] Prompt para Entidades JPA
- [x] Prompt para Repositórios
- [x] Prompt para Services
- [x] Prompt para Controllers
- [x] Prompt para Frontend

---

## 🚀 Como Usar com Programação Agentica (Hearnes)

### Ordem de Implementação Recomendada

#### Fase 1: Backend - Fundação
1. **Entidades JPA** → Use `01-agent-backend-entities.md`
2. **Repositórios** → Use `02-agent-backend-repositories.md`
3. **Configuração de Segurança** → Implemente JWT + Spring Security

#### Fase 2: Backend - Negócio
4. **Services** → Use `03-agent-backend-services.md`
5. **Controllers** → Use `04-agent-backend-controllers.md`
6. **Tratamento de Exceções** → Implemente GlobalExceptionHandler

#### Fase 3: Frontend
7. **Configuração do Projeto** → Use `05-agent-frontend.md`
8. **Páginas Principais** → Dashboard, Login
9. **CRUDs** → Books, Students, Loans

#### Fase 4: Integração
10. **Testes de API** → Use OpenAPI spec
11. **Integração Frontend-Backend**
12. **Testes End-to-End**

---

## 📊 Mapeamento de Responsáveis

| Membro | Área | Artefato de Referência |
|--------|------|----------------------|
| Mirian | Modelagem BD | `01-modelagem-dados/` |
| Rogério | Backend Entidades | `01-agent-backend-entities.md` |
| Khian | Backend Segurança | `01-agent-backend-entities.md` (User, Role) |
| Cristóvão | Backend Services | `03-agent-backend-services.md` |
| Brendon | Backend API | `04-agent-backend-controllers.md` |
| Magno | Frontend UI | `05-agent-frontend.md` |
| Thallys | Frontend Integração | `05-agent-frontend.md` |

---

## 🔧 Comandos Úteis

### Backend (Spring Boot)
```bash
# Iniciar projeto
cd backend
./mvnw spring-boot:run

# Compilar
./mvnw clean package

# Testes
./mvnw test
```

### Frontend (Next.js)
```bash
# Iniciar projeto
cd frontend
npm install
npm run dev

# Build
npm run build

# Testes
npm test
```

### Banco de Dados (PostgreSQL)
```bash
# Executar DDL
psql -U postgres -d wisely_library -f 01-modelagem-dados/02-ddl-script.sql
```

---

## 📋 Análise da Modelagem Original

### Gaps Identificados e Corrigidos

| Problema | Solução Aplicada |
|----------|-----------------|
| Faltavam tabelas de segurança | Adicionadas: users, roles, permissions, user_roles |
| Falta campo sinopse em books | Adicionado campo TEXT |
| Falta campo data_nascimento em students | Adicionado campo DATE |
| Falta tabela de categorias | Criada tabela categories |
| Não havia controle de exemplares individuais | Criada tabela book_copies |
| Status como VARCHAR | Convertido para ENUMs tipados |
| Falta auditoria | Adicionados created_at, updated_at em todas as tabelas |

### Status Final
✅ **MODELAGEM PRONTA PARA DESENVOLVIMENTO**

---

## 📚 Referências

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Next.js Documentation](https://nextjs.org/docs)
- [shadcn/ui Components](https://ui.shadcn.com/)
- [OpenAPI Specification](https://swagger.io/specification/)
- [C4 Model](https://c4model.com/)

---

## 📝 Notas para Desenvolvimento

### Convenções de Código
- **Java**: CamelCase para métodos/variáveis, PascalCase para classes
- **TypeScript**: Mesma convenção do Java
- **Banco**: snake_case para tabelas e colunas
- **API**: RESTful, plural para recursos (`/books`, `/loans`)

### Padrões
- Repository Pattern para acesso a dados
- DTO Pattern para transferência de dados
- Dependency Injection em todas as camadas
- SOLID principles

### Segurança
- Senhas hasheadas com BCrypt (custo 12)
- JWT com expiração de 1 hora (access) e 7 dias (refresh)
- CORS configurado para origens específicas
- Validação de entrada em todos os endpoints

---

**Data de Geração**: 28/03/2026  
**Versão**: 1.0  
**Autor**: Engenharia de Software - Análise Agentica
