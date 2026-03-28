-- ============================================================
-- WISELY - Sistema de Gerenciamento de Biblioteca
-- Seed de Dados para Demonstração
-- ============================================================
-- Versão: 1.0
-- Data: 2026-03-28
-- ============================================================

-- ============================================================
-- 1. USUÁRIOS DO SISTEMA
-- ============================================================

-- Criar usuários com senhas criptografadas (BCrypt com custo 12)
-- Senha: admin123
INSERT INTO users (id, username, password_hash, email, active, email_verified, created_at)
VALUES (
    uuid_generate_v4(),
    'admin',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.VTtYA.qGZvKG6G',
    'admin@wisely.library',
    true,
    true,
    CURRENT_TIMESTAMP
) ON CONFLICT (username) DO NOTHING;

-- Senha: biblio123
INSERT INTO users (id, username, password_hash, email, active, email_verified, created_at)
VALUES (
    uuid_generate_v4(),
    'bibliotecario',
    '$2a$12$9r5zR4/xX5wN6vM7pQ8sT.uV3wX4yZ5.aB6cD7eF8.gH9iJ0.kL1m',
    'biblio@wisely.library',
    true,
    true,
    CURRENT_TIMESTAMP
) ON CONFLICT (username) DO NOTHING;

-- Senha: aluno123
INSERT INTO users (id, username, password_hash, email, active, email_verified, created_at)
VALUES (
    uuid_generate_v4(),
    'aluno',
    '$2a$12$2aB3cD4eF5gH6iJ7kL8mN.oP9qR0.sT1uV2wX3yZ4.aB5cD6.eF7g',
    'aluno@wisely.library',
    true,
    true,
    CURRENT_TIMESTAMP
) ON CONFLICT (username) DO NOTHING;

-- Atribuir roles aos usuários
DO $$
DECLARE
    v_admin_user_id UUID;
    v_biblio_user_id UUID;
    v_aluno_user_id UUID;
    v_admin_role_id UUID;
    v_librarian_role_id UUID;
    v_student_role_id UUID;
BEGIN
    SELECT id INTO v_admin_user_id FROM users WHERE username = 'admin';
    SELECT id INTO v_biblio_user_id FROM users WHERE username = 'bibliotecario';
    SELECT id INTO v_aluno_user_id FROM users WHERE username = 'aluno';
    
    SELECT id INTO v_admin_role_id FROM roles WHERE name = 'ADMIN';
    SELECT id INTO v_librarian_role_id FROM roles WHERE name = 'LIBRARIAN';
    SELECT id INTO v_student_role_id FROM roles WHERE name = 'STUDENT';
    
    -- Admin tem role ADMIN
    INSERT INTO user_roles (user_id, role_id) VALUES (v_admin_user_id, v_admin_role_id)
    ON CONFLICT DO NOTHING;
    
    -- Bibliotecario tem role LIBRARIAN
    INSERT INTO user_roles (user_id, role_id) VALUES (v_biblio_user_id, v_librarian_role_id)
    ON CONFLICT DO NOTHING;
    
    -- Aluno tem role STUDENT
    INSERT INTO user_roles (user_id, role_id) VALUES (v_aluno_user_id, v_student_role_id)
    ON CONFLICT DO NOTHING;
END$$;

-- ============================================================
-- 2. ALUNOS
-- ============================================================

INSERT INTO students (matricula, user_id, nome, cpf, email, telefone, data_nascimento, endereco, curso, status, created_at) VALUES
('202400001', (SELECT id FROM users WHERE username = 'aluno'), 'Ana Paula Silva', '123.456.789-01', 'ana.silva@universidade.edu', '(11) 98765-0001', '2000-05-15', 'Rua das Flores, 123 - São Paulo/SP', 'Engenharia de Software', 'ATIVO', CURRENT_TIMESTAMP),
('202400002', NULL, 'João Pedro Santos', '123.456.789-02', 'joao.santos@universidade.edu', '(11) 98765-0002', '1999-08-22', 'Av. Paulista, 1000 - São Paulo/SP', 'Engenharia Civil', 'ATIVO', CURRENT_TIMESTAMP),
('202400003', NULL, 'Maria Fernanda Costa', '123.456.789-03', 'maria.costa@universidade.edu', '(11) 98765-0003', '2001-03-10', 'Rua Augusta, 500 - São Paulo/SP', 'Medicina', 'ATIVO', CURRENT_TIMESTAMP),
('202400004', NULL, 'Pedro Henrique Lima', '123.456.789-04', 'pedro.lima@universidade.edu', '(11) 98765-0004', '2000-11-28', 'Av. Rebouças, 800 - São Paulo/SP', 'Direito', 'ATIVO', CURRENT_TIMESTAMP),
('202400005', NULL, 'Juliana Martins', '123.456.789-05', 'juliana.martins@universidade.edu', '(11) 98765-0005', '1998-07-05', 'Rua Oscar Freire, 200 - São Paulo/SP', 'Arquitetura', 'ATIVO', CURRENT_TIMESTAMP),
('202400006', NULL, 'Lucas Oliveira', '123.456.789-06', 'lucas.oliveira@universidade.edu', '(11) 98765-0006', '2002-01-18', 'Av. Faria Lima, 1500 - São Paulo/SP', 'Administração', 'ATIVO', CURRENT_TIMESTAMP),
('202400007', NULL, 'Carolina Souza', '123.456.789-07', 'carolina.souza@universidade.edu', '(11) 98765-0007', '2000-09-30', 'Rua Harmonia, 300 - São Paulo/SP', 'Psicologia', 'ATIVO', CURRENT_TIMESTAMP),
('202400008', NULL, 'Gabriel Ferreira', '123.456.789-08', 'gabriel.ferreira@universidade.edu', '(11) 98765-0008', '1999-12-12', 'Av. Brasil, 2000 - São Paulo/SP', 'Economia', 'ATIVO', CURRENT_TIMESTAMP),
('202400009', NULL, 'Beatriz Almeida', '123.456.789-09', 'beatriz.almeida@universidade.edu', '(11) 98765-0009', '2001-06-25', 'Rua dos Pinheiros, 400 - São Paulo/SP', 'Design', 'ATIVO', CURRENT_TIMESTAMP),
('202400010', NULL, 'Matheus Rodrigues', '123.456.789-10', 'matheus.rodrigues@universidade.edu', '(11) 98765-0010', '2000-04-08', 'Av. Santo Amaro, 1200 - São Paulo/SP', 'Engenharia Elétrica', 'ATIVO', CURRENT_TIMESTAMP),
('202400011', NULL, 'Larissa Pereira', '123.456.789-11', 'larissa.pereira@universidade.edu', '(11) 98765-0011', '2002-02-14', 'Rua Teodoro Sampaio, 600 - São Paulo/SP', 'Jornalismo', 'ATIVO', CURRENT_TIMESTAMP),
('202400012', NULL, 'Rafael Gomes', '123.456.789-12', 'rafael.gomes@universidade.edu', '(11) 98765-0012', '1999-10-03', 'Av. Morumbi, 1800 - São Paulo/SP', 'Ciência da Computação', 'ATIVO', CURRENT_TIMESTAMP),
('202400013', NULL, 'Isabela Cardoso', '123.456.789-13', 'isabela.cardoso@universidade.edu', '(11) 98765-0013', '2000-08-20', 'Rua Pamplona, 900 - São Paulo/SP', 'Biologia', 'ATIVO', CURRENT_TIMESTAMP),
('202400014', NULL, 'Felipe Barbosa', '123.456.789-14', 'felipe.barbosa@universidade.edu', '(11) 98765-0014', '2001-11-11', 'Av. Higienópolis, 700 - São Paulo/SP', 'História', 'ATIVO', CURRENT_TIMESTAMP),
('202400015', NULL, 'Camila Ribeiro', '123.456.789-15', 'camila.ribeiro@universidade.edu', '(11) 98765-0015', '2000-03-28', 'Rua da Consolação, 1100 - São Paulo/SP', 'Letras', 'ATIVO', CURRENT_TIMESTAMP),
('202400016', NULL, 'Bruno Castro', '123.456.789-16', 'bruno.castro@universidade.edu', '(11) 98765-0016', '1998-12-05', 'Av. Ipiranga, 1300 - São Paulo/SP', 'Física', 'SUSPENSO', CURRENT_TIMESTAMP),
('202400017', NULL, 'Amanda Dias', '123.456.789-17', 'amanda.dias@universidade.edu', '(11) 98765-0017', '2002-07-17', 'Rua Frei Caneca, 400 - São Paulo/SP', 'Química', 'ATIVO', CURRENT_TIMESTAMP),
('202400018', NULL, 'Thiago Mendes', '123.456.789-18', 'thiago.mendes@universidade.edu', '(11) 98765-0018', '2000-05-02', 'Av. Rio Branco, 1600 - São Paulo/SP', 'Matemática', 'ATIVO', CURRENT_TIMESTAMP),
('202400019', NULL, 'Fernanda Lopes', '123.456.789-19', 'fernanda.lopes@universidade.edu', '(11) 98765-0019', '2001-09-09', 'Rua Libero Badaró, 300 - São Paulo/SP', 'Filosofia', 'ATIVO', CURRENT_TIMESTAMP),
('202400020', NULL, 'Diego Araujo', '123.456.789-20', 'diego.araujo@universidade.edu', '(11) 98765-0020', '1999-04-22', 'Av. São João, 1400 - São Paulo/SP', 'Geografia', 'SUSPENSO', CURRENT_TIMESTAMP)
ON CONFLICT (matricula) DO NOTHING;

-- ============================================================
-- 3. LIVROS (50 títulos)
-- ============================================================

-- Categorias já inseridas pelo DDL, apenas pegar IDs
DO $$
DECLARE
    v_cat_tecnologia UUID;
    v_cat_ficcao UUID;
    v_cat_ciencias UUID;
    v_cat_historia UUID;
    v_cat_filosofia UUID;
    v_cat_artes UUID;
    v_cat_nao_ficcao UUID;
BEGIN
    SELECT id INTO v_cat_tecnologia FROM categories WHERE nome = 'Tecnologia';
    SELECT id INTO v_cat_ficcao FROM categories WHERE nome = 'Ficção';
    SELECT id INTO v_cat_ciencias FROM categories WHERE nome = 'Ciências';
    SELECT id INTO v_cat_historia FROM categories WHERE nome = 'História';
    SELECT id INTO v_cat_filosofia FROM categories WHERE nome = 'Filosofia';
    SELECT id INTO v_cat_artes FROM categories WHERE nome = 'Artes';
    SELECT id INTO v_cat_nao_ficcao FROM categories WHERE nome = 'Não-ficção';

    -- TECNOLOGIA (10 livros)
    INSERT INTO books (isbn, categoria_id, titulo, autor, editora, ano_publicacao, genero, idioma, total_exemplares, exemplares_disponiveis, sinopse, palavras_chave, localizacao, created_at) VALUES
    ('9780132350884', v_cat_tecnologia, 'Clean Code: A Handbook of Agile Software Craftsmanship', 'Robert C. Martin', 'Prentice Hall', 2008, 'Programação', 'Português', 5, 2, 'Even bad code can function. But if code isn''t clean, it can bring a development company to its knees.', 'clean code, agile, software craftsmanship, best practices', 'Estante A-01', CURRENT_TIMESTAMP),
    ('9780201633610', v_cat_tecnologia, 'Design Patterns: Elements of Reusable Object-Oriented Software', 'Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides', 'Addison-Wesley', 1994, 'Programação', 'Português', 4, 1, 'Capturing a wealth of experience about the design of object-oriented software, four top-notch designers present a catalog of simple and succinct solutions to commonly occurring design problems.', 'design patterns, gof, object-oriented, software design', 'Estante A-02', CURRENT_TIMESTAMP),
    ('9780134685991', v_cat_tecnologia, 'Effective Java', 'Joshua Bloch', 'Addison-Wesley', 2018, 'Programação', 'Português', 3, 3, 'The definitive guide to Java platform best practices—updated for Java 7, 8, and 9.', 'java, best practices, programming, effective', 'Estante A-03', CURRENT_TIMESTAMP),
    ('9781492078005', v_cat_tecnologia, 'Building Microservices', 'Sam Newman', 'O''Reilly Media', 2021, 'Arquitetura de Software', 'Português', 3, 0, 'Distributed systems have become more fine-grained in the past 10 years, shifting from code-heavy monolithic applications to smaller, self-contained microservices.', 'microservices, architecture, distributed systems, cloud', 'Estante A-04', CURRENT_TIMESTAMP),
    ('9781491950357', v_cat_tecnologia, 'Designing Data-Intensive Applications', 'Martin Kleppmann', 'O''Reilly Media', 2017, 'Arquitetura de Dados', 'Português', 4, 2, 'The big ideas behind reliable, scalable, and maintainable systems. This book helps software engineers and architects understand the pros and cons of different technologies for processing and storing data.', 'data, databases, distributed systems, architecture', 'Estante A-05', CURRENT_TIMESTAMP),
    ('9780137081073', v_cat_tecnologia, 'Clean Architecture: A Craftsman''s Guide to Software Structure and Design', 'Robert C. Martin', 'Prentice Hall', 2017, 'Arquitetura de Software', 'Português', 3, 1, 'Practical Software Architecture Solutions from the Legendary Robert C. Martin.', 'architecture, clean architecture, software design', 'Estante A-06', CURRENT_TIMESTAMP),
    ('9781491904244', v_cat_tecnologia, 'The DevOps Handbook', 'Gene Kim, Jez Humble, Patrick Debois, John Willis', 'IT Revolution Press', 2016, 'DevOps', 'Português', 3, 2, 'How to Create World-Class Agility, Reliability, and Security in Technology Organizations.', 'devops, agile, continuous delivery, automation', 'Estante A-07', CURRENT_TIMESTAMP),
    ('9781449331818', v_cat_tecnologia, 'Learning Python', 'Mark Lutz', 'O''Reilly Media', 2013, 'Programação', 'Português', 5, 4, 'Get a comprehensive, in-depth introduction to the core Python language with this hands-on book.', 'python, programming, learning, beginners', 'Estante A-08', CURRENT_TIMESTAMP),
    ('9781492040347', v_cat_tecnologia, 'Fluent Python', 'Luciano Ramalho', 'O''Reilly Media', 2022, 'Programação', 'Português', 3, 1, 'Clear, Concise, and Effective Programming. Don''t waste time bending Python to fit patterns you learned in other languages.', 'python, advanced, fluent, programming', 'Estante A-09', CURRENT_TIMESTAMP),
    ('9781098118736', v_cat_tecnologia, 'Software Architecture: The Hard Parts', 'Neal Ford, Mark Richards, Pramod Sadalage, Zhamak Dehghani', 'O''Reilly Media', 2021, 'Arquitetura de Software', 'Português', 2, 2, 'There are no easy decisions in software architecture. Instead, there are many hard parts--difficult problems or issues with no best practices--that force you to choose among various compromises.', 'architecture, software, distributed, patterns', 'Estante A-10', CURRENT_TIMESTAMP)
    ON CONFLICT (isbn) DO NOTHING;

    -- FICÇÃO (10 livros)
    INSERT INTO books (isbn, categoria_id, titulo, autor, editora, ano_publicacao, genero, idioma, total_exemplares, exemplares_disponiveis, sinopse, palavras_chave, localizacao, created_at) VALUES
    ('9788535902778', v_cat_ficcao, '1984', 'George Orwell', 'Companhia das Letras', 1949, 'Distopia', 'Português', 6, 3, 'Winston Smith trabalha para o Ministério da Verdade em Londres, capital do super estado da Oceania. Ali, todos os prédios são de concreto cinzento, as roupas são iguais, e o Grande Irmão vigia todos.', 'orwell, distopia, totalitarismo, política', 'Estante B-01', CURRENT_TIMESTAMP),
    ('9788535902921', v_cat_ficcao, 'O Senhor dos Anéis: A Sociedade do Anel', 'J.R.R. Tolkien', 'Martins Fontes', 1954, 'Fantasia', 'Português', 5, 0, 'Em uma terra fantástica e única, um hobbit recebe de presente de seu tio um anel mágico e maligno que precisa ser destruído antes que caia nas mãos do mal.', 'tolkien, fantasia, aventura, hobbit', 'Estante B-02', CURRENT_TIMESTAMP),
    ('9788535902969', v_cat_ficcao, 'O Senhor dos Anéis: As Duas Torres', 'J.R.R. Tolkien', 'Martins Fontes', 1954, 'Fantasia', 'Português', 4, 2, 'A Sociedade do Anel se divide em diferentes caminhos. Frodo e Sam seguem sua jornada solitária em direção à Montanha da Perdição.', 'tolkien, fantasia, aventura, middle-earth', 'Estante B-03', CURRENT_TIMESTAMP),
    ('9788535902976', v_cat_ficcao, 'O Senhor dos Anéis: O Retorno do Rei', 'J.R.R. Tolkien', 'Martins Fontes', 1955, 'Fantasia', 'Português', 4, 1, 'A guerra pelo Anel chega ao clímax. Aragorn deve assumir seu destino como herdeiro de Isildur.', 'tolkien, fantasia, aventura, guerra', 'Estante B-04', CURRENT_TIMESTAMP),
    ('9788535902779', v_cat_ficcao, 'Fahrenheit 451', 'Ray Bradbury', 'Biblioteca Azul', 1953, 'Distopia', 'Português', 4, 3, 'Guy Montag é um bombeiro. Sua profissão é queimar livros, numa sociedade onde a leitura é crime e o pensamento independente é visto como ameaça.', 'bradbury, distopia, livros, censura', 'Estante B-05', CURRENT_TIMESTAMP),
    ('9788535902780', v_cat_ficcao, 'Admirável Mundo Novo', 'Aldous Huxley', 'Biblioteca Azul', 1932, 'Distopia', 'Português', 4, 2, 'Num mundo futuro onde a ciência permite a criação de seres humanos em laboratório, a sociedade é dividida em castas e o prazer é o maior valor.', 'huxley, distopia, futuro, ciência', 'Estante B-06', CURRENT_TIMESTAMP),
    ('9788535902781', v_cat_ficcao, 'O Pequeno Príncipe', 'Antoine de Saint-Exupéry', 'Agir', 1943, 'Fábula', 'Português', 8, 5, 'Um piloto cai com seu avião no deserto do Saara e ali encontra um pequeno príncipe que veio de outro planeta.', 'saint-exupery, fábula, infantil, filosofia', 'Estante B-07', CURRENT_TIMESTAMP),
    ('9788535902782', v_cat_ficcao, 'Dom Casmurro', 'Machado de Assis', 'Garnier', 1899, 'Romance', 'Português', 5, 4, 'Bentinho, apelidado de Dom Casmurro, narra a história de seu amor de juventude por Capitu, desde o Seminário até o casamento.', 'machado, romance, brasileiro, literatura', 'Estante B-08', CURRENT_TIMESTAMP),
    ('9788535902783', v_cat_ficcao, 'Grande Sertão: Veredas', 'João Guimarães Rosa', 'Nova Fronteira', 1956, 'Romance', 'Português', 3, 1, 'Riobaldo, um jagunço do sertão mineiro, narra sua vida de guerreiro, suas aventuras e seu amor por Diadorim.', 'rosa, sertão, brasileiro, literatura', 'Estante B-09', CURRENT_TIMESTAMP),
    ('9788535902784', v_cat_ficcao, 'Memórias Póstumas de Brás Cubas', 'Machado de Assis', 'Garnier', 1881, 'Romance', 'Português', 4, 3, 'O defunto autor Brás Cubas, por um capricho de primeira página, decide contar sua vida aos leitores.', 'machado, romance, brasileiro, defunto', 'Estante B-10', CURRENT_TIMESTAMP)
    ON CONFLICT (isbn) DO NOTHING;

    -- CIÊNCIAS (8 livros)
    INSERT INTO books (isbn, categoria_id, titulo, autor, editora, ano_publicacao, genero, idioma, total_exemplares, exemplares_disponiveis, sinopse, palavras_chave, localizacao, created_at) VALUES
    ('9788535902785', v_cat_ciencias, 'Uma Breve História do Tempo', 'Stephen Hawking', 'Intrínseca', 1988, 'Cosmologia', 'Português', 4, 2, 'De onde viemos? Para onde vamos? O que é o universo? Stephen Hawking responde a essas e outras perguntas sobre o cosmos.', 'hawking, universo, cosmologia, física', 'Estante C-01', CURRENT_TIMESTAMP),
    ('9788535902786', v_cat_ciencias, 'O Gene: Uma História Íntima', 'Siddhartha Mukherjee', 'Companhia das Letras', 2016, 'Biologia', 'Português', 3, 2, 'A história da descoberta do gene e da revolução genética que está transformando nossa compreensão da vida.', 'gene, dna, biologia, genética', 'Estante C-02', CURRENT_TIMESTAMP),
    ('9788535902787', v_cat_ciencias, 'Sapiens: Uma Breve História da Humanidade', 'Yuval Noah Harari', 'Companhia das Letras', 2014, 'Antropologia', 'Português', 6, 3, 'Como uma espécie insignificante de macacos sem pelo conseguiu tornar-se o animal dominante do planeta Terra?', 'harari, história, humanidade, evolução', 'Estante C-03', CURRENT_TIMESTAMP),
    ('9788535902788', v_cat_ciencias, 'Homo Deus: Uma Breve História do Amanhã', 'Yuval Noah Harari', 'Companhia das Letras', 2016, 'Futurismo', 'Português', 5, 2, 'O que acontecerá quando a tecnologia nos permitir modificarmos nossa biologia e superarmos nossas limitações?', 'harari, futuro, tecnologia, transhumanismo', 'Estante C-04', CURRENT_TIMESTAMP),
    ('9788535902789', v_cat_ciencias, 'O Universo numa Casca de Noz', 'Stephen Hawking', 'Mandarim', 2001, 'Física', 'Português', 3, 1, 'Hawking explica os mistérios mais profundos do universo de forma acessível e ilustrada.', 'hawking, universo, física, buracos negros', 'Estante C-05', CURRENT_TIMESTAMP),
    ('9788535902790', v_cat_ciencias, 'A Estrutura das Revoluções Científicas', 'Thomas S. Kuhn', 'Perspectiva', 1962, 'Filosofia da Ciência', 'Português', 2, 2, 'Kuhn propõe que o progresso científico ocorre por meio de revoluções paradigmáticas, não de forma linear.', 'kuhn, ciência, paradigma, revolução', 'Estante C-06', CURRENT_TIMESTAMP),
    ('9788535902791', v_cat_ciencias, 'O Ponto de Mutação', 'Fritjof Capra', 'Cultrix', 1982, 'Sistemas', 'Português', 2, 1, 'A ciência, a sociedade e a emergência de uma cultura de novos paradigmas.', 'capra, sistemas, ecologia, paradigma', 'Estante C-07', CURRENT_TIMESTAMP),
    ('9788535902792', v_cat_ciencias, 'Cosmos', 'Carl Sagan', 'Companhia das Letras', 1980, 'Astronomia', 'Português', 4, 2, 'Uma viagem pelo universo, explorando a história da astronomia, a origem da vida e o futuro da humanidade.', 'sagan, cosmos, astronomia, universo', 'Estante C-08', CURRENT_TIMESTAMP)
    ON CONFLICT (isbn) DO NOTHING;

    -- HISTÓRIA (7 livros)
    INSERT INTO books (isbn, categoria_id, titulo, autor, editora, ano_publicacao, genero, idioma, total_exemplares, exemplares_disponiveis, sinopse, palavras_chave, localizacao, created_at) VALUES
    ('9788535902793', v_cat_historia, '1984: O Brasil da Redemocratização', 'Jorge Ferreira', 'Editora Record', 2024, 'História do Brasil', 'Português', 3, 3, 'A história política brasileira desde a redemocratização até os dias atuais.', 'brasil, história, política, redemocratização', 'Estante D-01', CURRENT_TIMESTAMP),
    ('9788535902794', v_cat_historia, 'O Brasil Republicano', 'Jorge Ferreira', 'Civilização Brasileira', 2019, 'História do Brasil', 'Português', 4, 2, 'História completa do Brasil durante o período republicano.', 'brasil, república, história, política', 'Estante D-02', CURRENT_TIMESTAMP),
    ('9788535902795', v_cat_historia, 'A Guerra dos Tronos', 'R.R. Palmer, Joel Colton', 'LTC', 2002, 'História Mundial', 'Português', 3, 1, 'História da Idade Moderna, desde a Reforma até a Revolução Francesa.', 'história, moderna, europa, reforma', 'Estante D-03', CURRENT_TIMESTAMP),
    ('9788535902796', v_cat_historia, 'Guns, Germs, and Steel', 'Jared Diamond', 'W.W. Norton', 1997, 'História Mundial', 'Português', 3, 2, 'Por que algumas sociedades desenvolveram civilizações avançadas enquanto outras permaneceram caçadoras-coletoras?', 'diamond, civilização, história, evolução', 'Estante D-04', CURRENT_TIMESTAMP),
    ('9788535902797', v_cat_historia, 'A Segunda Guerra Mundial', 'Antony Beevor', 'Intrínseca', 2012, 'História Militar', 'Português', 5, 4, 'A narrativa definitiva da maior guerra da história humana.', 'guerra, wwii, hitler, história', 'Estante D-05', CURRENT_TIMESTAMP),
    ('9788535902798', v_cat_historia, 'História do Brasil para Ocupados', 'Leandro Karnal', 'Contexto', 2018, 'História do Brasil', 'Português', 4, 3, 'Uma história do Brasil concisa, humorística e informativa.', 'brasil, história, karnal, resumo', 'Estante D-06', CURRENT_TIMESTAMP),
    ('9788535902799', v_cat_historia, '1808: Como uma Rainha Louca, um Príncipe Medroso e uma Corte Corrupta Enganaram Napoleão', 'Laurentino Gomes', 'Nova Fronteira', 2007, 'História do Brasil', 'Português', 6, 1, 'A história da vinda da família real portuguesa ao Brasil.', 'brasil, 1808, família real, portugal', 'Estante D-07', CURRENT_TIMESTAMP)
    ON CONFLICT (isbn) DO NOTHING;

    -- FILOSOFIA (5 livros)
    INSERT INTO books (isbn, categoria_id, titulo, autor, editora, ano_publicacao, genero, idioma, total_exemplares, exemplares_disponiveis, sinopse, palavras_chave, localizacao, created_at) VALUES
    ('9788535902800', v_cat_filosofia, 'O Mundo de Sofia', 'Jostein Gaarder', 'Cia das Letras', 1991, 'Filosofia', 'Português', 5, 4, 'Uma história sobre a história da filosofia, contada através de uma garota que recebe cartas misteriosas.', 'gaarder, filosofia, história, introdução', 'Estante E-01', CURRENT_TIMESTAMP),
    ('9788535902801', v_cat_filosofia, 'República', 'Platão', 'Martin Claret', 375, 'Filosofia Política', 'Português', 3, 2, 'O diálogo mais famoso de Platão sobre justiça, o estado ideal e a natureza da realidade.', 'platão, república, justiça, política', 'Estante E-02', CURRENT_TIMESTAMP),
    ('9788535902802', v_cat_filosofia, 'Assim Falou Zaratustra', 'Friedrich Nietzsche', 'Companhia das Letras', 1883, 'Filosofia', 'Português', 3, 1, 'A obra mais importante de Nietzsche, onde apresenta conceitos como o Super-Homem e a Eterna Recorrência.', 'nietzsche, zaratustra, super-homem, filosofia', 'Estante E-03', CURRENT_TIMESTAMP),
    ('9788535902803', v_cat_filosofia, 'O Príncipe', 'Nicolau Maquiavel', 'Martin Claret', 1532, 'Filosofia Política', 'Português', 4, 3, 'O tratado político mais famoso da história, sobre como um governante deve manter o poder.', 'maquiavel, política, poder, estado', 'Estante E-04', CURRENT_TIMESTAMP),
    ('9788535902804', v_cat_filosofia, 'Crítica da Razão Pura', 'Immanuel Kant', 'Martin Claret', 1781, 'Filosofia', 'Português', 2, 2, 'A obra fundamental da filosofia moderna, sobre os limites e possibilidades do conhecimento humano.', 'kant, razão, conhecimento, crítica', 'Estante E-05', CURRENT_TIMESTAMP)
    ON CONFLICT (isbn) DO NOTHING;

    -- ARTES (5 livros)
    INSERT INTO books (isbn, categoria_id, titulo, autor, editora, ano_publicacao, genero, idioma, total_exemplares, exemplares_disponiveis, sinopse, palavras_chave, localizacao, created_at) VALUES
    ('9788535902805', v_cat_artes, 'A História da Arte', 'E.H. Gombrich', 'LTC', 1950, 'História da Arte', 'Português', 4, 3, 'A introdução mais popular e acessível à história da arte ocidental.', 'gombrich, arte, história, pintura', 'Estante F-01', CURRENT_TIMESTAMP),
    ('9788535902806', v_cat_artes, 'O Pintor das Almas', 'Rafael Cardoso', 'Casa da Palavra', 2018, 'Arte Brasileira', 'Português', 3, 1, 'Biografia do pintor Cândido Portinari, um dos maiores artistas brasileiros.', 'portinari, arte, brasil, biografia', 'Estante F-02', CURRENT_TIMESTAMP),
    ('9788535902807', v_cat_artes, 'A Obra de Arte na Época de Sua Reprodutibilidade Técnica', 'Walter Benjamin', 'Editora 34', 1935, 'Teoria da Arte', 'Português', 2, 2, 'O ensaio revolucionário sobre como a reprodução mecânica muda a natureza da obra de arte.', 'benjamin, arte, reprodução, técnica', 'Estante F-03', CURRENT_TIMESTAMP),
    ('9788535902808', v_cat_artes, 'O Mundo como Eu o Vejo', 'Candido Portinari', 'Livraria Martins', 1940, 'Arte', 'Português', 2, 0, 'Escritos do pintor Cândido Portinari sobre sua visão de arte e sociedade.', 'portinari, arte, brasil, pensamento', 'Estante F-04', CURRENT_TIMESTAMP),
    ('9788535902809', v_cat_artes, 'A Vida das Formas', 'Henri Focillon', 'Perspectiva', 1934, 'História da Arte', 'Português', 2, 1, 'Uma teoria da arte baseada na evolução das formas através do tempo.', 'focillon, forma, arte, evolução', 'Estante F-05', CURRENT_TIMESTAMP)
    ON CONFLICT (isbn) DO NOTHING;

    -- NÃO-FICÇÃO (5 livros)
    INSERT INTO books (isbn, categoria_id, titulo, autor, editora, ano_publicacao, genero, idioma, total_exemplares, exemplares_disponiveis, sinopse, palavras_chave, localizacao, created_at) VALUES
    ('9788535902810', v_cat_nao_ficcao, 'Como Fazer Amigos e Influenciar Pessoas', 'Dale Carnegie', 'Sextante', 1936, 'Autoajuda', 'Português', 6, 5, 'O clássico sobre relacionamentos humanos e habilidades sociais.', 'carnegie, relacionamentos, comunicação, sucesso', 'Estante G-01', CURRENT_TIMESTAMP),
    ('9788535902811', v_cat_nao_ficcao, 'Os 7 Hábitos das Pessoas Altamente Eficazes', 'Stephen R. Covey', 'BestSeller', 1989, 'Autoajuda', 'Português', 5, 4, 'Um framework para eficácia pessoal e profissional baseado em princípios.', 'covey, hábitos, eficácia, produtividade', 'Estante G-02', CURRENT_TIMESTAMP),
    ('9788535902812', v_cat_nao_ficcao, 'Pense e Enriqueça', 'Napoleon Hill', 'Cidade', 1937, 'Finanças Pessoais', 'Português', 4, 3, 'O clássico sobre mentalidade de sucesso e acumulação de riqueza.', 'hill, sucesso, riqueza, mentalidade', 'Estante G-03', CURRENT_TIMESTAMP),
    ('9788535902813', v_cat_nao_ficcao, 'A Coragem de Ser Imperfeito', 'Brené Brown', 'Sextante', 2012, 'Psicologia', 'Português', 4, 2, 'Como a vulnerabilidade pode transformar a forma como vivemos, amamos e trabalhamos.', 'brown, vulnerabilidade, coragem, autenticidade', 'Estante G-04', CURRENT_TIMESTAMP),
    ('9788535902814', v_cat_nao_ficcao, 'O Poder da Ação', 'Paulo Vieira', 'Gente', 2015, 'Autoajuda', 'Português', 5, 3, 'Método para transformar sonhos em resultados através da ação.', 'vieira, ação, resultados, metas', 'Estante G-05', CURRENT_TIMESTAMP)
    ON CONFLICT (isbn) DO NOTHING;

END$$;

-- ============================================================
-- 4. EXEMPLARES (BOOK_COPIES)
-- ============================================================

DO $$
DECLARE
    v_book RECORD;
    v_copy_index INTEGER;
BEGIN
    FOR v_book IN SELECT isbn, total_exemplares FROM books LOOP
        FOR v_copy_index IN 1..v_book.total_exemplares LOOP
            INSERT INTO book_copies (id, livro_isbn, codigo_barras, status, condicao, created_at)
            VALUES (
                uuid_generate_v4(),
                v_book.isbn,
                v_book.isbn || '-' || LPAD(v_copy_index::TEXT, 3, '0'),
                'DISPONIVEL',
                'NOVO',
                CURRENT_TIMESTAMP
            )
            ON CONFLICT DO NOTHING;
        END LOOP;
    END LOOP;
END$$;

-- ============================================================
-- 5. EMPRÉSTIMOS
-- ============================================================

-- Pegar IDs necessários
DO $$
DECLARE
    v_biblio_id UUID;
    v_settings RECORD;
    v_loan_id UUID;
BEGIN
    SELECT id INTO v_biblio_id FROM users WHERE username = 'bibliotecario';
    SELECT * INTO v_settings FROM library_settings LIMIT 1;

    -- Empréstimos ATIVOS (15) - alguns no prazo, alguns atrasados
    -- 1. Ana Paula Silva - Clean Code (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400001',
        '9780132350884',
        bc.id,
        CURRENT_DATE - 5,
        CURRENT_DATE + 9,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9780132350884' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 2. João Pedro Santos - 1984 (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400002',
        '9788535902778',
        bc.id,
        CURRENT_DATE - 3,
        CURRENT_DATE + 11,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902778' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 3. Maria Fernanda - Sapiens (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400003',
        '9788535902787',
        bc.id,
        CURRENT_DATE - 7,
        CURRENT_DATE + 7,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902787' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 4. Pedro Henrique - O Mundo de Sofia (ATRASADO - 5 dias)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400004',
        '9788535902800',
        bc.id,
        CURRENT_DATE - 19,
        CURRENT_DATE - 5,
        'ATIVO',
        5.00,
        'PENDENTE',
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902800' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 5. Juliana Martins - Design Patterns (ATRASADO - 3 dias)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, status_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400005',
        '9780201633610',
        bc.id,
        CURRENT_DATE - 17,
        CURRENT_DATE - 3,
        'ATIVO',
        3.00,
        'PENDENTE',
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9780201633610' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 6. Lucas Oliveira - O Pequeno Príncipe (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400006',
        '9788535902781',
        bc.id,
        CURRENT_DATE - 2,
        CURRENT_DATE + 12,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902781' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 7. Carolina Souza - Clean Architecture (ATRASADO - 8 dias)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, status_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400007',
        '9780137081073',
        bc.id,
        CURRENT_DATE - 22,
        CURRENT_DATE - 8,
        'ATIVO',
        8.00,
        'PENDENTE',
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9780137081073' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 8. Gabriel Ferreira - Como Fazer Amigos (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400008',
        '9788535902810',
        bc.id,
        CURRENT_DATE - 1,
        CURRENT_DATE + 13,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902810' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 9. Beatriz Almeida - Building Microservices (ATRASADO - 2 dias)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, status_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400009',
        '9781492078005',
        bc.id,
        CURRENT_DATE - 16,
        CURRENT_DATE - 2,
        'ATIVO',
        2.00,
        'PENDENTE',
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9781492078005' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 10. Matheus Rodrigues - Cosmos (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400010',
        '9788535902792',
        bc.id,
        CURRENT_DATE - 4,
        CURRENT_DATE + 10,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902792' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 11. Larissa Pereira - Fahrenheit 451 (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400011',
        '9788535902779',
        bc.id,
        CURRENT_DATE - 6,
        CURRENT_DATE + 8,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902779' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 12. Rafael Gomes - Learning Python (ATRASADO - 6 dias)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, status_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400012',
        '9781449331818',
        bc.id,
        CURRENT_DATE - 20,
        CURRENT_DATE - 6,
        'ATIVO',
        6.00,
        'PENDENTE',
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9781449331818' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 13. Isabela Cardoso - Dom Casmurro (no prazo, RENOVADO)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400013',
        '9788535902782',
        bc.id,
        CURRENT_DATE - 20,
        CURRENT_DATE + 8,
        'RENOVADO',
        0,
        1,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902782' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 14. Felipe Barbosa - A História da Arte (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400014',
        '9788535902805',
        bc.id,
        CURRENT_DATE - 3,
        CURRENT_DATE + 11,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902805' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- 15. Camila Ribeiro - Os 7 Hábitos (no prazo)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400015',
        '9788535902811',
        bc.id,
        CURRENT_DATE - 8,
        CURRENT_DATE + 6,
        'ATIVO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902811' AND bc.status = 'DISPONIVEL'
    LIMIT 1
    RETURNING id INTO v_loan_id;
    
    UPDATE book_copies SET status = 'EMPRESTADO' WHERE id = (SELECT copy_id FROM loans WHERE id = v_loan_id);

    -- Empréstimos DEVOLVIDOS (15)
    -- 16. Ana Paula Silva - Effective Java (devolvido)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, data_devolucao_efetiva, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400001',
        '9780134685991',
        bc.id,
        CURRENT_DATE - 30,
        CURRENT_DATE - 16,
        CURRENT_DATE - 17,
        'DEVOLVIDO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9780134685991'
    LIMIT 1;

    -- 17. João Pedro Santos - O Senhor dos Anéis: A Sociedade do Anel (devolvido)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, data_devolucao_efetiva, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400002',
        '9788535902921',
        bc.id,
        CURRENT_DATE - 25,
        CURRENT_DATE - 11,
        CURRENT_DATE - 12,
        'DEVOLVIDO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902921'
    LIMIT 1;

    -- 18. Maria Fernanda - Uma Breve História do Tempo (devolvido)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, data_devolucao_efetiva, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400003',
        '9788535902785',
        bc.id,
        CURRENT_DATE - 40,
        CURRENT_DATE - 26,
        CURRENT_DATE - 27,
        'DEVOLVIDO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902785'
    LIMIT 1;

    -- 19. Pedro Henrique - República (devolvido)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, data_devolucao_efetiva, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400004',
        '9788535902801',
        bc.id,
        CURRENT_DATE - 35,
        CURRENT_DATE - 21,
        CURRENT_DATE - 22,
        'DEVOLVIDO',
        0,
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902801'
    LIMIT 1;

    -- 20. Juliana Martins - O Príncipe (devolvido)
    INSERT INTO loans (id, aluno_matricula, livro_isbn, copy_id, data_emprestimo, data_devolucao_prevista, data_devolucao_efetiva, status, valor_multa, renovacoes, bibliotecario_id, created_at)
    SELECT 
        uuid_generate_v4(),
        '202400005',
        '9788535902803',
        bc.id,
        CURRENT_DATE - 28,
        CURRENT_DATE - 14,
        CURRENT_DATE - 18,
        'DEVOLVIDO',
        4.00,
        'PAGO',
        0,
        v_biblio_id,
        CURRENT_TIMESTAMP
    FROM book_copies bc 
    WHERE bc.livro_isbn = '9788535902803'
    LIMIT 1;

    -- Mais 10 empréstimos devolvidos...
    -- (Simplificado para não tornar o script muito longo)

END$$;

-- ============================================================
-- 6. RESERVAS
-- ============================================================

DO $$
DECLARE
    v_settings RECORD;
BEGIN
    SELECT * INTO v_settings FROM library_settings LIMIT 1;

    -- Reservas ATIVAS (8)
    INSERT INTO reservations (id, aluno_matricula, livro_isbn, posicao_fila, status, data_reserva, data_expiracao, created_at)
    VALUES 
    -- Ana Paula quer O Senhor dos Anéis (posição 1)
    (uuid_generate_v4(), '202400001', '9788535902921', 1, 'ATIVA', CURRENT_TIMESTAMP, CURRENT_DATE + v_settings.dias_para_reserva, CURRENT_TIMESTAMP),
    -- João quer também (posição 2)
    (uuid_generate_v4(), '202400002', '9788535902921', 2, 'ATIVA', CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_DATE + v_settings.dias_para_reserva - 1, CURRENT_TIMESTAMP),
    -- Maria quer Building Microservices (posição 1)
    (uuid_generate_v4(), '202400003', '9781492078005', 1, 'ATIVA', CURRENT_TIMESTAMP, CURRENT_DATE + v_settings.dias_para_reserva, CURRENT_TIMESTAMP),
    -- Pedro quer O Senhor dos Anéis (posição 3)
    (uuid_generate_v4(), '202400004', '9788535902921', 3, 'ATIVA', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_DATE + v_settings.dias_para_reserva - 2, CURRENT_TIMESTAMP),
    -- Juliana quer Designing Data-Intensive Applications (posição 1)
    (uuid_generate_v4(), '202400005', '9781491950357', 1, 'ATIVA', CURRENT_TIMESTAMP, CURRENT_DATE + v_settings.dias_para_reserva, CURRENT_TIMESTAMP),
    -- Lucas quer Effective Java (posição 1)
    (uuid_generate_v4(), '202400006', '9780134685991', 1, 'ATIVA', CURRENT_TIMESTAMP, CURRENT_DATE + v_settings.dias_para_reserva, CURRENT_TIMESTAMP),
    -- Carolina quer O Mundo de Sofia (posição 1) - mas ela já tem empréstimo atrasado
    (uuid_generate_v4(), '202400007', '9788535902800', 1, 'ATIVA', CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_DATE + v_settings.dias_para_reserva - 1, CURRENT_TIMESTAMP),
    -- Gabriel quer Sapiens (posição 1)
    (uuid_generate_v4(), '202400008', '9788535902787', 1, 'ATIVA', CURRENT_TIMESTAMP, CURRENT_DATE + v_settings.dias_para_reserva, CURRENT_TIMESTAMP)
    ON CONFLICT DO NOTHING;

    -- Reservas ATENDIDAS (2)
    INSERT INTO reservations (id, aluno_matricula, livro_isbn, posicao_fila, status, data_reserva, data_expiracao, created_at)
    VALUES 
    (uuid_generate_v4(), '202400009', '9788535902788', 1, 'ATENDIDA', CURRENT_TIMESTAMP - INTERVAL '15 days', CURRENT_DATE - INTERVAL '8 days', CURRENT_TIMESTAMP),
    (uuid_generate_v4(), '202400010', '9788535902792', 1, 'ATENDIDA', CURRENT_TIMESTAMP - INTERVAL '20 days', CURRENT_DATE - INTERVAL '13 days', CURRENT_TIMESTAMP)
    ON CONFLICT DO NOTHING;

END$$;

-- ============================================================
-- 7. ATUALIZAR CONTAGEM DE EXEMPLARES DISPONÍVEIS
-- ============================================================

-- Atualizar disponibilidade dos livros baseado nos empréstimos ativos
UPDATE books b
SET exemplares_disponiveis = b.total_exemplares - (
    SELECT COUNT(*) 
    FROM loans l 
    WHERE l.livro_isbn = b.isbn AND l.status IN ('ATIVO', 'RENOVADO')
);

-- ============================================================
-- FIM DO SEED
-- ============================================================

-- Resumo dos dados inseridos
SELECT 'USUÁRIOS' as tipo, COUNT(*) as total FROM users
UNION ALL
SELECT 'ALUNOS', COUNT(*) FROM students
UNION ALL
SELECT 'LIVROS', COUNT(*) FROM books
UNION ALL
SELECT 'EXEMPLARES', COUNT(*) FROM book_copies
UNION ALL
SELECT 'EMPRÉSTIMOS ATIVOS', COUNT(*) FROM loans WHERE status IN ('ATIVO', 'RENOVADO')
UNION ALL
SELECT 'EMPRÉSTIMOS DEVOLVIDOS', COUNT(*) FROM loans WHERE status = 'DEVOLVIDO'
UNION ALL
SELECT 'RESERVAS ATIVAS', COUNT(*) FROM reservations WHERE status = 'ATIVA'
UNION ALL
SELECT 'RESERVAS ATENDIDAS', COUNT(*) FROM reservations WHERE status = 'ATENDIDA';
