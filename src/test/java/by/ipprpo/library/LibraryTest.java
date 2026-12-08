package by.ipprpo.library;

import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import by.ipprpo.library.repository.InMemoryBookRepository;
import by.ipprpo.library.service.Library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LibraryTest {

    private BookRepository bookRepository;
    private Library library;
    private Reader reader1;
    private Reader reader2;

    @BeforeEach
    void setUp() {
        bookRepository = new InMemoryBookRepository();
        library = new Library(bookRepository);
        reader1 = new Reader("R1", "Эмилия");
        reader2 = new Reader("R2", "Иван");
    }

    @Test
    @DisplayName("Тест 1: Успешная выдача свободной книги")
    void test1_SuccessBookIssuance() {
        Book book = new Book("B1", "Война", "Л. Толстой");
        bookRepository.save(book);

        library.issueBook("B1", reader1);

        Book savedBook = bookRepository.findById("B1").orElseThrow();
        assertTrue(savedBook.isIssued(), "Статус книги должен быть isIssued = true");
    }

    @Test
    @DisplayName("Тест 2: Запрос несуществующей книги")
    void test2_BookNotFoundException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> library.issueBook("B1", reader1)
        );
    }

    @Test
    @DisplayName("Тест 3: Индивидуальное задание — запрет повторной выдачи")
    void test3_AlreadyIssuedBookException() {
        Book book = new Book("B1", "Преступление и наказание", "Ф. Достоевский");
        bookRepository.save(book);
        library.issueBook("B1", reader1);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> library.issueBook("B1", reader2)
        );

        assertEquals("Ошибка: Книга 'Преступление и наказание' уже выдана другому читателю!", exception.getMessage());
    }

    @Test
    @DisplayName("Тест 4: Отображение статуса книги в форматированной строке")
    void formattedInfoReflectsBookStatus() {
        Book book = new Book("B-10", "Мастер и Маргарита", "М. А. Булгаков");
        assertTrue(book.getFormattedInfo().contains("в наличии"));

        book.setIssued(true);
        assertFalse(book.getFormattedInfo().contains("выдана"));
    }
}