# Candidate Management System

A full-stack recruitment application for managing candidate profiles. The application provides candidate CRUD operations, candidate details, keyword search, location/status filtering, pagination, and a recruitment dashboard.

## Technology stack

- **Backend:** Java 21, Spring Boot 4.2.0, Maven, Spring Web MVC, Spring Data JPA / Hibernate, Jakarta Validation
- **Database:** PostgreSQL
- **API documentation:** springdoc OpenAPI / Swagger UI
- **Frontend:** Angular 22.3, TypeScript, Angular Router, Reactive Forms, HttpClient
- **Testing:** JUnit 5, Mockito, Spring MVC test support, JaCoCo; Angular component specs with the Angular unit-test builder

## Repository structure

```text
candidate-management/
├── backend/
│   ├── src/main/java/com/talentiq/candidate/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   ├── src/main/resources/application.properties
│   ├── src/test/java/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
├── frontend/
│   ├── src/app/
│   │   ├── components/
│   │   ├── models/
│   │   ├── services/
│   │   ├── app.config.ts
│   │   └── app.routes.ts
│   ├── package.json
│   └── package-lock.json
├── TECHNICAL_DESIGN.md
├── AI_USAGE.md
└── README.md
```

## Prerequisites

- JDK 21
- PostgreSQL installed and running
- Node.js and npm compatible with Angular 22
- Git

Check the installed tools:

```bash
java -version
node --version
npm --version
```

## Database configuration

1. Create a PostgreSQL database:

```sql
CREATE DATABASE candidate_management;
```

2. Set the following environment variables before starting the backend. Do not commit real credentials.

**macOS / Linux (bash):**

```bash
export DB_URL="jdbc:postgresql://localhost:5432/candidate_management"
export DB_USERNAME="your_postgres_username"
export DB_PASSWORD="your_postgres_password"
```

**Windows PowerShell:**

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/candidate_management"
$env:DB_USERNAME = "your_postgres_username"
$env:DB_PASSWORD = "your_postgres_password"
```

The backend reads these values from `backend/src/main/resources/application.properties`. `DB_URL` defaults to the local database URL shown above if it is not set; username and password must be supplied.

The current JPA setting uses `spring.jpa.hibernate.ddl-auto=update` for local development. For production, use a controlled database migration strategy and review schema changes before deployment.

## Run the backend

Open a terminal in the repository root.

**Windows:**

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
cd backend
./mvnw spring-boot:run
```

The Maven Wrapper may download the configured Maven distribution on first use.

Backend base URL: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Run the frontend

Open a second terminal in the repository root:

```bash
cd frontend
npm install
npm start
```

Frontend URL: `http://localhost:4200`

The frontend currently calls the backend at `http://localhost:8080/candidate/controller`. The backend CORS configuration allows the Angular development origin `http://localhost:4200`.

## Automated tests

### Backend tests

The backend includes service, controller, repository, and application-context tests.

Run all backend tests:

**Windows:**

```powershell
cd backend
.\mvnw.cmd test
```

**macOS / Linux:**

```bash
cd backend
./mvnw test
```

`CandidateRepositoryTest` and the application-context test load the Spring application context and connect to the configured PostgreSQL database. Ensure PostgreSQL is running and the database environment variables are set before running the full suite.

Generate the JaCoCo report:

```bash
# Windows
.\mvnw.cmd verify

# macOS / Linux
./mvnw verify
```

The report is normally generated at `backend/target/site/jacoco/index.html`. The Maven build is configured with an 80% minimum line-coverage check during the JaCoCo check execution; run `verify` to evaluate the configured quality gate.

### Frontend tests

From the `frontend` directory:

```bash
npm install
npm test
```

The Angular project includes test specs for the app shell, candidate details, dashboard, candidate form, and candidate list. Use the test runner output to confirm the result in your environment.

## Main functionality

- Create, view, update, and delete candidate profiles
- View candidate details
- Search candidates by keyword
- Filter candidates by location and recruitment status
- Paginate candidate results and select page size
- View dashboard totals, status counts, pipeline summary, and recent candidates
- Validate form input and display API errors

Recruitment statuses: `APPLIED`, `SCREENING`, `SHORTLISTED`, `INTERVIEW`, `SELECTED`, and `REJECTED`.

## API overview

Base path: `/candidate/controller`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/createCandidate` | Create a candidate |
| GET | `/getAllCandidates` | Retrieve all candidates |
| GET | `/getCandidateById/{id}` | Retrieve a candidate by ID |
| PUT | `/updateCandidate/{id}` | Update a candidate |
| DELETE | `/deleteCandidate/{id}` | Delete a candidate |
| GET | `/searchCandidates` | Search candidates with pagination |
| GET | `/filterCandidates` | Filter candidates with pagination |
| GET | `/getAllCandidatesPaginated` | Retrieve a paginated candidate list |

See Swagger UI for request/response schemas and query parameters.

## Scope and known limitations

- Authentication and role-based authorization are not implemented.
- Dashboard statistics are currently calculated in the frontend.
- Keyword search takes priority over location/status filters; combined search and filtering is not currently supported in one request.
- Resume information is stored as a URL; resume file upload is not implemented.
- CORS and database settings are intended for local development, not production.

Before production use, add authentication and authorization, HTTPS, managed secrets, restricted CORS, appropriate access controls, and privacy/retention safeguards for candidate personal data.

## Publish with Git and GitHub

Create an empty repository on GitHub, then run these commands from the project root (replace the URL with your repository URL):

```bash
git init
git add .
git status
git commit -m "Initial candidate management system submission"
git branch -M main
git remote add origin https://github.com/<your-username>/<repository-name>.git
git push -u origin main
```

Review `git status` before committing. The root `.gitignore` excludes build output, dependency folders, IDE files, and local environment files. Do not commit database credentials or candidate personal data.

## Verification note

The source archive contains the automated tests described above. They were not executed during this packaging pass because the Maven Wrapper could not download its Maven distribution in the execution environment. Run the commands in the **Automated tests** section locally before submission and review the resulting test and coverage reports.

## Additional documentation

- [Technical design](TECHNICAL_DESIGN.md)
- [AI usage disclosure](AI_USAGE.md)
