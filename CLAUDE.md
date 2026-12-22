# Project Context

Public overview of all upcoming events and courses of the Cevi. The Angular frontend lists and filters them,
the Spring Boot backend loads them from the Cevi.DB (Hitobito, `db.cevi.ch`). Registration, user accounts and
past events are deliberately out of scope: visitors register in the Cevi.DB through the application link.

## Rules and Constraints

- The Cevi.DB is the only data source and is only ever read. There is no database: the events are kept in memory
  and reloaded at startup and once per day.
- If a reload fails, the previous events stay available. If the load at startup fails, the backend doesn't start.
- Organisations are matched by their name in the Cevi.DB. If one is renamed there, its events silently disappear
  until `application.*.groups.include` is adjusted. This has happened several times.
- Every date of an event is a separate entry, so event ids are not unique. Exception: exactly two dates without an
  end and at most 14 days apart are merged into one entry.
- The API token must only be sent to the configured Cevi.DB instance over HTTPS, also when following pagination
  links, and must never be logged.
- Embedding the overview into Cevi websites (`?iframe=true`) is a feature. Don't block it with `X-Frame-Options`;
  the allowed sites are listed in `frame-ancestors` (nginx) and in the CORS configuration (backend).
- Every visible text needs a German and a French version (`frontend/src/locale`).
- The backend has to get by with about 400 MB heap and 20 Tomcat threads.
- `.properties` files must be pure ASCII, use `\uXXXX` escapes.

## Workflow

- Write tests for all changes and features.
- Check all newly written code for Sonar issues (see Sonar MCP with analyze snippet tool).
- The user is watching. You can ask for help, input or also things like visual verification.

## Commands

All commands run via Docker; no local runtimes required.

**Note on `backend:test` output:** The final `Tests run:` summary belongs to Failsafe (IT-tests only). Surefire unit test results (`*Test.java`) appear earlier in the log — don't confuse the two.

```bash
# Frontend
tooling/docker.sh frontend:devInt       # Dev server against int backend (port 4200)
tooling/docker.sh frontend:devProd      # Dev server against prod backend
tooling/docker.sh frontend:build        # Production build
tooling/docker.sh frontend:lint         # ESLint
tooling/docker.sh frontend:test         # Unit tests headless (Vitest + jsdom)
tooling/docker.sh frontend:e2e          # Playwright tests against local stack with fake data
tooling/docker.sh frontend:e2eProd      # Playwright smoke tests against https://events.cevi.tools
tooling/docker.sh frontend:ng <args>    # Angular CLI (ng update / schematics)
tooling/docker.sh npm <args>            # Arbitrary npm command

# Backend
tooling/docker.sh backend:runInt        # Spring Boot on port 8080 (int token)
tooling/docker.sh backend:runProd       # Spring Boot on port 8080 (prod token)
tooling/docker.sh backend:build         # Build JAR, skip tests
tooling/docker.sh backend:test          # Run all tests
tooling/docker.sh mvn <args>            # Arbitrary Maven command

# Combined
tooling/docker.sh devLocal              # Frontend + backend together (port 4200 + 8080)
```