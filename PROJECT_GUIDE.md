# Store: Project Guide and Learning Map

A living document for learning Java and Spring Boot through this codebase. It covers what the project is, how it is built, the conventions it follows, what is missing, and the path from here to the target profile.

> Target profile: Backend Engineer → Java + Spring Boot → Distributed Systems & Scalability → Cloud + Kubernetes → AI Engineering → Agentic AI

---

## 1. What this project is

A **monolithic e-commerce REST API** (a "store"). Anonymous users build carts, registered users log in with JWT and check out, and orders are stored in MySQL. It follows the *Spring Boot* course by Code With Mosh (hence the `com.codewithmosh` package).

| Item | Value |
|---|---|
| Language / JDK | Java 21 |
| Framework | Spring Boot **4.1.1** (Spring Framework 7, Jakarta EE namespaces) |
| Build | Maven (wrapper: `mvnw` / `mvnw.cmd`) |
| Database | MySQL (`localhost:3306/store`) |
| Schema management | Flyway SQL migrations (currently **disabled**, see §9) |
| Persistence | Spring Data JPA (Hibernate) |
| Security | Spring Security, stateless JWT (jjwt 0.13), BCrypt |
| Mapping | MapStruct 1.7 beta, Lombok |
| Validation | Jakarta Bean Validation, plus one custom `@LowerCase` constraint |
| API docs | springdoc-openapi, Swagger UI at `/swagger-ui/index.html` |
| Tests | Only the default `contextLoads()` test |

---

## 2. File structure

```
store/
├── pom.xml                         # dependencies, annotation processors (Lombok + MapStruct), Flyway plugin
├── mvnw, mvnw.cmd, .mvn/           # Maven wrapper, so there is no global Maven install
├── HELP.md                         # Spring Initializr boilerplate
├── src/main/java/com/codewithmosh/store/
│   ├── StoreApplication.java       # @SpringBootApplication entry point
│   ├── config/                     # Spring configuration beans
│   │   ├── SecurityConfig.java     #   filter chain, auth provider, password encoder
│   │   └── JwtConfig.java          #   binds spring.jwt.* from application.yaml
│   ├── controllers/                # HTTP layer (@RestController)
│   │   ├── AuthController          #   login, refresh, /me, token validate
│   │   ├── UserController          #   register, list, get, update, delete users
│   │   ├── ProductController       #   product CRUD, filter by category
│   │   ├── CartController          #   cart + cart-item operations
│   │   ├── CheckoutController      #   cart → order
│   │   ├── OrderController         #   current user's orders
│   │   ├── AdminController         #   ADMIN-only hello endpoint (role demo)
│   │   ├── HomeController          #   serves static home.html at "/"
│   │   └── GlobalExceptionHandler  #   @ControllerAdvice for validation/bad JSON
│   ├── services/                   # business logic
│   │   ├── AuthService             #   "who is the current user?" from SecurityContext
│   │   ├── CartService             #   cart use cases
│   │   ├── CheckoutService         #   builds an Order from a Cart
│   │   ├── OrderService            #   order reads + ownership check
│   │   ├── UserService             #   implements UserDetailsService (login lookup)
│   │   ├── JwtService              #   generate/parse tokens
│   │   └── Jwt                     #   wrapper around Claims (userId, role, expiry)
│   ├── repositories/               # Spring Data interfaces (no implementations written)
│   ├── entities/                   # JPA entities (DB tables as Java classes)
│   ├── dtos/                       # request/response shapes exposed over HTTP
│   ├── mappers/                    # MapStruct entity ↔ DTO interfaces
│   ├── filters/                    # servlet filters
│   │   ├── JwtAuthenticationFilter #   reads Bearer token, fills SecurityContext
│   │   └── LoggingFilter           #   prints method, URI, status
│   ├── exceptions/                 # custom RuntimeExceptions
│   └── validation/                 # custom @LowerCase annotation + validator
├── src/main/resources/
│   ├── application.yaml            # datasource, JPA, JWT settings
│   ├── db/migration/               # V1..V4 Flyway SQL scripts
│   └── static/home.html            # placeholder landing page
└── src/test/java/.../StoreApplicationTests.java
```

---

## 3. Architecture

### 3.1 Layered (n-tier) architecture

```
 HTTP client (Postman / browser / Swagger)
        │
        ▼
 ┌──────────────────────────────────────────────┐
 │ Servlet filter chain                          │
 │  LoggingFilter → Spring Security chain        │
 │      └ JwtAuthenticationFilter                │
 └──────────────────────┬───────────────────────┘
                        ▼
 Controllers  (HTTP: routes, status codes, validation via @Valid)
                        ▼
 Services     (business rules, orchestration)
                        ▼
 Repositories (Spring Data JPA → SQL)
                        ▼
 Entities  ⇄  MySQL        (schema owned by Flyway scripts)

 Cross-cutting: DTOs + MapStruct mappers (entity ⇄ DTO), exception handlers, validation
```

Rule of thumb: **controllers never touch entities in responses, they return DTOs.** The mapper layer enforces that boundary.

### 3.2 Domain model (entity relationships)

```
User 1───* Address
User 1───1 Profile            (shared primary key via @MapsId)
User *───* Product            (wishlist join table)
User 1───* Order 1───* OrderItem *───1 Product
Category 1───* Product
Cart 1───* CartItem *───1 Product      (Cart id is a UUID, user not linked)
```

- `Cart` uses a **UUID** primary key, so carts are anonymous and the id works as a bearer secret.
- `Order.fromCart(cart, user)` is a **static factory** on the entity, and `OrderItem` snapshots `unitPrice` at purchase time. That is good practice, because later price changes do not rewrite history.
- `Cart` holds the behaviour (`addItem`, `removeFromCart`, `getTotalPrice`), which is a **rich domain model** rather than an anemic one.

### 3.3 Request flow: login → authenticated call

```
POST /api/auth/login {email, password}
  AuthController.login
    → AuthenticationManager.authenticate()           (ProviderManager)
        → DaoAuthenticationProvider
            → UserService.loadUserByUsername(email)  (UserDetailsService, queries DB)
            → BCryptPasswordEncoder.matches(...)
    → JwtService.generateAccessToken / generateRefreshToken
    → refresh token  → HttpOnly + Secure cookie scoped to /api/auth/refresh
    → access token   → JSON body {"token": "..."}

GET /api/orders   Authorization: Bearer <accessToken>
  JwtAuthenticationFilter
    → parse + verify signature (JwtService.parseToken)
    → put Authentication(principal = userId, ROLE_<role>) in SecurityContextHolder
  SecurityFilterChain authorizes (anyRequest().authenticated())
  OrderController → OrderService → AuthService.getCurrentUser() → OrderRepository
```

### 3.4 Request flow: checkout

```
POST /api/checkout {cartId}        (authenticated)
  CheckoutController (@Transactional)
    → CheckoutService.checkout
        cart = CartRepository.getCartWithItems(id)      @EntityGraph avoids N+1
        null → CartNotFoundException ; empty → CartEmptyException
        order = Order.fromCart(cart, currentUser)       status = PENDING
        OrderRepository.save(order)                      cascades PERSIST to items
        CartService.clearCart(cartId)
    → {orderId}
```

---

## 4. REST endpoints

| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/auth/login` | public | email+password → access token (+ refresh cookie) |
| POST | `/api/auth/refresh` | public | refresh cookie → new access token |
| POST | `/api/auth/valid` | public | check a token |
| GET | `/api/auth/me` | JWT | current user |
| POST | `/api/users` | public | register |
| GET | `/api/users?sort=name\|email` | JWT | list users (sorted desc) |
| GET/PUT/DELETE | `/api/users/{id}` | JWT | get, update, delete |
| GET | `/api/products?categoryId=` | JWT | list, optionally by category |
| GET/POST/PUT/DELETE | `/api/products[/{id}]` | JWT | product CRUD |
| POST | `/api/carts` | public | create cart (201 + Location) |
| GET | `/api/carts/{id}` | public | view cart |
| POST | `/api/carts/{id}/items` | public | add product |
| PUT/DELETE | `/api/carts/{id}/items/{productId}` | public | change quantity, remove item |
| DELETE | `/api/carts/{id}/items` | public | clear cart |
| POST | `/api/checkout` | JWT | create order from cart |
| GET | `/api/orders`, `/api/orders/{id}` | JWT | my orders (ownership enforced on single order) |
| GET | `/api/admin/hello` | ROLE_ADMIN | role-based demo |
| GET | `/swagger-ui/**`, `/v3/api-docs/**` | public | API docs |

Auth rules live in `SecurityConfig.securityFilterChain` (`config/SecurityConfig.java`). Order matters: the first matching rule wins.

---

## 5. Database schema (Flyway)

| Migration | Adds |
|---|---|
| `V1__intital_migration.sql` | `users`, `addresses`, `profiles`, `categories`, `products`, `wishlist` + FKs/indexes |
| `V2__cart_migration.sql` | `cart` (UUID as `BINARY(16)`), `cart_item` |
| `V3__add_role_to_users.sql` | `users.role` (default `USER`) |
| `V4__add_order_tables.sql` | `orders`, `order_items` |

Convention: **never edit an applied migration, add a new `V<n>__description.sql`**. Flyway checksums applied scripts and fails if they change.

---

## 6. Standards and conventions already followed

| Practice | Where | Why it matters |
|---|---|---|
| **Constructor injection** via Lombok `@RequiredArgsConstructor` + `final` fields | all controllers/services | immutable deps, easy to test, the Spring-recommended style |
| **DTOs, not entities, over HTTP** | `dtos/`, `mappers/` | stops leaking passwords and internals, decouples API from schema |
| **MapStruct** compile-time mappers | `mappers/` | no reflection, type-safe, fast |
| **Bean Validation** (`@Valid`, `@NotBlank`, `@Email`, `@Size`) | request DTOs | validate at the edge, fail with 400 |
| **Custom constraint** | `validation/LowerCase*` | shows how `@Constraint` + `ConstraintValidator` work |
| **Centralised error mapping** | `GlobalExceptionHandler` (`@ControllerAdvice`) + a few local `@ExceptionHandler`s | consistent error bodies |
| **Proper status codes** | `201 Created` + `Location`, `204`, `404`, `401/403` | REST semantics |
| **Stateless auth + BCrypt** | `SecurityConfig` | scalable, with no server-side session |
| **HttpOnly + Secure refresh cookie, short-lived access token** | `AuthController.login` | limits XSS token theft |
| **Fetch-join / `@EntityGraph`** | `OrderRepository`, `CartRepository`, `ProductRepository` | prevents the N+1 query problem |
| **Schema as code** | Flyway `db/migration` | reproducible DB state |
| **API documentation** | springdoc + `@Tag`/`@Operation` | self-documenting API |
| **Package-by-layer** | top-level packages | simplest structure, fine at this size |

---

## 7. Spring Boot concepts to learn from this code

Work through these roughly in order. Each maps to a place in the repo.

1. **IoC / Dependency Injection / beans**: `@Component`, `@Service`, `@Configuration`, `@Bean` (`SecurityConfig`)
2. **Auto-configuration & starters**: `pom.xml` starters, `@SpringBootApplication`
3. **Externalised config**: `application.yaml`, `@ConfigurationProperties` (`JwtConfig`), env vars (`${JWT_SECRET}`), profiles
4. **Spring MVC**: `@RestController`, `@RequestMapping`, `@PathVariable`, `@RequestBody`, `ResponseEntity`
5. **Validation & error handling**: `@Valid`, `@ControllerAdvice`, `@ExceptionHandler`
6. **JPA / Hibernate**: entities, relationships, `LAZY` vs `EAGER`, cascade, `orphanRemoval`, `mappedBy` (owning side), `@MapsId`, enums, N+1 and `@EntityGraph`
7. **Spring Data**: derived queries (`findByEmail`), `@Query` (JPQL), `@Modifying`, `Sort`
8. **Transactions**: `@Transactional`, and why it normally belongs on the *service* layer
9. **Spring Security**: filter chain, `AuthenticationManager`, `UserDetailsService`, `SecurityContextHolder`, method vs URL authorization
10. **JWT**: claims, signing (HMAC), expiry, access vs refresh tokens
11. **Flyway**: versioned migrations
12. **Testing**: `@SpringBootTest`, slice tests (`@WebMvcTest`, `@DataJpaTest`), Mockito, **Testcontainers**, `spring-security-test`

---

## 8. Roadmap to the target profile

The project is a **monolith**, which is the right starting point. The YouTube playlist (Spring Boot Microservices, Parts 1-13 + the 7-hour course) is the next stage, and its topics map onto this app like this:

### Stage 1: Master the monolith (this repo)
- Finish the gaps in §9, and add a **service layer** for products and users.
- Write real tests (unit with Mockito, `@DataJpaTest`, `@WebMvcTest`, Testcontainers for MySQL).
- Add pagination, `application-dev/prod.yaml` profiles, Actuator, structured logging (replace `System.out`).
- Learn: SQL indexing, transactions and isolation levels, HTTP/REST design.

### Stage 2: Microservices (the playlist)
| Playlist part | Concept | Link to this repo |
|---|---|---|
| 1 Building services | split into independently deployable services | `ProductController` → a product-service |
| 2 Order service | service owns its data | `Order*` → an order-service |
| 3 Inventory service | stock checks across services | new, does not exist here yet |
| 4 OpenFeign + WireMock | service-to-service HTTP calls, contract/stub testing | order → inventory call |
| 5 Spring Cloud Gateway | single entry point, routing | replaces direct access to `/api/**` |
| 6 Keycloak | centralised identity (OAuth2/OIDC) | replaces hand-rolled JWT in `AuthController` |
| 7 OpenAPI | per-service API docs | already have springdoc |
| 8 Aggregate API in gateway | API composition | combine product + inventory |
| 9 Resilience4j | circuit breaker, retry, timeout | protect service-to-service calls |
| 11 Kafka + Schema Registry | async events, eventual consistency | `OrderPlaced` event instead of sync calls |
| 12 Grafana stack | metrics, logs, traces (observability) | Actuator + Micrometer |
| 13 + 7-hr course | Docker → Kubernetes deployment | package + deploy the services |

### Stage 3: Distributed systems & scalability
Caching (Redis), message queues, idempotency, the saga pattern for checkout/payment, CAP/consistency trade-offs, database scaling (replicas, sharding), rate limiting, load testing.

### Stage 4: Cloud + Kubernetes
Docker, Docker Compose, Kubernetes (Deployments, Services, Ingress, ConfigMaps/Secrets, probes), CI/CD, one cloud provider (AWS/GCP/Azure), Terraform basics.

### Stage 5: AI Engineering
LLM APIs, prompt design, embeddings + vector DBs, RAG, evaluation. Spring AI lets you do this in the same Java stack.

### Stage 6: Agentic AI
Tool/function calling, agent loops, MCP (Model Context Protocol), multi-agent orchestration, guardrails, observability for agents. Example: expose this store's APIs as tools an agent can call.

---

## 9. Known gaps and code smells (to fix as learning exercises)

Listed so we can tackle them one at a time during reviews. Each is a good lesson.

**Security (high value to learn)**
1. `Jwt.isExpired()` returns `true` when the token is **not** expired. The name is inverted, and callers compensate with `!jwt.isExpired()` (`JwtAuthenticationFilter`, `AuthController.refresh/validateToken`). It works, but it is a trap for readers. Rename it to `isValid()`.
2. `AuthController.validateToken` calls `parseToken(...)`, which returns `null` for a bad token, then dereferences it. A bad token gives a **NullPointerException → 500** instead of 401.
3. **Authorization gaps**: any logged-in user can `PUT`/`DELETE` *any* user (`/api/users/{id}`) and create/update/delete *any* product. Only `/api/admin/**` is role-protected. Lesson: ownership checks, `hasRole`, `@PreAuthorize`.
4. `/api/carts/**` is fully public. That may be intended (guest carts) but note the UUID is the only secret.
5. `User.toString()` prints the **password hash**, so it can leak into logs.
6. `refresh` does not re-check that the token is a *refresh* token, and the same signing key and claims are used for both.
7. Secrets in plain text: DB `root/root` in `application.yaml` and `pom.xml`. Move them to env vars or a secrets manager.

**Configuration**
8. `spring.flyway.enabled: false` even though migrations exist. Schema is then not managed by the app. Decide on Flyway (with `ddl-auto=validate`) as the single source of truth.
9. `accessTokenExpiration: 3000` is 50 minutes, and 15 minutes or less is typical. `JwtConfig` lives under a non-standard `spring.jwt` prefix (use your own e.g. `app.jwt`).
10. `spring-boot-starter-data-jdbc` and `data-jpa` are both on the classpath. Only JPA is used, so remove JDBC to avoid ambiguity.
11. The Flyway plugin URL has `createDatabaseIfNotExists` (MySQL's property is `createDatabaseIfNotExist`).
12. MapStruct is on a **beta** (`1.7.0.Beta2`).

**Design / consistency**
13. Product and User controllers talk to repositories directly. Cart/Checkout/Order use a service layer. Pick one pattern (service layer everywhere).
14. `@Transactional` is on controller methods (`CartController`, `CheckoutController`). It belongs on services.
15. Exception handling is split between `GlobalExceptionHandler` and per-controller handlers with different body shapes (`Map` vs `ErrorDto`). Unify.
16. `ProductNotFoundException` has no message and is mapped to a misleading "Product not found *in the cart*" message.
17. Order status stays `PENDING` forever. There is no payment or status transition yet.
18. Many `.orElse(null)` + null checks. Prefer `orElseThrow(...)`.
19. `CartProductDto.id` is `Integer` while `Product.id` is `Long`.
20. `Cart.cartItems` is `EAGER` but `CartRepository` also uses an entity graph. Pick one strategy.
21. `ProductRepository` has unused/commented code and a `@Procedure("findProductByPrice")` that has no matching stored procedure in the migrations. `ProfileRepository` is empty.
22. `LoggingFilter` uses `System.out`. Use SLF4J.
23. Typo `intital` in the V1 migration filename. **Do not rename it** after it has been applied, because Flyway would see a different script.
24. `Address.user` / `UserDto` carries no address or profile, so those entities are not yet reachable via the API.
25. Tests: only `contextLoads()`. No unit/integration coverage.

---

## 10. How to run

Prerequisites: JDK 21, MySQL running on `localhost:3306` (user/password in `application.yaml`), and a `JWT_SECRET` environment variable of **at least 32 characters** (required by HS256).

```bash
# Windows PowerShell:  $env:JWT_SECRET = "a-long-random-secret-at-least-32-chars"
./mvnw spring-boot:run
```

Then open `http://localhost:8080/swagger-ui/index.html`.

To create the schema with Flyway: `./mvnw flyway:migrate` (uses the plugin config in `pom.xml`).

---

## 11. How we will work together

- **"Review X"**: I read the file(s) and respond with: what it does, which standard/pattern it follows (or breaks) and why, concrete improvements ranked by importance, and a short exercise.
- Explanations always tie back to the **why** (the standard being followed), not just the how.
- We move through §8 one stage at a time. Do not start Stage 2 until the Stage 1 gaps (§9) are largely fixed.
- Suggested first reviews, in order: `Jwt` + `JwtAuthenticationFilter` (§9 items 1-2), then `SecurityConfig` (items 3-4), then the entities (`Cart`, `Order`, `User`).
