package com.wisely.library.config;

import com.wisely.library.entity.*;
import com.wisely.library.enums.*;
import com.wisely.library.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;

@Configuration
@RequiredArgsConstructor
@Slf4j
@Profile("dev")
public class DataSeeder {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final LibrarySettingsRepository settingsRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Database already seeded. Skipping...");
                return;
            }

            log.info("Seeding database...");

            // Create Roles
            Role adminRole = new Role();
            adminRole.setName(UserRole.ADMIN);
            adminRole.setDescription("Administrador do sistema");
            adminRole = roleRepository.save(adminRole);

            Role librarianRole = new Role();
            librarianRole.setName(UserRole.LIBRARIAN);
            librarianRole.setDescription("Bibliotecário");
            librarianRole = roleRepository.save(librarianRole);

            Role studentRole = new Role();
            studentRole.setName(UserRole.STUDENT);
            studentRole.setDescription("Aluno");
            studentRole = roleRepository.save(studentRole);

            log.info("Roles created");

            // Create Users
            User admin = new User();
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@wisely.library");
            admin.setActive(true);
            admin.setEmailVerified(true);
            admin.getRoles().add(adminRole);
            userRepository.save(admin);

            User librarian = new User();
            librarian.setUsername("bibliotecario");
            librarian.setPasswordHash(passwordEncoder.encode("biblio123"));
            librarian.setEmail("biblio@wisely.library");
            librarian.setActive(true);
            librarian.setEmailVerified(true);
            librarian.getRoles().add(librarianRole);
            userRepository.save(librarian);

            log.info("Users created");

            // Create Library Settings
            LibrarySettings settings = new LibrarySettings();
            settings.setDiasEmprestimo(14);
            settings.setTaxaMultaDiaria(new BigDecimal("1.00"));
            settings.setMaxEmprestimosPorAluno(5);
            settings.setMaxRenovacoes(2);
            settings.setMaxReservasPorLivro(5);
            settings.setDiasParaReserva(3);
            settings.setEmailNotificacoes("notificacoes@wisely.library");
            settings.setUpdatedAt(LocalDateTime.now());
            settingsRepository.save(settings);

            log.info("Library settings created");

            // Create Categories
            Category catTecnologia = new Category();
            catTecnologia.setNome("Tecnologia");
            catTecnologia.setDescricao("Livros de tecnologia, programação e computação");
            catTecnologia = categoryRepository.save(catTecnologia);

            Category catFiccao = new Category();
            catFiccao.setNome("Ficção");
            catFiccao.setDescricao("Romances e ficção literária");
            catFiccao = categoryRepository.save(catFiccao);

            Category catCiencias = new Category();
            catCiencias.setNome("Ciências");
            catCiencias.setDescricao("Ciências naturais e exatas");
            catCiencias = categoryRepository.save(catCiencias);

            Category catHistoria = new Category();
            catHistoria.setNome("História");
            catHistoria.setDescricao("História mundial e brasileira");
            catHistoria = categoryRepository.save(catHistoria);

            Category catNegocios = new Category();
            catNegocios.setNome("Negócios");
            catNegocios.setDescricao("Administração, economia e negócios");
            catNegocios = categoryRepository.save(catNegocios);

            log.info("Categories created");

            // Create Students
            Student student1 = new Student();
            student1.setMatricula("2024001");
            student1.setNome("João Silva");
            student1.setCpf("12345678901");
            student1.setEmail("joao.silva@estudante.edu");
            student1.setTelefone("11999990001");
            student1.setCurso("Engenharia de Software");
            student1.setDataNascimento(LocalDate.of(2000, 5, 15));
            student1.setStatus(StudentStatus.ATIVO);
            studentRepository.save(student1);

            Student student2 = new Student();
            student2.setMatricula("2024002");
            student2.setNome("Maria Santos");
            student2.setCpf("98765432109");
            student2.setEmail("maria.santos@estudante.edu");
            student2.setTelefone("11999990002");
            student2.setCurso("Medicina");
            student2.setDataNascimento(LocalDate.of(1999, 8, 22));
            student2.setStatus(StudentStatus.ATIVO);
            studentRepository.save(student2);

            Student student3 = new Student();
            student3.setMatricula("2024003");
            student3.setNome("Pedro Costa");
            student3.setCpf("45678912345");
            student3.setEmail("pedro.costa@estudante.edu");
            student3.setTelefone("11999990003");
            student3.setCurso("Direito");
            student3.setDataNascimento(LocalDate.of(2001, 3, 10));
            student3.setStatus(StudentStatus.ATIVO);
            studentRepository.save(student3);

            Student student4 = new Student();
            student4.setMatricula("2024004");
            student4.setNome("Ana Paula Oliveira");
            student4.setCpf("78912345678");
            student4.setEmail("ana.oliveira@estudante.edu");
            student4.setTelefone("11999990004");
            student4.setCurso("Psicologia");
            student4.setDataNascimento(LocalDate.of(2000, 11, 30));
            student4.setStatus(StudentStatus.ATIVO);
            studentRepository.save(student4);

            Student student5 = new Student();
            student5.setMatricula("2024005");
            student5.setNome("Carlos Eduardo Lima");
            student5.setCpf("32165498712");
            student5.setEmail("carlos.lima@estudante.edu");
            student5.setTelefone("11999990005");
            student5.setCurso("Administração");
            student5.setDataNascimento(LocalDate.of(1998, 7, 5));
            student5.setStatus(StudentStatus.ATIVO);
            studentRepository.save(student5);

            log.info("Students created");

            // Create Books
            Book book1 = new Book();
            book1.setIsbn("9788575226329");
            book1.setTitulo("Clean Code");
            book1.setSubtitulo("A Handbook of Agile Software Craftsmanship");
            book1.setAutor("Robert C. Martin");
            book1.setEditora("Prentice Hall");
            book1.setAnoPublicacao(2008);
            book1.setEdicao("1ª");
            book1.setGenero("Programação");
            book1.setCategory(catTecnologia);
            book1.setExemplaresDisponiveis(3);
            bookRepository.save(book1);

            Book book2 = new Book();
            book2.setIsbn("9788580577184");
            book2.setTitulo("O Senhor dos Anéis");
            book2.setSubtitulo("A Sociedade do Anel");
            book2.setAutor("J.R.R. Tolkien");
            book2.setEditora("HarperCollins");
            book2.setAnoPublicacao(1954);
            book2.setEdicao("1ª");
            book2.setGenero("Fantasia");
            book2.setCategory(catFiccao);
            book2.setExemplaresDisponiveis(2);
            bookRepository.save(book2);

            Book book3 = new Book();
            book3.setIsbn("9788535915198");
            book3.setTitulo("Sapiens");
            book3.setSubtitulo("Uma Breve História da Humanidade");
            book3.setAutor("Yuval Noah Harari");
            book3.setEditora("Companhia das Letras");
            book3.setAnoPublicacao(2014);
            book3.setEdicao("1ª");
            book3.setGenero("História");
            book3.setCategory(catHistoria);
            book3.setExemplaresDisponiveis(4);
            bookRepository.save(book3);

            Book book4 = new Book();
            book4.setIsbn("9788550804656");
            book4.setTitulo("A Startup Enxuta");
            book4.setAutor("Eric Ries");
            book4.setEditora("Leya");
            book4.setAnoPublicacao(2011);
            book4.setEdicao("1ª");
            book4.setGenero("Negócios");
            book4.setCategory(catNegocios);
            book4.setExemplaresDisponiveis(1);
            bookRepository.save(book4);

            Book book5 = new Book();
            book5.setIsbn("9781492056355");
            book5.setTitulo("Designing Data-Intensive Applications");
            book5.setAutor("Martin Kleppmann");
            book5.setEditora("O'Reilly Media");
            book5.setAnoPublicacao(2017);
            book5.setEdicao("1ª");
            book5.setGenero("Tecnologia");
            book5.setCategory(catTecnologia);
            book5.setExemplaresDisponiveis(2);
            bookRepository.save(book5);

            log.info("Books created");

            // Create Book Copies
            BookCopy copy1 = new BookCopy();
            copy1.setBook(book1);
            copy1.setCodigoBarras("CC001");
            copy1.setStatus(CopyStatus.DISPONIVEL);
            copy1.setCondicao(CopyCondition.NOVO);
            copy1.setAquisicaoData(LocalDate.of(2023, 1, 15));
            bookCopyRepository.save(copy1);

            BookCopy copy2 = new BookCopy();
            copy2.setBook(book1);
            copy2.setCodigoBarras("CC002");
            copy2.setStatus(CopyStatus.DISPONIVEL);
            copy2.setCondicao(CopyCondition.NOVO);
            copy2.setAquisicaoData(LocalDate.of(2023, 2, 10));
            bookCopyRepository.save(copy2);

            BookCopy copy3 = new BookCopy();
            copy3.setBook(book1);
            copy3.setCodigoBarras("CC003");
            copy3.setStatus(CopyStatus.DISPONIVEL);
            copy3.setCondicao(CopyCondition.BOM);
            copy3.setAquisicaoData(LocalDate.of(2023, 3, 5));
            bookCopyRepository.save(copy3);

            BookCopy copy4 = new BookCopy();
            copy4.setBook(book2);
            copy4.setCodigoBarras("SDA001");
            copy4.setStatus(CopyStatus.DISPONIVEL);
            copy4.setCondicao(CopyCondition.NOVO);
            copy4.setAquisicaoData(LocalDate.of(2023, 1, 20));
            bookCopyRepository.save(copy4);

            BookCopy copy5 = new BookCopy();
            copy5.setBook(book2);
            copy5.setCodigoBarras("SDA002");
            copy5.setStatus(CopyStatus.DISPONIVEL);
            copy5.setCondicao(CopyCondition.BOM);
            copy5.setAquisicaoData(LocalDate.of(2023, 4, 12));
            bookCopyRepository.save(copy5);

            BookCopy copy6 = new BookCopy();
            copy6.setBook(book3);
            copy6.setCodigoBarras("SAPI001");
            copy6.setStatus(CopyStatus.DISPONIVEL);
            copy6.setCondicao(CopyCondition.NOVO);
            copy6.setAquisicaoData(LocalDate.of(2023, 2, 1));
            bookCopyRepository.save(copy6);

            BookCopy copy7 = new BookCopy();
            copy7.setBook(book3);
            copy7.setCodigoBarras("SAPI002");
            copy7.setStatus(CopyStatus.DISPONIVEL);
            copy7.setCondicao(CopyCondition.NOVO);
            copy7.setAquisicaoData(LocalDate.of(2023, 5, 15));
            bookCopyRepository.save(copy7);

            BookCopy copy8 = new BookCopy();
            copy8.setBook(book4);
            copy8.setCodigoBarras("STARTUP001");
            copy8.setStatus(CopyStatus.DISPONIVEL);
            copy8.setCondicao(CopyCondition.BOM);
            copy8.setAquisicaoData(LocalDate.of(2023, 3, 20));
            bookCopyRepository.save(copy8);

            BookCopy copy9 = new BookCopy();
            copy9.setBook(book5);
            copy9.setCodigoBarras("DDIA001");
            copy9.setStatus(CopyStatus.DISPONIVEL);
            copy9.setCondicao(CopyCondition.NOVO);
            copy9.setAquisicaoData(LocalDate.of(2023, 6, 10));
            bookCopyRepository.save(copy9);

            BookCopy copy10 = new BookCopy();
            copy10.setBook(book5);
            copy10.setCodigoBarras("DDIA002");
            copy10.setStatus(CopyStatus.DISPONIVEL);
            copy10.setCondicao(CopyCondition.NOVO);
            copy10.setAquisicaoData(LocalDate.of(2023, 7, 5));
            bookCopyRepository.save(copy10);

            log.info("Book copies created");

            // Create Loans - Empréstimos variados
            
            // 1. Empréstimo ativo (recente)
            Loan loan1 = new Loan();
            loan1.setStudent(student1);
            loan1.setBook(book1);
            loan1.setCopy(copy1);
            loan1.setBibliotecario(librarian);
            loan1.setDataEmprestimo(LocalDateTime.now().minusDays(5));
            loan1.setDataDevolucaoPrevista(LocalDate.now().plusDays(9));
            loan1.setStatus(LoanStatus.ATIVO);
            loan1.setValorMulta(BigDecimal.ZERO);
            loan1.setRenovacoes(0);
            loanRepository.save(loan1);
            
            // Atualizar status do exemplar
            copy1.setStatus(CopyStatus.EMPRESTADO);
            bookCopyRepository.save(copy1);
            book1.setExemplaresDisponiveis(book1.getExemplaresDisponiveis() - 1);
            bookRepository.save(book1);

            // 2. Empréstimo ativo (quase vencendo)
            Loan loan2 = new Loan();
            loan2.setStudent(student2);
            loan2.setBook(book2);
            loan2.setCopy(copy4);
            loan2.setBibliotecario(librarian);
            loan2.setDataEmprestimo(LocalDateTime.now().minusDays(12));
            loan2.setDataDevolucaoPrevista(LocalDate.now().plusDays(2));
            loan2.setStatus(LoanStatus.ATIVO);
            loan2.setValorMulta(BigDecimal.ZERO);
            loan2.setRenovacoes(1);
            loanRepository.save(loan2);
            
            copy4.setStatus(CopyStatus.EMPRESTADO);
            bookCopyRepository.save(copy4);
            book2.setExemplaresDisponiveis(book2.getExemplaresDisponiveis() - 1);
            bookRepository.save(book2);

            // 3. Empréstimo atrasado (com multa)
            Loan loan3 = new Loan();
            loan3.setStudent(student3);
            loan3.setBook(book3);
            loan3.setCopy(copy6);
            loan3.setBibliotecario(librarian);
            loan3.setDataEmprestimo(LocalDateTime.now().minusDays(20));
            loan3.setDataDevolucaoPrevista(LocalDate.now().minusDays(6));
            loan3.setStatus(LoanStatus.ATRASADO);
            loan3.setValorMulta(new BigDecimal("6.00"));
            loan3.setStatusMulta(FineStatus.PENDENTE);
            loan3.setRenovacoes(0);
            loanRepository.save(loan3);
            
            copy6.setStatus(CopyStatus.EMPRESTADO);
            bookCopyRepository.save(copy6);
            book3.setExemplaresDisponiveis(book3.getExemplaresDisponiveis() - 1);
            bookRepository.save(book3);

            // 4. Empréstimo devolvido (histórico)
            Loan loan4 = new Loan();
            loan4.setStudent(student1);
            loan4.setBook(book5);
            loan4.setCopy(copy9);
            loan4.setBibliotecario(librarian);
            loan4.setDataEmprestimo(LocalDateTime.now().minusDays(30));
            loan4.setDataDevolucaoPrevista(LocalDate.now().minusDays(16));
            loan4.setDataDevolucaoEfetiva(LocalDateTime.now().minusDays(15));
            loan4.setStatus(LoanStatus.DEVOLVIDO);
            loan4.setValorMulta(BigDecimal.ZERO);
            loan4.setRenovacoes(0);
            loanRepository.save(loan4);
            // Exemplar já está disponível novamente

            // 5. Empréstimo renovado
            Loan loan5 = new Loan();
            loan5.setStudent(student4);
            loan5.setBook(book4);
            loan5.setCopy(copy8);
            loan5.setBibliotecario(librarian);
            loan5.setDataEmprestimo(LocalDateTime.now().minusDays(25));
            loan5.setDataDevolucaoPrevista(LocalDate.now().plusDays(3));
            loan5.setStatus(LoanStatus.RENOVADO);
            loan5.setValorMulta(BigDecimal.ZERO);
            loan5.setRenovacoes(1);
            loanRepository.save(loan5);
            
            copy8.setStatus(CopyStatus.EMPRESTADO);
            bookCopyRepository.save(copy8);
            book4.setExemplaresDisponiveis(book4.getExemplaresDisponiveis() - 1);
            bookRepository.save(book4);

            // 6. Outro empréstimo atrasado (muito atrasado, multa alta)
            Loan loan6 = new Loan();
            loan6.setStudent(student5);
            loan6.setBook(book5);
            loan6.setCopy(copy10);
            loan6.setBibliotecario(librarian);
            loan6.setDataEmprestimo(LocalDateTime.now().minusDays(35));
            loan6.setDataDevolucaoPrevista(LocalDate.now().minusDays(21));
            loan6.setStatus(LoanStatus.ATRASADO);
            loan6.setValorMulta(new BigDecimal("21.00"));
            loan6.setStatusMulta(FineStatus.PENDENTE);
            loan6.setRenovacoes(0);
            loanRepository.save(loan6);
            
            copy10.setStatus(CopyStatus.EMPRESTADO);
            bookCopyRepository.save(copy10);
            book5.setExemplaresDisponiveis(book5.getExemplaresDisponiveis() - 1);
            bookRepository.save(book5);

            log.info("Loans created");

            // Create Reservations - Reservas
            
            // 1. Reserva ativa (livro sem exemplares disponíveis)
            Reservation res1 = new Reservation();
            res1.setStudent(student2);
            res1.setBook(book4);
            res1.setPosicaoFila(1);
            res1.setStatus(ReservationStatus.ATIVA);
            res1.setDataReserva(LocalDateTime.now().minusDays(2));
            res1.setDataExpiracao(LocalDate.now().plusDays(5));
            reservationRepository.save(res1);

            // 2. Reserva ativa (outro livro)
            Reservation res2 = new Reservation();
            res2.setStudent(student3);
            res2.setBook(book1);
            res2.setPosicaoFila(1);
            res2.setStatus(ReservationStatus.ATIVA);
            res2.setDataReserva(LocalDateTime.now().minusDays(1));
            res2.setDataExpiracao(LocalDate.now().plusDays(6));
            reservationRepository.save(res2);

            // 3. Reserva ativa (mesmo livro do res1, posição 2 na fila)
            Reservation res3 = new Reservation();
            res3.setStudent(student4);
            res3.setBook(book4);
            res3.setPosicaoFila(2);
            res3.setStatus(ReservationStatus.ATIVA);
            res3.setDataReserva(LocalDateTime.now().minusDays(1));
            res3.setDataExpiracao(LocalDate.now().plusDays(6));
            reservationRepository.save(res3);

            // 4. Reserva atendida (já virou empréstimo)
            Reservation res4 = new Reservation();
            res4.setStudent(student1);
            res4.setBook(book3);
            res4.setPosicaoFila(0);
            res4.setStatus(ReservationStatus.ATENDIDA);
            res4.setDataReserva(LocalDateTime.now().minusDays(20));
            res4.setDataExpiracao(LocalDate.now().minusDays(17));
            res4.setNotificadoEm(LocalDateTime.now().minusDays(17));
            reservationRepository.save(res4);

            // 5. Reserva expirada
            Reservation res5 = new Reservation();
            res5.setStudent(student5);
            res5.setBook(book2);
            res5.setPosicaoFila(0);
            res5.setStatus(ReservationStatus.EXPIRADA);
            res5.setDataReserva(LocalDateTime.now().minusDays(15));
            res5.setDataExpiracao(LocalDate.now().minusDays(12));
            reservationRepository.save(res5);

            log.info("Reservations created");

            log.info("Database seeding completed successfully!");
        };
    }
}
