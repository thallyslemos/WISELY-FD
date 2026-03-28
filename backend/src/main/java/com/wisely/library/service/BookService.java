package com.wisely.library.service;

import com.wisely.library.dto.BookRequestDTO;
import com.wisely.library.dto.BookResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BookService {
    BookResponseDTO createBook(BookRequestDTO request);
    BookResponseDTO getBookByIsbn(String isbn);
    Page<BookResponseDTO> getAllBooks(String search, UUID categoryId, Boolean disponivel, Pageable pageable);
    BookResponseDTO updateBook(String isbn, BookRequestDTO request);
    void deleteBook(String isbn);
}
