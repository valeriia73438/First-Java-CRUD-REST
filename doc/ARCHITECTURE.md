# Как объяснить проект на оценивании

## Путь запроса

`HTTP → StudentRestController → StudentService → StudentRepository → H2`

Файлы Java находятся в `src/main/java/pl/edu/vistula/students/`.
Графический интерфейс `StudentView` тоже вызывает `StudentService`, поэтому GUI и API
работают с одними записями. После изменения через API нужно обновить страницу GUI.

## Где находится логика

| Файл | Назначение |
| --- | --- |
| `StudentApplication.java` | Запускает Spring Boot; добавляет три примера, если база пустая |
| `Student.java` | JPA-сущность: id, firstName, lastName, email, course; ограничения Jakarta Validation |
| `StudentRestController.java` | Принимает HTTP-запросы и формирует ответы CRUD и статистики |
| `StudentService.java` | Сохраняет, ищет, обновляет и удаляет записи; фильтрует имена; считает записи |
| `StudentRepository.java` | Наследует JpaRepository; Spring Data реализует доступ к базе |
| `StudentView.java` | Таблица и форма Vaadin; использует тот же сервис |
| `InfoController.java` | Возвращает ID владельца 73438, название и версию приложения |
| `ApiExceptionHandler.java` | Преобразует ошибки запроса и отсутствующие ID в JSON-ответы |

## Как работает статистика

`@RequestMapping("/api/students")` задаёт общий префикс контроллера.
`@GetMapping("/statistics")` добавляет точный маршрут GET `/api/students/statistics`.
Spring выбирает этот статический маршрут раньше переменного `/{id}`.

Метод контроллера вызывает `service.count()`, а сервис — `repository.count()`.
Репозиторий считает записи в базе при каждом запросе. Число не зашито в код.
Java record `StudentStatistics` содержит `long totalStudents` и `String contributorStudentId`.
Spring сериализует результат в JSON: число и строку соответственно.
ID `73952` обозначает автора статистики — Марию; `/api/info` содержит ID владельца проекта `73438`.

## Хранение и статусы

В `src/main/resources/application.properties` настроена файловая база
`jdbc:h2:file:./data/students`. Данные сохраняются при перезапуске; локальная база исключена из Git.
Тесты используют отдельные базы в памяти. Проверка PR использовала другой файл H2 на порту 8082.

- GET и успешный PUT возвращают 200.
- POST создаёт новую запись с ID базы, возвращает 201 и заголовок Location.
- PUT берёт ID из URL, проверяет существование и заменяет четыре поля; новую запись не создаёт.
- DELETE возвращает 204 без тела.
- Некорректное тело или параметр дают 400, отсутствующая запись — 404.
- `@Valid` проверяет поля; `@Transactional` объединяет чтение и изменение в транзакцию.

## Практика без подсказок

1. Запусти `./mvnw test`, затем `./mvnw spring-boot:run` на Java 21.
2. Выполни `curl -i http://localhost:8080/api/students/statistics` и объясни поля JSON.
3. Создай запись через POST из README, повтори статистику и удали запись. Объясни изменение на единицу.
4. Найди `findByName`: фильтр проверяет подстроку имени или фамилии без учёта регистра.
5. Найди тест `statisticsTracksStudentCreationAndDeletion` в `StudentRestControllerTest.java`:
   он сравнивает счётчик с исходным значением, а не с фиксированным числом.
6. Для тренировки добавь поле ответа статистики, измени record и соответствующую проверку JSON в тесте.
7. Отправь неверный email и запрос несуществующего ID; проследи, где возникают 400 и 404.

При занятом порте можно запустить `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8083`.
Если другая копия приложения уже открыла тот же файл H2, сначала останови её либо используй отдельный URL базы.
