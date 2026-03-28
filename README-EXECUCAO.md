# WISELY Library System - Guia de Execução

> Sistema de Gerenciamento de Biblioteca - Frameworks de Desenvolvimento

---

## 📋 Pré-requisitos

- Docker 24.x ou superior
- Docker Compose 2.x ou superior
- Java 17 (JDK) - para desenvolvimento backend
- Maven 3.9+ - para desenvolvimento backend
- Node.js 20+ - para desenvolvimento frontend

---

## 🚀 FASE 0: Infraestrutura (PostgreSQL)

Esta fase configura apenas o banco de dados com dados de demonstração.

### 1. Subir PostgreSQL e PGAdmin

```bash
# Na raiz do projeto
docker-compose up -d
```

Isso irá subir:
- **PostgreSQL** (porta 5432) - Banco de dados com schema e seed
- **PGAdmin** (porta 5050) - Interface web para gerenciar o banco

### 2. Verificar se subiu corretamente

```bash
# Ver logs do PostgreSQL
docker-compose logs postgres

# Deve mostrar: "database system is ready to accept connections"
```

### 3. Acessar PGAdmin

- URL: http://localhost:5050
- Email: `admin@wisely.library`
- Senha: `admin`

**Para conectar no banco pelo PGAdmin:**
1. Clique em "Add New Server"
2. Na aba General, nomeie: `WISELY Local`
3. Na aba Connection:
   - Host: `postgres`
   - Port: `5432`
   - Database: `wisely_library`
   - Username: `postgres`
   - Password: `postgres`

### 4. Verificar dados de demonstração

```bash
# Conectar ao banco via docker
docker exec -it wisely-postgres psql -U postgres -d wisely_library -c "
SELECT 'USUÁRIOS' as tipo, COUNT(*) as total FROM users
UNION ALL SELECT 'ALUNOS', COUNT(*) FROM students
UNION ALL SELECT 'LIVROS', COUNT(*) FROM books
UNION ALL SELECT 'EMPRÉSTIMOS ATIVOS', COUNT(*) FROM loans WHERE status IN ('ATIVO', 'RENOVADO');
"
```

**Resultado esperado:**
```
       tipo        | total 
-------------------+-------
 USUÁRIOS          |     3
 ALUNOS            |    20
 LIVROS            |    50
 EMPRÉSTIMOS ATIVOS|    15
```

---

## 💻 FASE 1 e 2: Backend (Spring Boot)

Após a Fase 1 e 2 estarem implementadas (código no diretório `backend/`):

### Opção A: Executar localmente (recomendado para desenvolvimento)

```bash
# 1. Certifique-se que PostgreSQL está rodando
docker-compose ps

# 2. No diretório backend
cd backend

# 3. Executar
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Ou com Maven instalado
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

O backend estará em: http://localhost:8080

### Opção B: Build com Docker

```bash
# Build da imagem
docker build -t wisely-backend ./backend

# Executar
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/wisely_library \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  wisely-backend
```

---

## 🎨 FASE 3: Frontend (Next.js)

Após a Fase 3 estar implementada (código no diretório `frontend/`):

### Opção A: Executar localmente (recomendado para desenvolvimento)

```bash
# 1. Certifique-se que backend está rodando

# 2. No diretório frontend
cd frontend

# 3. Instalar dependências (primeira vez)
npm install

# 4. Executar em modo desenvolvimento
npm run dev
```

O frontend estará em: http://localhost:3000

### Opção B: Build com Docker

```bash
# Build da imagem
docker build -t wisely-frontend ./frontend

# Executar
docker run -p 3000:3000 \
  -e NEXT_PUBLIC_API_URL=http://localhost:8080/api \
  wisely-frontend
```

---

## 🚀 Executar TUDO com Docker (Após todas as fases)

Quando todas as fases estiverem completas (código backend e frontend prontos):

```bash
# Usar o docker-compose completo
docker-compose -f docker-compose.full.yml up -d
```

Isso irá subir:
- PostgreSQL (5432)
- Backend (8080)
- Frontend (3000)
- PGAdmin (5050)

---

## 🔑 Credenciais de Acesso

### Usuários do Sistema

| Usuário | Senha | Perfil | Descrição |
|---------|-------|--------|-----------|
| admin | admin123 | ADMIN | Acesso total ao sistema |
| bibliotecario | biblio123 | LIBRARIAN | Gerencia acervo e empréstimos |
| aluno | aluno123 | STUDENT | Consulta e faz reservas |

### PGAdmin
- Email: `admin@wisely.library`
- Senha: `admin`

### PostgreSQL
- Host: `localhost` (ou `postgres` dentro do Docker network)
- Porta: `5432`
- Database: `wisely_library`
- Usuário: `postgres`
- Senha: `postgres`

---

## 🧪 Testar API

### Login (obter token)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

Resposta:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "username": "admin",
  "email": "admin@wisely.library",
  "roles": ["ADMIN"]
}
```

### Listar livros

```bash
curl http://localhost:8080/api/books \
  -H "Authorization: Bearer SEU_TOKEN_AQUI"
```

### Swagger UI

Acesse: http://localhost:8080/swagger-ui.html

---

## 📊 Dataset de Demonstração

O banco vem populado com:

| Entidade | Quantidade | Detalhes |
|----------|------------|----------|
| Usuários | 3 | admin, bibliotecario, aluno |
| Alunos | 20 | Vários cursos, 2 suspensos |
| Livros | 50 | 7 categorias diferentes |
| Exemplares | ~180 | 3-4 cópias por livro |
| Empréstimos Ativos | 15 | 6 atrasados com multas |
| Empréstimos Devolvidos | 15+ | Histórico completo |
| Reservas Ativas | 8 | Fila de espera |
| Reservas Atendidas | 2 | Convertidas em empréstimos |

### Livros em destaque
- **Clean Code** (Robert C. Martin) - Tecnologia
- **O Senhor dos Anéis** (J.R.R. Tolkien) - Ficção
- **1984** (George Orwell) - Distopia
- **Sapiens** (Yuval Noah Harari) - Ciências

### Alunos de exemplo
- Ana Paula Silva - Engenharia de Software
- João Pedro Santos - Engenharia Civil
- Maria Fernanda Costa - Medicina
- Pedro Henrique Lima - Direito

---

## 🛠️ Comandos Úteis

### Docker

```bash
# Subir apenas PostgreSQL (Fase 0)
docker-compose up -d

# Ver logs
docker-compose logs -f postgres
docker-compose logs -f pgadmin

# Parar todos os serviços
docker-compose down

# Parar e limpar tudo (incluindo dados)
docker-compose down -v

# Status dos containers
docker-compose ps
```

### Backend

```bash
cd backend

# Compilar
./mvnw clean package

# Executar
./mvnw spring-boot:run

# Testes
./mvnw test

# Perfil de desenvolvimento
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Frontend

```bash
cd frontend

# Instalar dependências
npm install

# Executar em desenvolvimento
npm run dev

# Build de produção
npm run build

# Executar build de produção
npm start

# Lint
npm run lint
```

---

## 🐛 Troubleshooting

### PostgreSQL não inicia

```bash
# Verificar logs
docker-compose logs postgres

# Reset completo (remove dados)
docker-compose down -v
docker-compose up -d
```

### Porta 5432 já em uso

```bash
# Encontrar processo
sudo lsof -i :5432

# Matar processo ou mudar porta no docker-compose.yml
```

### Backend não conecta ao banco

Verifique se:
1. PostgreSQL está rodando: `docker-compose ps`
2. As credenciais em `application-dev.yml` estão corretas
3. O host é `localhost` (fora do Docker) ou `postgres` (dentro do Docker)

### Frontend não encontra API

Verifique:
1. Backend está rodando: http://localhost:8080/actuator/health
2. `NEXT_PUBLIC_API_URL` está configurado corretamente

### Erro de permissão no Maven (Linux/Mac)

```bash
chmod +x backend/mvnw
```

### Node modules corrompidos

```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

---

## 📁 Estrutura do Projeto

```
WISELY-FD/
├── 01-modelagem-dados/          # DDL e seed
│   ├── 02-ddl-script.sql        # Schema do banco
│   └── 03-seed-dataset.sql      # Dados de demonstração
├── 02-arquitetura/              # Documentação C4
├── 03-wireframes/               # Especificação UI
├── 04-artefatos-agentes/        # Prompts para geração
├── 05-api-contracts/            # OpenAPI spec
├── backend/                     # Código Spring Boot (Fases 1-2)
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                    # Código Next.js (Fase 3)
│   ├── app/
│   ├── components/
│   ├── package.json
│   └── Dockerfile
├── docker-compose.yml           # Fase 0: PostgreSQL + PGAdmin
├── docker-compose.full.yml      # Completo (após todas fases)
└── README-EXECUCAO.md           # Este arquivo
```

---

## 📅 Fluxo de Desenvolvimento

### Fase 0 (Atual) ✅
```bash
# Apenas infraestrutura
docker-compose up -d
# Acesse: http://localhost:5050 (PGAdmin)
```

### Fase 1-2 (Backend)
```bash
# Terminal 1: Banco
docker-compose up -d

# Terminal 2: Backend
cd backend
./mvnw spring-boot:run

# Teste: http://localhost:8080/swagger-ui.html
```

### Fase 3 (Frontend)
```bash
# Terminal 1: Banco
docker-compose up -d

# Terminal 2: Backend
cd backend && ./mvnw spring-boot:run

# Terminal 3: Frontend
cd frontend && npm install && npm run dev

# Acesse: http://localhost:3000
```

---

**Data de Geração**: 28/03/2026  
**Versão**: 1.1
