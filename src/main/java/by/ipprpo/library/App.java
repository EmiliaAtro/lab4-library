package by.ipprpo.library;

import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import by.ipprpo.library.repository.InMemoryBookRepository;
import by.ipprpo.library.service.Library;

public class App {
    public static void main(String[] args) {
        BookRepository bookRepository = new InMemoryBookRepository();
        Library library = new Library(bookRepository);

        Book book1 = new Book("B1", "Преступление и наказание", "Ф. Достоевский");
        bookRepository.save(book1);

        Reader reader1 = new Reader("R1", "Эмилия");
        Reader reader2 = new Reader("R2", "Иван");

        System.out.println("=== Сценарий 1: Успешная выдача книги ===");
        try {
            library.issueBook("B1", reader1);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n=== Сценарий 2: Повторная выдача книги ===");
        try {
            library.issueBook("B1", reader2);
        } catch (IllegalStateException e) {
            System.out.println("Поймано исключение: " + e.getMessage());
        }

        System.out.println("\n=== Сценарий 3: Запрос несуществующей книги ===");
        try {
            library.issueBook("B999", reader1);
        } catch (IllegalArgumentException e) {
            System.out.println("Поймано исключение: " + e.getMessage());
        }
    }
}
