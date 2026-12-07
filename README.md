# TaskFlow — Monolithic Java Web Application

A single-deployable monolithic Java 17 web application built with Spring Boot, Thymeleaf, Spring Data JPA, and an embedded H2 database (no microservices).

## Architecture

- `com.example.demo.DemoApplication`: Spring Boot entry point.
- `com.example.demo.model`: `Task` JPA entity, `TaskPriority`, and `TaskStatus`.
- `com.example.demo.repository`: `TaskRepository` (`JpaRepository`) with status and keyword search.
- `com.example.demo.service`: `TaskService` encapsulating task CRUD, status transitions, and summary counts.
- `com.example.demo.controller`: `TaskController` serving server-rendered Thymeleaf views.
- `src/main/resources/templates/`: `index.html` and `edit.html` Thymeleaf templates.
- `src/main/resources/static/css/styles.css`: Styling for the UI.

## Running Locally

```bash
mvn spring-boot:run
```

Then open `http://localhost:8080` in your browser.
The H2 database console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/demodb`, username: `sa`, empty password).

## Running Tests

```bash
mvn test
```
