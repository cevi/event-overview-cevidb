# Event Overview

Visit [Frontend](https://events.cevi.tools/) or [Backend](https://events-api.cevi.tools/).

Allows the user to search and filter events and courses from the cevi.db. The data is loaded at startup and refreshed once per day.

![Systemcontext](docs/systemcontext.png)

## External Integration

Supports external integration as an iframe. To hide the header and footer the parameter iframe can be set to true, e. g. https://events.cevi.tools?iframe=true

The active filters are reflected in the URL automatically, so filtered views can be shared as links.

## Prepare

Prerequisites
  * JDK 25
  * Angular 22 see [Version compatibility](https://angular.dev/reference/versions) for the required Node.js version
  * Cevi.DB API Token with Scope `Anlässe dieser Ebene`.

Put the token in a file and configure the file path in the environment variable APPLICATION_HITOBITO_API_TOKEN_FILE
```
APPLICATION_HITOBITO_API_TOKEN_FILE=/path_to_the_file_containing_the_token
```

## Build and run the backend

```
cd backend
./mvnw spring-boot:run
```

The backend is accessible under port 8080. e. g. http://localhost:8080/events. You can view an OpenApi specification under http://localhost:8080/swagger-ui/index.html

## Build and run the frontend

```
cd frontend
npm ci
npm run start:int # using the int backend
```

## Smoke tests against production

A small Playwright suite checks that the application on https://events.cevi.tools is up and offers its main features: browsing the events, filtering, popular filters and switching the language. It deliberately doesn't aim for full coverage. Details and edge cases are covered by the unit tests and by the e2e tests against fake data (`tooling/docker.sh frontend:e2e`), which run on every push.

The suite runs [weekly on GitHub](.github/workflows/e2e_production.yml) and can also be started there manually. To run it locally, only Docker is required:

```
tooling/docker.sh frontend:e2eProd
```

The tests are located in `frontend/e2e-prod`. As the production data changes daily, they must not rely on specific events or totals.
