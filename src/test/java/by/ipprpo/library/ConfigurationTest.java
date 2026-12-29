package by.ipprpo.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import by.ipprpo.library.config.ApplicationConfig;
import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import by.ipprpo.library.repository.InMemoryBookRepository;
import by.ipprpo.library.service.ConfiguredLibrary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class ConfigurationTest {
    @TempDir
    Path temporaryDirectory;

    private Path configFile(String environment, String limit, String days) throws IOException {
        Path file = temporaryDirectory.resolve("settings.properties");
        Files.writeString(file, "app.environment=" + environment + "\n"
                + "library.max.books.per.reader=" + limit + "\n"
                + "library.loan.days=" + days + "\n");
        return file;
    }

    @Test
    void loadsBothEnvironmentsAndChangesBusinessRules() throws Exception {
        ApplicationConfig dev = ApplicationConfig.load(configFile("dev", "3", "7"), "dev");
        ApplicationConfig test = ApplicationConfig.load(configFile("test", "1", "30"), "test");
        assertEquals(3, dev.maxBooksPerReader());
        assertEquals(7, dev.loanDays());
        assertEquals(1, test.maxBooksPerReader());
        assertEquals(30, test.loanDays());
        assertEquals(LocalDate.of(2026, 1, 8), issueOne(dev));
        assertEquals(LocalDate.of(2026, 1, 31), issueOne(test));
    }

    private LocalDate issueOne(ApplicationConfig config) {
        BookRepository repository = new InMemoryBookRepository();
        repository.save(new Book("B1", "Книга 1", "Автор"));
        return new ConfiguredLibrary(repository, config, null)
                .issueBook("B1", new Reader("R1", "Эмилия"), LocalDate.of(2026, 1, 1));
    }

    @Test
    void rejectsLimitButAllowsAnotherReaderAndReturn() throws Exception {
        ApplicationConfig config = ApplicationConfig.load(configFile("test", "1", "30"), "test");
        BookRepository repository = new InMemoryBookRepository();
        repository.save(new Book("B1", "Книга 1", "Автор"));
        repository.save(new Book("B2", "Книга 2", "Автор"));
        ConfiguredLibrary library = new ConfiguredLibrary(repository, config, null);
        Reader first = new Reader("R1", "Эмилия");
        library.issueBook("B1", first, LocalDate.of(2026, 1, 1));
        assertThrows(IllegalStateException.class,
                () -> library.issueBook("B2", first, LocalDate.of(2026, 1, 1)));
        library.returnBook("B1");
        library.issueBook("B2", first, LocalDate.of(2026, 1, 1));
        assertTrue(repository.findById("B2").orElseThrow().isIssued());
    }

    @Test
    void rejectsInvalidConfiguration() throws Exception {
        assertThrows(IllegalArgumentException.class,
                () -> ApplicationConfig.load(configFile("dev", "abc", "7"), "dev"));
        assertThrows(IllegalArgumentException.class,
                () -> ApplicationConfig.load(configFile("dev", "3", "0"), "dev"));
        assertThrows(IllegalArgumentException.class,
                () -> ApplicationConfig.load(configFile("prod", "3", "7"), "prod"));
        assertThrows(IllegalArgumentException.class,
                () -> ApplicationConfig.load(configFile("dev", "3", "7"), "test"));
        Path missingKey = temporaryDirectory.resolve("missing-key.properties");
        Files.writeString(missingKey, "app.environment=dev\nlibrary.loan.days=7\n");
        assertThrows(IllegalArgumentException.class, () -> ApplicationConfig.load(missingKey, "dev"));
        assertThrows(IOException.class,
                () -> ApplicationConfig.load(temporaryDirectory.resolve("absent.properties"), "dev"));
    }

    @Test
    void renewalRequiresMatchingTestKeyAndExtendsConfiguredPeriod() throws Exception {
        ApplicationConfig config = ApplicationConfig.load(configFile("dev", "3", "7"), "dev");
        BookRepository repository = new InMemoryBookRepository();
        repository.save(new Book("B1", "Книга 1", "Автор"));
        String testKey = UUID.randomUUID().toString();
        ConfiguredLibrary library = new ConfiguredLibrary(repository, config, testKey);
        library.issueBook("B1", new Reader("R1", "Эмилия"), LocalDate.of(2026, 1, 1));
        assertThrows(SecurityException.class, () -> library.renewBook("B1", "wrong"));
        assertEquals(LocalDate.of(2026, 1, 15), library.renewBook("B1", testKey));
    }
}
