package by.ipprpo.library;

import by.ipprpo.library.config.ApplicationConfig;
import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import by.ipprpo.library.repository.InMemoryBookRepository;
import by.ipprpo.library.service.ConfiguredLibrary;
import java.time.LocalDate;

public final class ConfigApp {
    private ConfigApp() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || (!args[0].equals("--check") && !args[0].equals("--demo")
                && !args[0].equals("--renewal-check"))) {
            throw new IllegalArgumentException("Использование: ConfigApp --check|--demo|--renewal-check");
        }
        ApplicationConfig config = ApplicationConfig.loadSelected();
        System.out.printf("Окружение: %s; лимит книг: %d; срок выдачи: %d дней%n",
                config.environment(), config.maxBooksPerReader(), config.loanDays());
        if (args[0].equals("--check")) {
            return;
        }

        BookRepository repository = new InMemoryBookRepository();
        for (int i = 1; i <= config.maxBooksPerReader() + 1; i++) {
            repository.save(new Book("B" + i, "Книга " + i, "Автор"));
        }
        String key = System.getenv("RENEWAL_TEST_KEY");
        ConfiguredLibrary library = new ConfiguredLibrary(repository, config, key);
        Reader reader = new Reader("R1", "Эмилия");
        LocalDate today = LocalDate.of(2026, 1, 1);
        for (int i = 1; i <= config.maxBooksPerReader(); i++) {
            LocalDate due = library.issueBook("B" + i, reader, today);
            System.out.println("Выдана B" + i + "; вернуть до " + due);
        }
        try {
            library.issueBook("B" + (config.maxBooksPerReader() + 1), reader, today);
            throw new IllegalStateException("Проверка лимита не сработала");
        } catch (IllegalStateException expected) {
            if (expected.getMessage().equals("Проверка лимита не сработала")) {
                throw expected;
            }
            System.out.println("Ожидаемый отказ: " + expected.getMessage());
        }
        if (args[0].equals("--renewal-check")) {
            LocalDate extended = library.renewBook("B1", System.getenv("RENEWAL_REQUEST_KEY"));
            System.out.println("Доступ к продлению подтверждён; новый срок: " + extended);
        }
    }
}
