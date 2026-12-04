# Technical Design Document --- Candidate Management System

## 1. Purpose and scope

This document describes the current design of the Candidate Management
System. It covers architecture, frontend and backend components, data
model, API endpoints, validation, testing, and known limitations. It
reflects the implementation details currently established for the
assignment; details not confirmed in the source code are identified as
items to verify.

### Goals

-   Persist candidate profiles.
-   Support candidate create, retrieve, update, and delete operations.
-   Support keyword search, location/status filtering, and pagination.
-   Provide a recruitment dashboard.
-   Validate input and return useful API errors.
-   Keep presentation, business logic, and persistence responsibilities
    separated.
-   Provide automated backend tests.

### Out of scope currently

Authentication, role-based authorization, multi-tenancy, resume file
upload/parsing, notifications, and production deployment infrastructure.

## 2. Architecture

``` text
Recruiter / User
      |
      v
Angular 22 application
  Dashboard / Candidate List / Form / Details
  CandidateService (HttpClient)
      |
      | HTTP + JSON
      v
Spring Boot REST API
  CandidateController
  CandidateService / CandidateServiceImpl
  DTOs and validation
  GlobalExceptionHandler
      |
      v
Spring Data JPA repositories
      |
      v
PostgreSQL
```

  -----------------------------------------------------------------------
  Layer                   Technology              Responsibility
  ----------------------- ----------------------- -----------------------
  UI                      Angular 22, TypeScript  Screens, routing,
                                                  forms, client-side
                                                  validation

  HTTP                    Angular HttpClient      Calls backend REST APIs

  API/application         Java 21, Spring Boot    Request handling and
                          4.2.0                   application logic

  Persistence             Spring Data JPA,        ORM and repository
                          Hibernate               access

  Database                PostgreSQL (version not pinned in the project configuration)           Persistent data

  API documentation       springdoc OpenAPI       Swagger UI

  Tests/coverage          JUnit, Mockito, JaCoCo  Automated verification
                                                  and coverage
  -----------------------------------------------------------------------

## 3. Frontend design

The Angular app separates screens, models, and HTTP communication.

-   `Dashboard`: displays total candidates, status counts, pipeline
    summary, and recent candidates.
-   `CandidateList`: displays candidates and supports keyword search,
    location/status filters, pagination, and delete confirmation.
-   `CandidateForm`: shared create/edit form using Reactive Forms.
-   `CandidateDetails`: loads and displays one candidate and provides
    edit navigation.
-   `CandidateService`: centralizes backend HTTP calls.
-   `Candidate` model: defines the TypeScript candidate data shape.

### Routes

  Route                    Component            Purpose
  ------------------------ -------------------- -----------------------
  `/dashboard`             `Dashboard`          Dashboard
  `/candidates`            `CandidateList`      Candidate listing
  `/candidates/add`        `CandidateForm`      Create
  `/candidates/edit/:id`   `CandidateForm`      Edit
  `/candidates/view/:id`   `CandidateDetails`   Details
  `/`                      Redirect             Redirect to dashboard

The form loads existing data when an ID is present in the route. The
frontend validates user input for usability, but backend validation
remains authoritative.

### Search and pagination behavior

The candidate list consumes paginated responses with fields such as
`content`, `totalElements`, `totalPages`, and `number`. Page numbering
is zero-based. Current frontend behavior prioritizes keyword search;
when no keyword is entered, location/status filters are used; otherwise
the normal paginated endpoint is called. Search and filters are not
currently combined in one request.

## 4. Backend design

The backend follows a layered structure.

-   **Controller:** `CandidateController` exposes REST endpoints,
    receives requests, and delegates to the service.
-   **DTO:** `CandidateRequest` and `CandidateResponse` separate API
    input/output from persistence entities.
-   **Service:** `CandidateService` and `CandidateServiceImpl` contain
    application operations and coordinate repository access.
-   **Repository:** `CandidateRepository` and `SkillRepository` provide
    Spring Data JPA persistence access.
-   **Entity:** `Candidate` and `Skill` represent persisted domain data.
-   **Enum:** `CandidateStatus` defines recruitment states.
-   **Exception handling:** `ResourceNotFoundException`,
    `DuplicateResourceException`, and `GlobalExceptionHandler`
    centralize expected error handling.
-   **Logging:** application/service and exception-handling code use
    logging. Logs should not contain credentials or unnecessary
    candidate personal data.

## 5. Data model

Candidate attributes include:

  Attribute                  Description
  -------------------------- -------------------------------------------
  `id`                       Candidate identifier
  `firstName`, `lastName`    Candidate name
  `email`, `mobileNumber`    Contact information
  `dateOfBirth`              Date of birth; optional in frontend model
  `location`                 Candidate location
  `totalExperience`          Total experience as a decimal
  `currentCompany`           Current employer; optional
  `currentDesignation`       Current designation; optional
  `noticePeriod`             Notice period in days
  `highestQualification`     Highest qualification
  `skills`                   Collection of candidate skills
  `status`                   Recruitment status
  `resumeUrl`                Resume link; optional
  `recruiterNotes`           Recruiter notes; optional
  `createdAt`, `updatedAt`   Audit timestamps

Status values: `APPLIED`, `SCREENING`, `SHORTLISTED`, `INTERVIEW`,
`SELECTED`, `REJECTED`.

The backend has separate Candidate and Skill entities, while the
API/frontend represent skills as a collection of strings. Verify the
actual JPA relationship annotations, cascade rules, uniqueness
constraints, and generated schema before documenting exact cardinality
or database constraints.

## 6. API design

Local base URL: `http://localhost:8080/candidate/controller`

  ------------------------------------------------------------------------------
  Method                  Path                           Description
  ----------------------- ------------------------------ -----------------------
  POST                    `/createCandidate`             Create candidate

  GET                     `/getAllCandidates`            Retrieve all candidates

  GET                     `/getCandidateById/{id}`       Retrieve by ID

  PUT                     `/updateCandidate/{id}`        Update candidate

  DELETE                  `/deleteCandidate/{id}`        Delete candidate

  GET                     `/searchCandidates`            Search; accepts
                                                         keyword, page, size

  GET                     `/filterCandidates`            Filter; accepts
                                                         location, status, page,
                                                         size

  GET                     `/getAllCandidatesPaginated`   Paginated listing
  ------------------------------------------------------------------------------

The frontend expects Spring Page-style pagination fields including
`content`, `totalElements`, `totalPages`, and `number`. Confirm the
exact response contract against the controller before changing it.

The candidate controller currently permits CORS from
`http://localhost:4200` for local development. Production CORS should be
restricted to deployed frontend origins.

## 7. Validation and error handling

Frontend validation provides immediate feedback. Backend validation
protects the API regardless of the client used. Keep rules consistent
across both layers and add tests when validation rules change.

The global exception handler centralizes API error responses.
Client-facing errors should be useful but must not expose stack traces,
internal SQL details, or sensitive implementation information.

## 8. Testing

Automated test classes in the submitted source:

-   `CandidateServiceImplTest` (18 test methods)
-   `CandidateRepositoryTest` (5 test methods; requires a running PostgreSQL database)
-   `CandidateControllerTest` (10 test methods)
-   `CandidateManagementApplicationTests` (Spring application-context test)

The Angular source also contains component test specs for the app shell,
candidate details, dashboard, candidate form, and candidate list.

The AI usage notes refer to a previously reviewed JaCoCo report showing
approximately 85% line coverage and 57% branch coverage. These are
historical measurements, not a guarantee for this prepared source tree.
Re-run tests and coverage before submission. Consider adding branch tests for validation failures,
missing records, duplicate conditions, and other error paths.

Suggested end-to-end checks: create, list, get by ID, update, search,
filter, paginate, delete, dashboard counts, and invalid-input handling.

## 9. Performance and scalability

The current implementation is suitable for a small assignment dataset.
Potential future improvements:

-   Ensure list operations use database-side pagination.
-   Add indexes based on observed query plans and filtering patterns.
-   Add a backend dashboard aggregation endpoint instead of downloading
    all candidates for frontend calculations.
-   Support combined keyword/location/status filters in one backend
    query.
-   Review fetch strategies and N+1 query risks for candidate/skill
    relationships.
-   Measure query and connection-pool behavior before tuning or adding
    caching.

## 10. Security and privacy

Authentication and authorization are not currently implemented. Before
production use, add authentication, authorization, HTTPS, secrets
management, restricted CORS, secure error responses, and appropriate
access/retention controls for candidate personal data. Avoid logging
passwords, tokens, or unnecessary personal information.

## 11. Known limitations and future work

  ------------------------------------------------------------------------------
  Area                           Current state           Future improvement
  ------------------------------ ----------------------- -----------------------
  Authentication/authorization   Not implemented         Add appropriate
                                                         identity and access
                                                         controls

  Dashboard                      Frontend calculates     Backend aggregate
                                 statistics              endpoint

  Combined filters               Keyword search takes    Combined search/filter
                                 priority                API

  Resume                         URL field               Secure file
                                                         upload/storage if
                                                         required

  Deployment                     Local development setup Deployment
                                                         configuration and CI/CD

  Monitoring                     Application logging     Health and metrics
                                                         monitoring
  ------------------------------------------------------------------------------

## 12. Summary

Angular handles presentation, routing, and user input. Spring Boot
exposes REST APIs and coordinates application behavior. Spring Data JPA
manages persistence to PostgreSQL. The current priority is a complete
candidate-management workflow; production security, deployment, and
large-scale optimization remain future work.
