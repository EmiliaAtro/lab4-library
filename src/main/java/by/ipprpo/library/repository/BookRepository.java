package by.ipprpo.library.repository;

import by.ipprpo.library.model.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    void save(Book book);
    Optional<Book> findById(String id);
    void update(Book book);
    List<Book> findAll();
}