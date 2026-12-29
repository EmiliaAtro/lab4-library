package by.ipprpo.library.service;

import by.ipprpo.library.metrics.LibraryMetrics;
import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Library {
    private static final Logger log = LoggerFactory.getLogger(Library.class);
    private final BookRepository bookRepository;

    public Library(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void issueBook(String bookId, Reader reader) {
        LibraryMetrics.OPERATIONS_TOTAL.increment();

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> {
                    LibraryMetrics.OPERATIONS_ERROR_TOTAL.increment();
                    LibraryMetrics.BOOKS_UNAVAILABLE_TOTAL.increment();
                    log.error("Issue failed: book with id={} not found for reader '{}'",
                            bookId, reader.getName());
                    return new IllegalArgumentException("Книга с ID " + bookId + " не найдена!");
                });

        if (book.isIssued()) {
            LibraryMetrics.OPERATIONS_ERROR_TOTAL.increment();
            LibraryMetrics.BOOKS_UNAVAILABLE_TOTAL.increment();
            log.warn("Book '{}' (id={}) is already issued; cannot issue to '{}'",
                    book.getTitle(), bookId, reader.getName());
            throw new IllegalStateException(
                    "Ошибка: Книга '" + book.getTitle() + "' уже выдана другому читателю!");
        }

        book.setIssued(true);
        bookRepository.update(book);
        LibraryMetrics.OPERATIONS_SUCCESS_TOTAL.increment();
        LibraryMetrics.BOOKS_ISSUED_TOTAL.increment();
        log.info("Book '{}' (id={}) issued to reader '{}'",
                book.getTitle(), bookId, reader.getName());
    }

    public void returnBook(String bookId) {
        LibraryMetrics.OPERATIONS_TOTAL.increment();

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> {
                    LibraryMetrics.OPERATIONS_ERROR_TOTAL.increment();
                    LibraryMetrics.BOOKS_UNAVAILABLE_TOTAL.increment();
                    log.error("Return failed: book with id={} not found", bookId);
                    return new IllegalArgumentException("Книга с ID " + bookId + " не найдена!");
                });

        if (!book.isIssued()) {
            LibraryMetrics.OPERATIONS_ERROR_TOTAL.increment();
            LibraryMetrics.BOOKS_UNAVAILABLE_TOTAL.increment();
            log.warn("Book '{}' (id={}) is not issued; return operation skipped",
                    book.getTitle(), bookId);
            return;
        }

        book.setIssued(false);
        bookRepository.update(book);
        LibraryMetrics.OPERATIONS_SUCCESS_TOTAL.increment();
        LibraryMetrics.BOOKS_RETURNED_TOTAL.increment();
        log.info("Book '{}' (id={}) returned to library", book.getTitle(), bookId);
    }

    public String exportLibraryToJson() {
        List<Book> allBooks = bookRepository.findAll();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        log.info("Exported {} books to JSON", allBooks.size());
        return gson.toJson(allBooks);
    }
}