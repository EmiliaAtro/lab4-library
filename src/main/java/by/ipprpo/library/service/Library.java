package by.ipprpo.library.service;

import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.List;

public class Library {
    private final BookRepository bookRepository;

    public Library(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void issueBook(String bookId, Reader reader) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Книга с ID " + bookId + " не найдена!"));

        if (book.isIssued()) {
            throw new IllegalStateException("Ошибка: Книга '" + book.getTitle() + "' уже выдана другому читателю!");
        }

        book.setIssued(true);
        bookRepository.update(book);
        System.out.println("Книга '" + book.getTitle() + "' успешно выдана читателю: " + reader.getName());
    }
    public String exportLibraryToJson() {
        List<Book> allBooks = bookRepository.findAll();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(allBooks);
    }
}