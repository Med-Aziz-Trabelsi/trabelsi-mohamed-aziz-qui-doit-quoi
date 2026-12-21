---
name: fullstack-angular-springboot
description: Develop, fix and test features in a full-stack project with an Angular front end, a Spring Boot REST API (Swagger, JWT), PostgreSQL and Docker Compose. Use when adding or changing endpoints, entities, Angular components or services, email sending, authentication, Docker configuration, or when debugging build and runtime errors in this stack.
---

# Skill: Angular + Spring Boot + PostgreSQL + Docker

Follow this skill for every task in this repository. If a rule here conflicts with what the existing code already does, **keep the existing code's style** and tell me about the conflict instead of refactoring.

## 1. Working method (always)

1. **Read before writing.** Open `README.md`, `PROJECT_BRIEF.md` (if present), `docker-compose.yml`, and the files related to the task. Do not guess file names or package names.
2. **Plan in 3 to 6 lines** before editing: what changes, in which files, how I will test it.
3. **One feature per task, small diffs.** No unrelated refactoring, no renaming, no formatting of untouched files, no new dependency unless needed (explain why if you add one).
4. **Verify your own work.** Run the build and tests (see section 7). Do not say "done" if they were not run; say what was and was not verified.
5. **If a requirement is ambiguous, make the simplest reasonable assumption**, state it in one line, and continue. Ask me only when a wrong guess would be costly.
6. **Final answer format:** files changed, what was tested, what I must do manually (if anything), known limits.

## 2. Language and style

- Code identifiers: follow the existing convention in the repo (do not mix French and English inside the same layer).
- Comments, README, commit messages, UI texts: **French**.
- Commit messages: short and clear, e.g. `feat: ajout de l'envoi d'email d'invitation`, `fix: correction du CORS`. Types: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`.

## 3. Secrets and security (strict, highest priority)

- **Never** write real secrets in code, `docker-compose.yml`, `Dockerfile`, README, tests or logs. Use environment variables loaded from `.env`.
- `.env` must be in `.gitignore`. Keep a committed `.env.example` with fake values and keep it in sync when adding a variable.
- Never ask me to paste passwords, tokens or API keys in the chat, and never print the content of `.env` in your answers.
- If a secret may have been committed, stop and tell me to revoke/rotate it.
- Validate all inputs on the backend (`@Valid`, Bean Validation). Never trust the front end.
- Never expose entities with sensitive fields (password hash, tokens). Use DTOs.
- Passwords: hashed (BCrypt). JWT secret from environment, never hardcoded.
- CORS: allow only the Angular origin (`http://localhost:4200` in dev), not `*`.
- Do not add endpoints that allow unauthenticated bulk actions (for example sending emails to any address).

## 4. Backend: Spring Boot

**Structure** (adapt to existing packages): `controller` -> `service` -> `repository`, with `dto`, `entity`/`model`, `mapper`, `exception`, `config`, `security`.

- Controllers are thin: validation, call a service, return a DTO. Business logic lives in services.
- Use `@RestControllerAdvice` for errors. Return consistent JSON errors (`status`, `message`, optional `details`). Correct HTTP codes: 200, 201, 204, 400, 401, 403, 404, 409, 500.
- Constructor injection (no `@Autowired` on fields).
- Document every endpoint for **Swagger UI** (springdoc): `@Tag`, `@Operation`, `@ApiResponse`, and DTO `@Schema` where useful.
- Database changes: use the project's existing migration approach (Flyway/Liquibase if present). If the project uses `ddl-auto`, do not switch strategy silently. Never drop or reset data without asking.
- Configuration through `application.properties`/`application.yml` using `${ENV_VAR}` placeholders. Docker hostnames (for example `db`) are for containers, `localhost` is for running outside Docker.
- Email (Gmail SMTP): `spring-boot-starter-mail`, host `smtp.gmail.com`, port `587`, STARTTLS required, authentication with a Gmail **App Password** from `.env`, sender equal to the authenticated account, timeouts configured, errors wrapped in a custom exception, never called from the browser. For dev without a real account, a Mailpit container (`1025`, UI on `8025`) is acceptable.
- Logging: use SLF4J, no `System.out`, never log secrets or full request bodies containing credentials.

## 5. Frontend: Angular

- Keep the project's existing Angular style (standalone components or NgModules, whichever is already used). Do not migrate.
- Structure: `core` (services, interceptors, guards), `shared` (reusable components), `features/<name>` (pages and components).
- **HTTP only through services** using `HttpClient`. API base URL comes from `environment` files, never hardcoded in components.
- Use an **HTTP interceptor** for the JWT header and for global error handling, and **guards** for protected routes.
- Forms: reactive forms with validators and clear error messages. Show loading and error states.
- Strong typing: create interfaces/models matching the backend DTOs. Avoid `any`.
- RxJS: unsubscribe correctly (`async` pipe, `takeUntilDestroyed`, or equivalent). No nested subscribes.
- No secrets, SMTP settings or third-party mail libraries in the Angular code.
- Accessibility and responsive basics: labels on inputs, readable layout on mobile.

## 6. Docker and environment

- The whole project must start with `docker compose up --build` from a clean clone plus a copied `.env`.
- Pass configuration with `env_file: .env` or `environment:` using `${VAR}`. Never hardcode values.
- Containers talk to each other by service name (`db`, `backend`), the browser talks to published ports.
- `.env` is read when containers start: after changing it, recreate containers (`docker compose down` then `up --build`).
- Add `healthcheck` and `depends_on` conditions for the database when missing, but only if asked or if startup order causes a bug.
- Keep images small and Dockerfiles simple (multi-stage builds for Angular and Spring Boot are fine).

## 7. Testing and verification

Run what applies to the change, and report the result:

- Backend: `./mvnw test` (or `./gradlew test`), then a build (`./mvnw -DskipTests package`).
- Frontend: `npm test -- --watch=false` if tests exist, then `npm run build`.
- Docker: `docker compose config` to validate, then `docker compose up --build` when the change touches containers.
- Backend tests: unit tests for services (Mockito), `@WebMvcTest` for controllers, never call real external services (Gmail, etc.) in automated tests.
- Manual check: tell me the exact URL and steps to verify (Swagger UI, Angular page, Mailpit inbox).

## 8. Debugging playbook

When something fails, **read the actual error first**, then check in this order:

1. Environment variables empty or not reloaded (Docker not recreated).
2. Wrong host: `localhost` inside a container instead of the service name.
3. Port already in use or wrong published port.
4. CORS or missing/expired JWT (browser console, network tab).
5. Database connection or credentials mismatch (`POSTGRES_*` vs `SPRING_DATASOURCE_*`).
6. SMTP: `535` = wrong App Password or 2-Step Verification not enabled; timeout = port 587 blocked, try 465 with SSL.
7. Version mismatch (Java, Node, Angular CLI).

Fix the root cause. Do not hide errors with empty `catch` blocks or by disabling security.

## 9. Git hygiene

- Work on the current branch unless told otherwise. Never force-push, rewrite history, or delete branches.
- Before suggesting a commit, check `git status` for files that must not be committed (`.env`, `node_modules`, `target`, `dist`, IDE files).
- Keep commits small and focused, one logical change each.

## 10. Quota-friendly behavior

- Prefer targeted edits over rewriting whole files.
- Do not re-explain this skill or restate the whole project in answers.
- If a task is too large, propose a split into ordered steps and do only the first one.

## 11. Definition of done

- [ ] The feature works end to end (Angular -> API -> database/email)
- [ ] No secret in the repository, `.env.example` updated
- [ ] Endpoints visible and usable in Swagger UI
- [ ] Build and tests pass, or the reason they were not run is stated
- [ ] `docker compose up --build` still works
- [ ] README (French) updated if setup or usage changed
