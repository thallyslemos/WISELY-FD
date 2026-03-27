-- ============================================================
-- WISELY - Sistema de Gerenciamento de Biblioteca
-- Script DDL Completo - PostgreSQL 15+
-- ============================================================
-- Versão: 1.0
-- Data: 2026-03-28
-- Autor: Engenharia de Software - Análise Agentica
-- ============================================================

-- ============================================================
-- 1. EXTENSÕES E CONFIGURAÇÕES
-- ============================================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- 2. TIPOS ENUM (DOMÍNIOS)
-- ============================================================
DO $$
BEGIN
    -- Roles de usuário
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'user_role') THEN
        CREATE TYPE user_role AS ENUM ('ADMIN', 'LIBRARIAN', 'STUDENT');
    END IF;
    
    -- Status de empréstimo
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'loan_status') THEN
        CREATE TYPE loan_status AS ENUM ('ATIVO', 'DEVOLVIDO', 'ATRASADO', 'RENOVADO');
    END IF;
    
    -- Status de multa
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'fine_status') THEN
        CREATE TYPE fine_status AS ENUM ('PENDENTE', 'PAGO', 'PERDOADO');
    END IF;
    
    -- Status de reserva
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'reservation_status') THEN
        CREATE TYPE reservation_status AS ENUM ('ATIVA', 'ATENDIDA', 'CANCELADA', 'EXPIRADA');
    END IF;
    
    -- Status de exemplar
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'copy_status') THEN
        CREATE TYPE copy_status AS ENUM ('DISPONIVEL', 'EMPRESTADO', 'RESERVADO', 'MANUTENCAO', 'PERDIDO');
    END IF;
    
    -- Status de aluno
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'student_status') THEN
        CREATE TYPE student_status AS ENUM ('ATIVO', 'INATIVO', 'SUSPENSO');
    END IF;
    
    -- Condição do exemplar
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'copy_condition') THEN
        CREATE TYPE copy_condition AS ENUM ('NOVO', 'BOM', 'REGULAR', 'RUIM');
    END IF;
END$$;

-- ============================================================
-- 3. TABELAS DE SEGURANÇA (RBAC)
-- ============================================================

-- Tabela: users (Usuários do sistema)
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    active BOOLEAN DEFAULT TRUE,
    email_verified BOOLEAN DEFAULT FALSE,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE users IS 'Usuários do sistema para autenticação';
COMMENT ON COLUMN users.password_hash IS 'Senha criptografada com bcrypt (custo 12)';

-- Tabela: roles (Perfis de acesso)
CREATE TABLE IF NOT EXISTS roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name user_role NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE roles IS 'Perfis de acesso do sistema (RBAC)';

-- Tabela: permissions (Permissões granulares)
CREATE TABLE IF NOT EXISTS permissions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    resource VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(resource, action)
);

COMMENT ON TABLE permissions IS 'Permissões granulares por recurso e ação';

-- Tabela: user_roles (Relacionamento N:N usuários-perfis)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assigned_by UUID REFERENCES users(id),
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

COMMENT ON TABLE user_roles IS 'Relacionamento entre usuários e seus perfis';

-- Tabela: role_permissions (Relacionamento N:N perfis-permissões)
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id UUID NOT NULL,
    permission_id UUID NOT NULL,
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    granted_by UUID REFERENCES users(id),
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

COMMENT ON TABLE role_permissions IS 'Permissões atribuídas a cada perfil';

-- ============================================================
-- 4. TABELAS DE CONFIGURAÇÃO
-- ============================================================

-- Tabela: library_settings (Configurações do sistema)
CREATE TABLE IF NOT EXISTS library_settings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    dias_emprestimo INTEGER NOT NULL DEFAULT 14 CHECK (dias_emprestimo > 0),
    max_emprestimos_por_aluno INTEGER NOT NULL DEFAULT 3 CHECK (max_emprestimos_por_aluno > 0),
    taxa_multa_diaria DECIMAL(10,2) NOT NULL DEFAULT 1.00 CHECK (taxa_multa_diaria >= 0),
    max_reservas_por_livro INTEGER NOT NULL DEFAULT 5 CHECK (max_reservas_por_livro > 0),
    max_renovacoes INTEGER NOT NULL DEFAULT 2 CHECK (max_renovacoes >= 0),
    dias_para_reserva INTEGER NOT NULL DEFAULT 7 CHECK (dias_para_reserva > 0),
    horario_funcionamento JSONB DEFAULT '{"segunda":"08:00-18:00","terca":"08:00-18:00","quarta":"08:00-18:00","quinta":"08:00-18:00","sexta":"08:00-18:00"}'::jsonb,
    email_notificacoes VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_by UUID REFERENCES users(id)
);

COMMENT ON TABLE library_settings IS 'Configurações parametrizáveis do sistema';

-- Inserir configuração padrão
INSERT INTO library_settings (id, dias_emprestimo, max_emprestimos_por_aluno, taxa_multa_diaria, max_reservas_por_livro, max_renovacoes, dias_para_reserva)
VALUES (uuid_generate_v4(), 14, 3, 1.00, 5, 2, 7)
ON CONFLICT DO NOTHING;

-- ============================================================
-- 5. TABELAS DE DOMÍNIO
-- ============================================================

-- Tabela: categories (Categorias de livros)
CREATE TABLE IF NOT EXISTS categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao TEXT,
    cor VARCHAR(7) DEFAULT '#3B82F6',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE categories IS 'Categorias/classificações dos livros';

-- ============================================================
-- 6. TABELAS PRINCIPAIS
-- ============================================================

-- Tabela: students (Alunos/Usuários da biblioteca)
CREATE TABLE IF NOT EXISTS students (
    matricula VARCHAR(20) PRIMARY KEY,
    user_id UUID UNIQUE REFERENCES users(id) ON DELETE SET NULL,
    nome VARCHAR(150) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    telefone VARCHAR(15),
    data_nascimento DATE,
    endereco TEXT,
    curso VARCHAR(100),
    status student_status DEFAULT 'ATIVO',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE students IS 'Alunos cadastrados na biblioteca';
COMMENT ON COLUMN students.user_id IS 'Ligação com tabela de autenticação (opcional)';

-- Tabela: books (Catálogo de livros)
CREATE TABLE IF NOT EXISTS books (
    isbn VARCHAR(13) PRIMARY KEY,
    categoria_id UUID REFERENCES categories(id) ON DELETE SET NULL,
    titulo VARCHAR(200) NOT NULL,
    subtitulo VARCHAR(200),
    autor VARCHAR(100) NOT NULL,
    co_autores VARCHAR(300),
    editora VARCHAR(100),
    ano_publicacao INTEGER,
    edicao VARCHAR(20),
    genero VARCHAR(50),
    idioma VARCHAR(30) DEFAULT 'Português',
    total_exemplares INTEGER NOT NULL DEFAULT 0 CHECK (total_exemplares >= 0),
    exemplares_disponiveis INTEGER NOT NULL DEFAULT 0 CHECK (exemplares_disponiveis >= 0),
    sinopse TEXT,
    palavras_chave VARCHAR(500),
    capa_url VARCHAR(500),
    localizacao VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_exemplares CHECK (exemplares_disponiveis <= total_exemplares)
);

COMMENT ON TABLE books IS 'Catálogo de livros da biblioteca';
COMMENT ON COLUMN books.isbn IS 'ISBN-10 ou ISBN-13 (sem hífens)';

-- Tabela: book_copies (Exemplares físicos)
CREATE TABLE IF NOT EXISTS book_copies (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    livro_isbn VARCHAR(13) NOT NULL REFERENCES books(isbn) ON DELETE CASCADE,
    codigo_barras VARCHAR(50) NOT NULL UNIQUE,
    status copy_status DEFAULT 'DISPONIVEL',
    aquisicao_data DATE,
    aquisicao_tipo VARCHAR(30),
    valor_aquisicao DECIMAL(10,2) CHECK (valor_aquisicao >= 0),
    condicao copy_condition DEFAULT 'NOVO',
    observacoes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE book_copies IS 'Exemplares físicos individuais rastreáveis';

-- Tabela: reservations (Reservas em fila)
CREATE TABLE IF NOT EXISTS reservations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    aluno_matricula VARCHAR(20) NOT NULL REFERENCES students(matricula) ON DELETE CASCADE,
    livro_isbn VARCHAR(13) NOT NULL REFERENCES books(isbn) ON DELETE CASCADE,
    posicao_fila INTEGER NOT NULL CHECK (posicao_fila > 0),
    status reservation_status DEFAULT 'ATIVA',
    data_reserva TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_expiracao DATE NOT NULL,
    notificado_em TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(livro_isbn, aluno_matricula, status) WHERE status = 'ATIVA'
);

COMMENT ON TABLE reservations IS 'Fila de reservas por livro';
COMMENT ON COLUMN reservations.posicao_fila IS 'Posição na fila (1 = primeiro)';

-- Tabela: loans (Empréstimos)
CREATE TABLE IF NOT EXISTS loans (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    aluno_matricula VARCHAR(20) NOT NULL REFERENCES students(matricula) ON DELETE RESTRICT,
    livro_isbn VARCHAR(13) NOT NULL REFERENCES books(isbn) ON DELETE RESTRICT,
    copy_id UUID NOT NULL REFERENCES book_copies(id) ON DELETE RESTRICT,
    reserva_id UUID REFERENCES reservations(id) ON DELETE SET NULL,
    data_emprestimo TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_devolucao_prevista DATE NOT NULL,
    data_devolucao_efetiva TIMESTAMP,
    status loan_status DEFAULT 'ATIVO',
    valor_multa DECIMAL(10,2) DEFAULT 0 CHECK (valor_multa >= 0),
    status_multa fine_status,
    renovacoes INTEGER DEFAULT 0 CHECK (renovacoes >= 0),
    bibliotecario_id UUID NOT NULL REFERENCES users(id),
    observacoes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_datas CHECK (data_devolucao_prevista >= data_emprestimo::date)
);

COMMENT ON TABLE loans IS 'Registro de empréstimos e devoluções';
COMMENT ON COLUMN loans.reserva_id IS 'Reserva que originou o empréstimo (se houver)';

-- ============================================================
-- 7. ÍNDICES PARA PERFORMANCE
-- ============================================================

-- Índices para buscas frequentes
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);

CREATE INDEX IF NOT EXISTS idx_students_cpf ON students(cpf);
CREATE INDEX IF NOT EXISTS idx_students_email ON students(email);
CREATE INDEX IF NOT EXISTS idx_students_status ON students(status);

CREATE INDEX IF NOT EXISTS idx_books_titulo ON books(titulo);
CREATE INDEX IF NOT EXISTS idx_books_autor ON books(autor);
CREATE INDEX IF NOT EXISTS idx_books_categoria ON books(categoria_id);
CREATE INDEX IF NOT EXISTS idx_books_palavras_chave ON books USING gin(to_tsvector('portuguese', palavras_chave));

CREATE INDEX IF NOT EXISTS idx_book_copies_livro ON book_copies(livro_isbn);
CREATE INDEX IF NOT EXISTS idx_book_copies_status ON book_copies(status);
CREATE INDEX IF NOT EXISTS idx_book_copies_codigo ON book_copies(codigo_barras);

CREATE INDEX IF NOT EXISTS idx_loans_aluno ON loans(aluno_matricula);
CREATE INDEX IF NOT EXISTS idx_loans_status ON loans(status);
CREATE INDEX IF NOT EXISTS idx_loans_data_prevista ON loans(data_devolucao_prevista);
CREATE INDEX IF NOT EXISTS idx_loans_atrasados ON loans(status, data_devolucao_prevista) WHERE status = 'ATIVO';

CREATE INDEX IF NOT EXISTS idx_reservations_livro ON reservations(livro_isbn);
CREATE INDEX IF NOT EXISTS idx_reservations_status ON reservations(status);
CREATE INDEX IF NOT EXISTS idx_reservations_fila ON reservations(livro_isbn, posicao_fila) WHERE status = 'ATIVA';

-- ============================================================
-- 8. TRIGGERS PARA AUDITORIA
-- ============================================================

-- Função para atualizar updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Aplicar trigger nas tabelas
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_students_updated_at BEFORE UPDATE ON students
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_books_updated_at BEFORE UPDATE ON books
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_loans_updated_at BEFORE UPDATE ON loans
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reservations_updated_at BEFORE UPDATE ON reservations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================
-- 9. DADOS INICIAIS (SEED)
-- ============================================================

-- Inserir roles padrão
INSERT INTO roles (id, name, description) VALUES
    (uuid_generate_v4(), 'ADMIN', 'Administrador do sistema - acesso total'),
    (uuid_generate_v4(), 'LIBRARIAN', 'Bibliotecário - gerencia acervo e empréstimos'),
    (uuid_generate_v4(), 'STUDENT', 'Aluno - pode consultar e fazer reservas')
ON CONFLICT (name) DO NOTHING;

-- Inserir permissões comuns
INSERT INTO permissions (id, resource, action, description) VALUES
    (uuid_generate_v4(), 'users', 'create', 'Criar usuários'),
    (uuid_generate_v4(), 'users', 'read', 'Visualizar usuários'),
    (uuid_generate_v4(), 'users', 'update', 'Atualizar usuários'),
    (uuid_generate_v4(), 'users', 'delete', 'Remover usuários'),
    (uuid_generate_v4(), 'books', 'create', 'Cadastrar livros'),
    (uuid_generate_v4(), 'books', 'read', 'Consultar livros'),
    (uuid_generate_v4(), 'books', 'update', 'Atualizar livros'),
    (uuid_generate_v4(), 'books', 'delete', 'Remover livros'),
    (uuid_generate_v4(), 'loans', 'create', 'Registrar empréstimos'),
    (uuid_generate_v4(), 'loans', 'read', 'Consultar empréstimos'),
    (uuid_generate_v4(), 'loans', 'update', 'Atualizar empréstimos'),
    (uuid_generate_v4(), 'students', 'create', 'Cadastrar alunos'),
    (uuid_generate_v4(), 'students', 'read', 'Consultar alunos'),
    (uuid_generate_v4(), 'students', 'update', 'Atualizar alunos'),
    (uuid_generate_v4(), 'reports', 'read', 'Gerar relatórios')
ON CONFLICT (resource, action) DO NOTHING;

-- Atribuir permissões aos roles
DO $$
DECLARE
    v_admin_id UUID;
    v_librarian_id UUID;
    v_student_id UUID;
BEGIN
    SELECT id INTO v_admin_id FROM roles WHERE name = 'ADMIN';
    SELECT id INTO v_librarian_id FROM roles WHERE name = 'LIBRARIAN';
    SELECT id INTO v_student_id FROM roles WHERE name = 'STUDENT';
    
    -- ADMIN tem todas as permissões
    INSERT INTO role_permissions (role_id, permission_id)
    SELECT v_admin_id, id FROM permissions
    ON CONFLICT DO NOTHING;
    
    -- LIBRARIAN tem permissões de gerenciamento
    INSERT INTO role_permissions (role_id, permission_id)
    SELECT v_librarian_id, id FROM permissions 
    WHERE resource IN ('books', 'loans', 'students', 'reports')
    ON CONFLICT DO NOTHING;
    
    -- STUDENT tem apenas leitura
    INSERT INTO role_permissions (role_id, permission_id)
    SELECT v_student_id, id FROM permissions 
    WHERE action = 'read'
    ON CONFLICT DO NOTHING;
END$$;

-- Categorias padrão
INSERT INTO categories (id, nome, descricao, cor) VALUES
    (uuid_generate_v4(), 'Ficção', 'Livros de ficção literária', '#8B5CF6'),
    (uuid_generate_v4(), 'Não-ficção', 'Livros de não-ficção', '#10B981'),
    (uuid_generate_v4(), 'Ciências', 'Livros científicos e técnicos', '#3B82F6'),
    (uuid_generate_v4(), 'História', 'Livros de história', '#F59E0B'),
    (uuid_generate_v4(), 'Filosofia', 'Livros de filosofia', '#EC4899'),
    (uuid_generate_v4(), 'Tecnologia', 'Livros de tecnologia e computação', '#06B6D4'),
    (uuid_generate_v4(), 'Artes', 'Livros de artes e design', '#EF4444')
ON CONFLICT (nome) DO NOTHING;

-- ============================================================
-- 10. VIEWS PARA RELATÓRIOS
-- ============================================================

-- View: Empréstimos ativos com detalhes
CREATE OR REPLACE VIEW vw_loans_active AS
SELECT 
    l.id,
    l.aluno_matricula,
    s.nome as aluno_nome,
    s.email as aluno_email,
    l.livro_isbn,
    b.titulo as livro_titulo,
    b.autor as livro_autor,
    l.copy_id,
    bc.codigo_barras,
    l.data_emprestimo,
    l.data_devolucao_prevista,
    CURRENT_DATE - l.data_devolucao_prevista as dias_atraso,
    l.valor_multa,
    CASE 
        WHEN CURRENT_DATE > l.data_devolucao_prevista THEN 
            (CURRENT_DATE - l.data_devolucao_prevista) * ls.taxa_multa_diaria
        ELSE 0
    END as multa_calculada
FROM loans l
JOIN students s ON l.aluno_matricula = s.matricula
JOIN books b ON l.livro_isbn = b.isbn
JOIN book_copies bc ON l.copy_id = bc.id
CROSS JOIN library_settings ls
WHERE l.status = 'ATIVO';

-- View: Livros mais emprestados
CREATE OR REPLACE VIEW vw_books_most_loaned AS
SELECT 
    b.isbn,
    b.titulo,
    b.autor,
    COUNT(l.id) as total_emprestimos,
    COUNT(CASE WHEN l.status = 'ATIVO' THEN 1 END) as emprestimos_ativos
FROM books b
LEFT JOIN loans l ON b.isbn = l.livro_isbn
GROUP BY b.isbn, b.titulo, b.autor
ORDER BY total_emprestimos DESC;

-- View: Alunos com empréstimos atrasados
CREATE OR REPLACE VIEW vw_students_overdue AS
SELECT 
    s.matricula,
    s.nome,
    s.email,
    s.telefone,
    COUNT(l.id) as total_atrasados,
    SUM(l.valor_multa) as total_multas
FROM students s
JOIN loans l ON s.matricula = l.aluno_matricula
WHERE l.status = 'ATIVO' AND l.data_devolucao_prevista < CURRENT_DATE
GROUP BY s.matricula, s.nome, s.email, s.telefone;

-- ============================================================
-- FIM DO SCRIPT
-- ============================================================
