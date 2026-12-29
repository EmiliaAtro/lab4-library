package by.ipprpo.library.service;

import by.ipprpo.library.config.ApplicationConfig;
import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public final class ConfiguredLibrary {
    private final BookRepository repository;
    private final ApplicationConfig config;
    private final String renewalKey;
    private final Map<String, Loan> loans = new HashMap<>();

    public ConfiguredLibrary(BookRepository repository, ApplicationConfig config, String renewalKey) {
        this.repository = repository;
        this.config = config;
        this.renewalKey = renewalKey;
    }

    public LocalDate issueBook(String bookId, Reader reader, LocalDate today) {
        Book book = repository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Книга не найдена: " + bookId));
        if (book.isIssued()) {
            throw new IllegalStateException("Книга уже выдана: " + bookId);
        }
        long activeLoans = loans.values().stream()
                .filter(loan -> loan.readerId().equals(reader.getId())).count();
        if (activeLoans >= config.maxBooksPerReader()) {
            throw new IllegalStateException("Достигнут лимит книг для читателя " + reader.getId()
                    + ": " + config.maxBooksPerReader());
        }
        LocalDate dueDate = today.plusDays(config.loanDays());
        book.setIssued(true);
        repository.update(book);
        loans.put(bookId, new Loan(reader.getId(), dueDate));
        return dueDate;
    }

    public void returnBook(String bookId) {
        Loan loan = loans.remove(bookId);
        if (loan == null) {
            throw new IllegalStateException("Нет активной выдачи книги: " + bookId);
        }
        Book book = repository.findById(bookId).orElseThrow();
        book.setIssued(false);
        repository.update(book);
    }

    public LocalDate renewBook(String bookId, String presentedKey) {
        if (renewalKey == null || renewalKey.isBlank() || presentedKey == null
                || !MessageDigest.isEqual(renewalKey.getBytes(StandardCharsets.UTF_8),
                        presentedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new SecurityException("Нет доступа к продлению срока выдачи");
        }
        Loan loan = loans.get(bookId);
        if (loan == null) {
            throw new IllegalStateException("Нет активной выдачи книги: " + bookId);
        }
        LocalDate extended = loan.dueDate().plusDays(config.loanDays());
        loans.put(bookId, new Loan(loan.readerId(), extended));
        return extended;
    }

    private record Loan(String readerId, LocalDate dueDate) {
    }
}
