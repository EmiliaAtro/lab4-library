# ЛР 6 — мониторинг библиотеки

## Запуск на этом Mac

1. В каталоге проекта выполните `mvn package` и запустите `mvn exec:java -Dexec.mainClass=by.ipprpo.library.MetricsApp`. Если приложение уже работает в терминале VS Code, второй экземпляр не нужен.
2. Проверьте endpoint: http://localhost:8081/metrics. В приложении команды `1` (выдать книгу), `2` (вернуть книгу), `3` (ошибка: несуществующая книга), `0` (завершить).
3. Конфигурация Prometheus находится в `prometheus.yml`. На этом Mac она также установлена как `/opt/homebrew/etc/prometheus.yml`. Запуск: `brew services restart prometheus`. Проверка Target: http://localhost:9090/targets — `lab6-library` должен быть `UP`.
4. Grafana: `brew services start grafana`. Источник `Prometheus Library` направлен на `http://127.0.0.1:9090`. Dashboard: http://localhost:3000/d/library-lab6/monitoring-biblioteki-e28094-lr-6. Его исходник и файлы provisioning находятся в `grafana/`.

## Метрики и PromQL

| Метрика | Значение |
| --- | --- |
| `library_operations_total` | Все попытки выдачи и возврата |
| `library_operations_success_total` | Успешные операции |
| `library_operations_error_total` | Ошибки и неуспешные попытки |
| `library_books_issued_total` | Успешные выдачи книг |
| `library_books_returned_total` | Успешные возвраты книг |
| `library_books_unavailable_total` | Попытки работы с недоступной или отсутствующей книгой |

Каждое имя из таблицы можно ввести как отдельный запрос PromQL в Prometheus или Grafana Explore. График Dashboard показывает три счётчика операций во времени. Это накопительные значения: после перезапуска Java-приложения они начинаются заново.

## Проверенный эксперимент

В одном запуске приложения до эксперимента: всего 4, успешно 3, ошибок 1, выдано 2, возвращено 1, недоступных книг 1. Затем выполнены команды `2`, `1`, `3`. После опроса Prometheus: всего 7, успешно 5, ошибок 2, выдано 3, возвращено 2, недоступных книг 2. Первые две команды завершились успешно, третья нашла отсутствующую книгу. Значения проверены в PromQL и на Dashboard.

## Logging и Monitoring

Лог содержит описание отдельного события, например `Issue failed: book with id=missing-id not found`. Метрика `library_books_unavailable_total` показывает число таких случаев, а график — изменение числа во времени. Лог полезен для выяснения причины конкретного сбоя, метрика — для оценки частоты и динамики.

## Проверка сборки

`mvn package` запускает Checkstyle и JUnit перед созданием JAR. `Jenkinsfile` выполняет Checkout, Build, Static Analysis, Test и Package. Результаты Jenkins нужно проверять для коммита, отправленного в `main`.
