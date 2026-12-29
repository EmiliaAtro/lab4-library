package by.ipprpo.library.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Logger;

public final class ApplicationConfig {
    private static final Logger LOG = Logger.getLogger(ApplicationConfig.class.getName());
    private final String environment;
    private final int maxBooksPerReader;
    private final int loanDays;

    private ApplicationConfig(String environment, int maxBooksPerReader, int loanDays) {
        this.environment = environment;
        this.maxBooksPerReader = maxBooksPerReader;
        this.loanDays = loanDays;
    }

    public static ApplicationConfig loadSelected() throws IOException {
        String path = System.getProperty("app.config");
        if (path == null || path.isBlank()) {
            path = System.getenv("APP_CONFIG");
        }
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Укажите -Dapp.config или APP_CONFIG с путём к внешнему файлу");
        }
        return load(Path.of(path), System.getenv("APP_ENV"));
    }

    public static ApplicationConfig load(Path path, String expectedEnvironment) throws IOException {
        if (!Files.isRegularFile(path)) {
            throw new IOException("Файл конфигурации не найден: " + path);
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        }
        String environment = required(properties, "app.environment");
        if (!environment.equals("dev") && !environment.equals("test")) {
            throw new IllegalArgumentException("Неподдерживаемое окружение: " + environment);
        }
        if (expectedEnvironment != null && !expectedEnvironment.isBlank()
                && !environment.equals(expectedEnvironment)) {
            throw new IllegalArgumentException("Окружение файла " + environment
                    + " не совпадает с выбранным " + expectedEnvironment);
        }
        int maxBooks = positiveInt(properties, "library.max.books.per.reader");
        int days = positiveInt(properties, "library.loan.days");
        LOG.info("Загружена конфигурация окружения " + environment + " из " + path);
        return new ApplicationConfig(environment, maxBooks, days);
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Отсутствует обязательный параметр: " + key);
        }
        return value.trim();
    }

    private static int positiveInt(Properties properties, String key) {
        String value = required(properties, key);
        try {
            int result = Integer.parseInt(value);
            if (result <= 0) {
                throw new IllegalArgumentException("Параметр " + key + " должен быть больше нуля");
            }
            return result;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Параметр " + key + " должен быть целым числом", exception);
        }
    }

    public String environment() {
        return environment;
    }

    public int maxBooksPerReader() {
        return maxBooksPerReader;
    }

    public int loanDays() {
        return loanDays;
    }
}
