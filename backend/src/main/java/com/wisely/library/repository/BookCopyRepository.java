package com.wisely.library.repository;

import com.wisely.library.entity.BookCopy;
import com.wisely.library.enums.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookCopyRepository extends JpaRepository<BookCopy, UUID> {

    Optional<BookCopy> findByCodigoBarras(String codigoBarras);

    List<BookCopy> findByBookIsbnAndStatus(String isbn, CopyStatus status);

    List<BookCopy> findByBookIsbn(String isbn);

    long countByBookIsbnAndStatus(String isbn, CopyStatus status);

    @Modifying
    @Query("UPDATE BookCopy bc SET bc.status = :status WHERE bc.id = :id")
    void updateStatus(@Param("id") UUID id, @Param("status") CopyStatus status);
}
