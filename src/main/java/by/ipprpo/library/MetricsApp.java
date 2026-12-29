package by.ipprpo.library;

import by.ipprpo.library.metrics.LibraryMetrics;
import by.ipprpo.library.model.Book;
import by.ipprpo.library.model.Reader;
import by.ipprpo.library.repository.BookRepository;
import by.ipprpo.library.repository.InMemoryBookRepository;
import by.ipprpo.library.service.Library;
import com.sun.net.httpserver.HttpServer;
import java.util.Scanner;

public class MetricsApp {
    public static void main(String[] args) throws Exception {
        HttpServer server = LibraryMetrics.startMetricsServer(8081);
        System.out.println("Metrics endpoint: http://localhost:8081/metrics");

        BookRepository repository = new InMemoryBookRepository();
        repository.save(new Book("b1", "Война и мир", "Толстой"));
        Library library = new Library(repository);
        Reader reader = new Reader("R1", "Эмилия");

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("1 - issue book | 2 - return book | 3 - error test | 0 - exit");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    try {
                        library.issueBook("b1", reader);
                        System.out.println("OK: issued");
                    } catch (RuntimeException e) {
                        System.out.println("FAIL: " + e.getMessage());
                    }
                    break;
                case "2":
                    try {
                        library.returnBook("b1");
                        System.out.println("OK: returned");
                    } catch (RuntimeException e) {
                        System.out.println("FAIL: " + e.getMessage());
                    }
                    break;
                case "3":
                    try {
                        library.issueBook("missing-id", reader);
                    } catch (RuntimeException e) {
                        System.out.println("EXPECTED ERROR: " + e.getMessage());
                    }
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Unknown command");
                    break;
            }
        }

        scanner.close();
        server.stop(0);
    }
}