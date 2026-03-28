package com.wisely.library.service.impl;

import com.wisely.library.dto.BookRequestDTO;
import com.wisely.library.dto.BookResponseDTO;
import com.wisely.library.dto.CategoryDTO;
import com.wisely.library.entity.Book;
import com.wisely.library.entity.BookCopy;
import com.wisely.library.entity.Category;
import com.wisely.library.enums.CopyCondition;
import com.wisely.library.enums.CopyStatus;
import com.wisely.library.exception.BusinessException;
import com.wisely.library.exception.ResourceNotFoundException;
import com.wisely.library.repository.BookCopyRepository;
import com.wisely.library.repository.BookRepository;
import com.wisely.library.repository.CategoryRepository;
import com.wisely.library.repository.LoanRepository;
import com.wisely.library.service.BookService;
import com.wisely.library.util.SortValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final CategoryRepository categoryRepository;
    private final LoanRepository loanRepository;

    @Override
    @Transactional
    public BookResponseDTO createBook(BookRequestDTO request) {
        if (bookRepository.existsById(request.getIsbn())) {
            throw new BusinessException("ISBN já cadastrado");
        }

        Book book = new Book();
        book.setIsbn(request.getIsbn());
        book.setTitulo(request.getTitulo());
        book.setSubtitulo(request.getSubtitulo());
        book.setAutor(request.getAutor());
        book.setCoAutores(request.getCoAutores());
        book.setEditora(request.getEditora());
        book.setAnoPublicacao(request.getAnoPublicacao());
        book.setEdicao(request.getEdicao());
        book.setGenero(request.getGenero());
        book.setIdioma(request.getIdioma());
        book.setSinopse(request.getSinopse());
        book.setPalavrasChave(request.getPalavrasChave());
        book.setCapaUrl(request.getCapaUrl());
        book.setLocalizacao(request.getLocalizacao());
        book.setTotalExemplares(0);
        book.setExemplaresDisponiveis(0);

        if (request.getCategoriaId() != null) {
            Category category = categoryRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", request.getCategoriaId()));
            book.setCategory(category);
        }

        book = bookRepository.save(book);

        // Criar exemplares
        int quantidade = request.getQuantidadeExemplares() != null ? request.getQuantidadeExemplares() : 1;
        for (int i = 0; i < quantidade; i++) {
            BookCopy copy = BookCopy.builder()
                    .book(book)
                    .codigoBarras(book.getIsbn() + "-" + String.format("%03d", i + 1))
                    .status(CopyStatus.DISPONIVEL)
                    .condicao(CopyCondition.NOVO)
                    .build();
            bookCopyRepository.save(copy);
        }

        book.setTotalExemplares(quantidade);
        book.setExemplaresDisponiveis(quantidade);
        book = bookRepository.save(book);

        return toResponseDTO(book);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponseDTO getBookByIsbn(String isbn) {
        Book book = bookRepository.findById(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "ISBN", isbn));
        return toResponseDTO(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAllBooks(String search, UUID categoryId, Boolean disponivel, Pageable pageable) {
        SortValidator.validateBookSort(pageable);
        return bookRepository.findWithFilters(search, categoryId, disponivel, pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional
    public BookResponseDTO updateBook(String isbn, BookRequestDTO request) {
        Book book = bookRepository.findById(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "ISBN", isbn));

        book.setTitulo(request.getTitulo());
        book.setSubtitulo(request.getSubtitulo());
        book.setAutor(request.getAutor());
        book.setCoAutores(request.getCoAutores());
        book.setEditora(request.getEditora());
        book.setAnoPublicacao(request.getAnoPublicacao());
        book.setEdicao(request.getEdicao());
        book.setGenero(request.getGenero());
        book.setSinopse(request.getSinopse());
        book.setPalavrasChave(request.getPalavrasChave());
        book.setCapaUrl(request.getCapaUrl());
        book.setLocalizacao(request.getLocalizacao());

        if (request.getCategoriaId() != null) {
            Category category = categoryRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", request.getCategoriaId()));
            book.setCategory(category);
        }

        book = bookRepository.save(book);
        return toResponseDTO(book);
    }

    @Override
    @Transactional
    public void deleteBook(String isbn) {
        Book book = bookRepository.findById(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", "ISBN", isbn));

        // Verificar se há empréstimos ativos
        long activeLoans = loanRepository.countActiveLoans();
        if (activeLoans > 0) {
            throw new BusinessException("Não é possível excluir livro com empréstimos ativos");
        }

        bookRepository.delete(book);
    }

    private BookResponseDTO toResponseDTO(Book book) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setIsbn(book.getIsbn());
        dto.setTitulo(book.getTitulo());
        dto.setAutor(book.getAutor());
        dto.setSubtitulo(book.getSubtitulo());
        dto.setEditora(book.getEditora());
        dto.setAnoPublicacao(book.getAnoPublicacao());
        dto.setGenero(book.getGenero());
        dto.setIdioma(book.getIdioma());
        dto.setTotalExemplares(book.getTotalExemplares());
        dto.setExemplaresDisponiveis(book.getExemplaresDisponiveis());
        dto.setSinopse(book.getSinopse());
        dto.setPalavrasChave(book.getPalavrasChave());
        dto.setCapaUrl(book.getCapaUrl());
        dto.setLocalizacao(book.getLocalizacao());
        dto.setCreatedAt(book.getCreatedAt());

        if (book.getCategory() != null) {
            CategoryDTO catDto = new CategoryDTO();
            catDto.setId(book.getCategory().getId());
            catDto.setNome(book.getCategory().getNome());
            catDto.setDescricao(book.getCategory().getDescricao());
            catDto.setCor(book.getCategory().getCor());
            dto.setCategoria(catDto);
        }

        return dto;
    }
}
