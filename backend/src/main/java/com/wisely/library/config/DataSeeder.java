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

            log.info("Books created");

            log.info("Database seeding completed successfully!");
        };
    }
}
