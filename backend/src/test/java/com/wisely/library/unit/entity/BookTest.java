package com.wisely.library.unit.entity;

import com.wisely.library.entity.Book;
import com.wisely.library.entity.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Book Entity Tests")
class BookTest {

    @Test
    @DisplayName("Should create book with all fields")
    void shouldCreateBookWithAllFields() {
        // Given
        Category category = new Category();
        category.setNome("Tecnologia");

        // When
        Book book = new Book();
        book.setIsbn("9788575226329");
        book.setTitulo("Clean Code");
        book.setAutor("Robert C. Martin");
        book.setEditora("Prentice Hall");
        book.setAnoPublicacao(2008);
        book.setEdicao("1ª");
        book.setGenero("Programação");
        book.setExemplaresDisponiveis(3);
        book.setTotalExemplares(5);
        book.setCategory(category);

        // Then
        assertThat(book.getIsbn()).isEqualTo("9788575226329");
        assertThat(book.getTitulo()).isEqualTo("Clean Code");
        assertThat(book.getAutor()).isEqualTo("Robert C. Martin");
        assertThat(book.getExemplaresDisponiveis()).isEqualTo(3);
        assertThat(book.getTotalExemplares()).isEqualTo(5);
        assertThat(book.getCategory()).isEqualTo(category);
    }

    @Test
    @DisplayName("Should check if book is available")
    void shouldCheckIfBookIsAvailable() {
        // Given
        Book availableBook = new Book();
        availableBook.setExemplaresDisponiveis(3);

        Book unavailableBook = new Book();
        unavailableBook.setExemplaresDisponiveis(0);

        // Then
        assertThat(availableBook.getExemplaresDisponiveis()).isGreaterThan(0);
        assertThat(unavailableBook.getExemplaresDisponiveis()).isZero();
    }
}
