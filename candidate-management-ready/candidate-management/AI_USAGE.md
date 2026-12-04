# AI Usage Documentation --- Candidate Management System

## 1. Purpose

This document records how AI assistance supported development of the
Candidate Management System. It distinguishes AI-assisted guidance from
the developer's responsibility for reviewing, implementing, and
verifying the final work.

## 2. AI assistance used

AI assistance was used as a development aid for:

-   Breaking assignment requirements into manageable implementation
    steps.
-   Discussing the Angular and Spring Boot application structure.
-   Explaining Java, Spring Boot, JPA, REST, Angular, and TypeScript
    concepts.
-   Assisting with candidate CRUD endpoint and frontend workflow design.
-   Troubleshooting project setup, API communication, CORS, routing,
    forms, and loading-state issues.
-   Reviewing validation, exception handling, logging, and testing
    approaches.
-   Preparing README, technical design, and AI usage documentation.

AI was also used conversationally to explain code and suggest
implementation approaches. The actual source code and configuration in
the submitted repository are the authoritative record of implemented
functionality.

## 3. Representative AI-assisted tasks

1.  Plan the structure of a Candidate Management application using
    Spring Boot and Angular.
2.  Implement and understand candidate create, retrieve, update, and
    delete operations.
3.  Connect Angular to Spring Boot REST APIs.
4.  Troubleshoot cross-origin requests between localhost ports 4200 and
    8080.
5.  Implement candidate search, filtering, and pagination.
6.  Explain Angular routing and reuse a reactive form for create/edit
    flows.
7.  Improve validation and centralized API error handling.
8.  Understand and write service, repository, and controller tests.
9.  Draft project setup and technical documentation.

These are summaries of representative tasks, not verbatim transcripts of
every prompt.

## 4. Evaluation and verification

AI suggestions were treated as recommendations and reviewed against
project requirements and the local implementation.

Verification activities included: - Running the Spring Boot backend
locally. - Exercising REST endpoints through Swagger UI and/or
Postman. - Connecting the Angular frontend to the backend. - Manually
checking create, view, edit, delete, search, filter, and pagination
workflows. - Running the backend automated test suite. - Reviewing the
JaCoCo coverage report.

The previously reviewed coverage report showed approximately 85% line
coverage and 57% branch coverage. Refresh these measurements against the
final submitted source code.

## 5. Developer responsibilities

The developer is responsible for: - Understanding the submitted
implementation. - Reviewing and adapting AI-generated suggestions. -
Ensuring the code compiles and runs in the target environment. -
Verifying API behavior and database persistence. - Running automated and
manual tests. - Ensuring documentation matches the final source code. -
Checking security, privacy, and licensing requirements.

AI assistance does not replace code review, testing, or responsibility
for the submitted deliverables.

## 6. Limitations and precautions

-   AI suggestions may contain errors, outdated APIs, or assumptions
    that do not match the project.
-   Generated code must be checked against the actual dependency
    versions and source files.
-   Documentation must be reconciled with the final implementation
    before submission.
-   Do not share production credentials, passwords, access tokens, or
    other secrets with AI tools.
-   Candidate personal data should not be submitted to AI tools unless
    there is a valid, approved reason and appropriate safeguards.
-   AI-generated content and code should be reviewed for correctness,
    maintainability, security, and originality.

## 7. Disclosure

AI tools were used to support planning, learning, troubleshooting,
implementation guidance, testing guidance, and documentation drafting.
The developer reviewed the suggestions and remains responsible for the
final code, configuration, tests, and submitted deliverables.

Update this document if additional AI tools or materially different
AI-assisted activities are used before submission.
