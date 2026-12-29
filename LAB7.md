# ЛР 7 — конфигурация библиотеки

## Что добавлено

- `config/dev.properties`: максимум 3 книги на читателя, срок 7 дней.
- `config/test.properties`: максимум 1 книга на читателя, срок 30 дней.
- `ApplicationConfig` читает внешний файл, проверяет обязательные поля, числа и окружение.
- `ConfiguredLibrary` применяет оба параметра при выдаче и проверяет лимит. Операция продления требует тестовый ключ.
- `ConfigApp` запускает проверку и демонстрацию без сервера, поэтому ЛР 6 на порту 8081 можно оставить работающей.
- Jenkinsfile выбирает `APP_ENV`, сохраняет прежние этапы, проверяет конфигурацию и выполняет продление с Jenkins Credential.

## Локальная демонстрация

В терминале VS Code откройте папку проекта. Соберите JAR один раз:

```sh
mvn test package
shasum -a 256 target/lab1_library-1.0-SNAPSHOT.jar
```

Запустите один и тот же JAR с двумя внешними конфигурациями:

```sh
APP_CONFIG=config/dev.properties java -cp target/lab1_library-1.0-SNAPSHOT.jar by.ipprpo.library.ConfigApp --demo
APP_CONFIG=config/test.properties java -cp target/lab1_library-1.0-SNAPSHOT.jar by.ipprpo.library.ConfigApp --demo
shasum -a 256 target/lab1_library-1.0-SNAPSHOT.jar
```

В первом случае выданы три книги со сроком 7 дней, в другом — одна со сроком 30 дней. Следующая выдача отклоняется. Хеш JAR не меняется.

Для эксперимента без изменения файлов в Git скопируйте `config/dev.properties` во временный файл, измените там лимит `3` на `2`, передайте путь через `APP_CONFIG` и повторите `--demo`. Сборку не повторяйте. Для ошибки задайте срок `0`: `--check` завершится с сообщением о недопустимом параметре.

Приоритет выбора файла: системное свойство `-Dapp.config=...`, затем переменная `APP_CONFIG`. Если указан `APP_ENV`, значение `app.environment` в файле обязано с ним совпадать.

## Jenkins

Создайте в Jenkins Credential типа **Secret text** с ID `lab7-renewal-test-key`. Используйте только вымышленное учебное значение. В Jenkinsfile значение не записывается и не печатается. Параметр `APP_ENV` выбирается при `Build with Parameters`; Pipeline выполняет `Build`, `Static Analysis`, `Test`, `Package`, `Configuration Check`, `Renewal Access Check`.

Для защиты запустите две сборки, `dev` и `test`. В Console Output покажите разные лимиты и сроки, успешное продление и отсутствие самого значения ключа. Локальные секретные файлы `config/local-secrets.properties` и `config/*.local.properties` исключены из Git.

## Связь с ЛР 6

Существующий `MetricsApp` продолжает отдавать метрики на `http://localhost:8081/metrics`; Prometheus и Grafana остаются открытыми. Демонстрация ЛР 7 использует отдельный кратковременный запуск Java и не занимает порт 8081.
