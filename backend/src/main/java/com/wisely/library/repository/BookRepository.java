package com.wisely.library.repository;

import com.wisely.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, String> {

    Page<Book> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);

    Page<Book> findByAutorContainingIgnoreCase(String autor, Pageable pageable);

    Page<Book> findByCategoryId(UUID categoryId, Pageable pageable);

    Page<Book> findByExemplaresDisponiveisGreaterThan(int minDisponiveis, Pageable pageable);

    @Query(value = "SELECT * FROM books b WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(b.titulo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(b.autor) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "b.isbn LIKE CONCAT('%', :search, '%')) AND " +
           "(:categoryId IS NULL OR b.categoria_id = :categoryId) AND " +
           "(:disponivel IS NULL OR " +
           "(:disponivel = true AND b.exemplares_disponiveis > 0) OR " +
           "(:disponivel = false AND b.exemplares_disponiveis = 0))",
           nativeQuery = true)
    Page<Book> findWithFilters(@Param("search") String search,
                                @Param("categoryId") UUID categoryId,
                                @Param("disponivel") Boolean disponivel,
                                Pageable pageable);

    @Query(value = "SELECT * FROM books WHERE to_tsvector('portuguese', palavras_chave) @@ plainto_tsquery('portuguese', :query)", nativeQuery = true)
    List<Book> searchByKeywords(@Param("query") String query);

    @Modifying
    @Query("UPDATE Book b SET b.exemplaresDisponiveis = b.exemplaresDisponiveis + :delta WHERE b.isbn = :isbn")
    void updateDisponiveis(@Param("isbn") String isbn, @Param("delta") int delta);

    @Query("SELECT b, COUNT(l) as loanCount FROM Book b LEFT JOIN Loan l ON b.isbn = l.book.isbn " +
           "GROUP BY b ORDER BY loanCount DESC")
    Page<Object[]> findMostLoaned(Pageable pageable);
}
