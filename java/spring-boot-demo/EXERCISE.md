# Spring Boot exercise: a tasks API

You rebuild a small REST API from an empty Spring Initializr project, step by step, and compare each step with the reference project in this folder. Plan about two hours. It assumes you have read the Java course up to the Spring Boot module and that you know NestJS or a similar framework.

The reference uses Spring Boot 4.2.0 on Java 25, with Spring MVC, Spring Data JPA, an in-memory H2 database, Bean Validation and Actuator.

## NestJS to Spring at a glance

| NestJS | Spring Boot | In this project |
| --- | --- | --- |
| `@Module` and `AppModule` | `@SpringBootApplication` plus component scanning of its package | `TasksApplication` |
| `@Injectable()` provider | `@Service`, `@Component`, `@Repository` bean (singleton by default) | `TaskService` |
| constructor injection | constructor injection, no annotation needed with one constructor | `TaskService`, `TaskController` |
| `@Controller('tasks')` | `@RestController` with `@RequestMapping("/api/tasks")` | `TaskController` |
| `@Get(':id')`, `@Param('id')` | `@GetMapping("/{id}")`, `@PathVariable` | `TaskController` |
| `@Body()` with a DTO class | `@RequestBody` with a record | `CreateTaskRequest` |
| `ValidationPipe` and class-validator | `@Valid` plus Jakarta Bean Validation (`@NotBlank`, `@Size`) | `CreateTaskRequest` |
| exception filter | `@RestControllerAdvice` with `@ExceptionHandler` methods | `ApiExceptionHandler` |
| `ConfigService` | `@ConfigurationProperties` record bound from `application.properties` | `TasksProperties` |
| TypeORM entity and repository | JPA `@Entity` and a Spring Data `JpaRepository` interface | `Task`, `TaskRepository` |
| `@nestjs/terminus` health check | Actuator `/actuator/health` | `application.properties` |
| Jest with `Test.createTestingModule` | JUnit, Mockito, `@WebMvcTest`, `@DataJpaTest`, `@SpringBootTest` | `src/test/java` |

## Running the reference project

You need JDK 25. Maven comes with the project through the wrapper (`./mvnw`), so nothing else to install.

```bash
cd java/spring-boot-demo
./mvnw test              # 9 tests: unit, web slice, JPA slice and a smoke test
./mvnw spring-boot:run   # starts on http://localhost:8080
```

In another terminal:

```bash
curl -i -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' -d '{"title":"Learn Spring Boot"}'
curl localhost:8080/api/tasks
curl localhost:8080/api/tasks/1
curl -X PATCH localhost:8080/api/tasks/1/done
curl -i -X DELETE localhost:8080/api/tasks/1
curl -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' -d '{"title":""}'   # 400
curl localhost:8080/api/tasks/99                                                              # 404
curl localhost:8080/actuator/health
```

Errors come back as `ProblemDetail` JSON (RFC 9457), for example `{"detail":"Task 99 not found","status":404,"title":"Not Found"}`.

The H2 console is optional. Open http://localhost:8080/h2-console, use the JDBC URL `jdbc:h2:mem:tasks`, user `sa` and an empty password.

## Steps

Work in a new folder outside this one, so you can diff your files against the reference at each step.

### Step 1: generate the project (10 min)

Goal: a project that compiles and starts.

Go to https://start.spring.io and choose Maven, Java, the latest stable Spring Boot 4.x, Java 25, group `dev.learning`, artifact `tasks`. Add the dependencies Spring Web, Validation, Spring Data JPA, H2 Database and Spring Boot Actuator. Download, unzip, then run `./mvnw spring-boot:run`.

Hints. Open `pom.xml` and notice that Boot 4 splits starters by module: `spring-boot-starter-webmvc` for the web layer, and one `-test` starter per module (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`). The parent POM `spring-boot-starter-parent` pins every library version, so the dependencies have no `<version>`. Think of it as a curated lockfile.

Compare with `pom.xml` and `TasksApplication.java`.

### Step 2: the entity and the repository (15 min)

Goal: a `Task` table with `id`, `title`, `done` and `createdAt`, and a repository to read and write it.

Hints. Annotate the class with `@Entity` and the id with `@Id @GeneratedValue`. JPA needs a no-arg constructor, which you can make `protected`. Use `Instant` for the timestamp. The repository is only an interface: `interface TaskRepository extends JpaRepository<Task, Long>`. Spring Data writes the implementation at startup. Add `long countByDoneFalse()` and let Spring derive the SQL from the method name.

Hibernate creates the schema on the embedded database by default, which is fine for H2. A real database would use Flyway or Liquibase migrations instead.

Compare with `Task.java` and `TaskRepository.java`.

### Step 3: a repository test (10 min)

Goal: prove that `countByDoneFalse` ignores finished tasks.

Hints. Annotate the test class with `@DataJpaTest` (package `org.springframework.boot.data.jpa.test.autoconfigure` in Boot 4). It starts only JPA, on an in-memory database, and rolls back each test. Inject the repository with `@Autowired` on a field, which is acceptable in tests. Assert with AssertJ: `assertThat(repository.countByDoneFalse()).isEqualTo(1)`.

Compare with `TaskRepositoryTest.java`.

### Step 4: typed configuration (10 min)

Goal: a limit on open tasks, read from `application.properties` as `app.tasks.max-open=5`.

Hints. Write `@ConfigurationProperties("app.tasks") public record TasksProperties(int maxOpen) {}` and add `@ConfigurationPropertiesScan` on the application class. Kebab case in the file (`max-open`) binds to camel case in Java (`maxOpen`). Inject the record wherever you need it, like any other bean.

Compare with `TasksProperties.java`, `application.properties` and `TasksApplication.java`.

### Step 5: the service (15 min)

Goal: `findAll`, `get(id)`, `create(title)`, `markDone(id)` and `delete(id)` with the business rules.

Hints. Annotate with `@Service` and take the repository and the properties in the constructor. `get` uses `findById(id).orElseThrow(...)` with a `TaskNotFoundException` that extends `RuntimeException`. `create` throws a `TooManyOpenTasksException` when `countByDoneFalse()` reaches the limit. Put `@Transactional(readOnly = true)` on the class and `@Transactional` on the methods that write. In `markDone`, try not calling `save`: inside a transaction the entity is managed, and Hibernate writes the change at commit.

Compare with `TaskService.java` and the two exception classes.

### Step 6: a unit test without Spring (15 min)

Goal: test the service rules in milliseconds, with no application context.

Hints. Use `@ExtendWith(MockitoExtension.class)` and `@Mock TaskRepository`. Build the service yourself with `new TaskService(repository, new TasksProperties(2))`. Stub with `given(...).willReturn(...)` and check that `save` is never called when the limit is reached with `verify(repository, never()).save(any())`. If a class is hard to test this way, its constructor is probably doing too much.

Compare with `TaskServiceTest.java`.

### Step 7: DTOs and the controller (20 min)

Goal: the five endpoints under `/api/tasks`.

Hints. Write two records. `CreateTaskRequest(@NotBlank @Size(max = 100) String title)` is the input, and `TaskResponse` is the output with a static `from(Task)` factory, so the entity never leaks into the API. In the controller, `@PostMapping` takes `@Valid @RequestBody CreateTaskRequest` and returns `ResponseEntity.created(location).body(...)`. Build the location with `ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri()`. `@DeleteMapping` returns `void` with `@ResponseStatus(HttpStatus.NO_CONTENT)`. Mark done with `@PatchMapping("/{id}/done")`.

Compare with `CreateTaskRequest.java`, `TaskResponse.java` and `TaskController.java`.

### Step 8: error handling (10 min)

Goal: 404 for an unknown task, 409 when the limit is reached, 400 for an invalid body, all as `ProblemDetail`.

Hints. Create a `@RestControllerAdvice` class that extends `ResponseEntityExceptionHandler`. The base class already turns validation failures into a 400 `ProblemDetail`. Add one `@ExceptionHandler` method per custom exception that returns `ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage())`. Try the curl commands above.

Compare with `ApiExceptionHandler.java`.

### Step 9: a web slice test (15 min)

Goal: test the HTTP contract without starting a server or a database.

Hints. Use `@WebMvcTest(TaskController.class)` (package `org.springframework.boot.webmvc.test.autoconfigure`), inject `MockMvcTester` and replace the service with `@MockitoBean`. A `Task` built in the test has no id, so set one with `ReflectionTestUtils.setField(task, "id", 1L)`. Write three tests: a POST that returns 201 with a `Location` header, a GET that returns 404 with the right `detail`, and a POST with a blank title that returns 400. `assertThat(mvc.post()...)` gives you `hasStatus`, `hasHeader` and `bodyJson().extractingPath("$.title")`.

Compare with `TaskControllerTest.java`.

### Step 10: smoke test and health (5 min)

Goal: one test that starts the whole application, and a health endpoint.

Hints. Initializr already generated a `@SpringBootTest` with an empty `contextLoads` test. It fails if any bean cannot be created or any property cannot be bound, which catches a lot. Keep it but do not write many of these, since each one starts the full context. Check `curl localhost:8080/actuator/health`. Only `health` is exposed over HTTP by default, and `management.endpoints.web.exposure.include` controls the list.

Compare with `TasksApplicationTests.java` and `application.properties`.

## Going further

Each of these is a good follow-up of 30 to 60 minutes:

- Replace H2 with PostgreSQL and add Flyway migrations (`spring-boot-starter-flyway` plus `org.flywaydb:flyway-database-postgresql`), with Testcontainers in the tests.
- Add paging to the list endpoint with `Pageable` and `Page<Task>`.
- Secure the API with `spring-boot-starter-security` and HTTP Basic, then write a test with `@WithMockUser`.
- Call another API with `RestClient` (`spring-boot-starter-restclient`).
- Turn on virtual threads with `spring.threads.virtual.enabled=true` and look at the thread names in a log line.
