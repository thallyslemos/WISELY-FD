package com.wisely.library.controller;

import com.wisely.library.dto.BookRequestDTO;
import com.wisely.library.dto.BookResponseDTO;
import com.wisely.library.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Livros", description = "Gerenciamento do acervo de livros")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'STUDENT')")
    @Operation(summary = "Listar livros", description = "Retorna lista paginada do acervo")
    public ResponseEntity<Page<BookResponseDTO>> getAllBooks(
            @Parameter(description = "Busca por título, autor ou ISBN") @RequestParam(required = false) String search,
            @Parameter(description = "Filtrar por categoria") @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Apenas disponíveis") @RequestParam(required = false) Boolean disponivel,
            Pageable pageable) {
        return ResponseEntity.ok(bookService.getAllBooks(search, categoryId, disponivel, pageable));
    }

    @GetMapping("/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'STUDENT')")
    @Operation(summary = "Buscar livro por ISBN", description = "Retorna detalhes de um livro")
    public ResponseEntity<BookResponseDTO> getBookByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.getBookByIsbn(isbn));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Cadastrar livro", description = "Adiciona novo livro ao acervo")
    public ResponseEntity<BookResponseDTO> createBook(@Valid @RequestBody BookRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(request));
    }

    @PutMapping("/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Atualizar livro", description = "Atualiza dados de um livro")
    public ResponseEntity<BookResponseDTO> updateBook(
            @PathVariable String isbn,
            @Valid @RequestBody BookRequestDTO request) {
        return ResponseEntity.ok(bookService.updateBook(isbn, request));
    }

    @DeleteMapping("/{isbn}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir livro", description = "Remove um livro do acervo")
    public ResponseEntity<Void> deleteBook(@PathVariable String isbn) {
        bookService.deleteBook(isbn);
        return ResponseEntity.noContent().build();
    }
}
