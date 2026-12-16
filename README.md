# Nuclera Assignment

A web application for creating protein screening experiments. An experiment has a name and 20 amino acid sequences, and is only created if the sequences meet the design criteria.

## How to run

With Docker (the only requirement):

```bash
docker build -t nuclera . && docker run --rm -p 8080:8080 nuclera
```

Then open http://localhost:8080.

The build compiles the frontend, runs the backend tests and packages everything into a single Spring Boot app that serves both the UI and the API on port 8080.

API documentation is at http://localhost:8080/swagger-ui.html.

## Features

- **Create an experiment**: a name plus 20 sequences, pasted one per line. "Use accepted example" and "Use rejected example" fill in the two example sets from the exercise.
- **Check design**: validates the sequences without creating anything.
- **Rejection details**: a rejected experiment is not stored. The UI lists every broken rule and marks the offending sequences.
- **View experiments**: newest first, loaded 20 at a time with "Load more" (cursor pagination).
- **View one experiment**: every sequence with its common prefix, middle and common postfix highlighted in the same colors as the exercise.
- **Delete an experiment**, after a confirmation.

## Development

Requirements: Java 27, Node.js 22+ and npm. Maven comes with the project (`./mvnw`).

```bash
# Backend on http://localhost:8080
cd backend
./mvnw spring-boot:run

# Frontend on http://localhost:5173 (calls to /api go to the backend)
cd frontend
npm install
npm run dev
```

Tests and checks:

```bash
cd backend && ./mvnw test
cd frontend && npm test && npm run lint && npm run format:check
```

After changing the API, regenerate the frontend's TypeScript types while the backend is running:

```bash
cd frontend && npm run gen:api
```

## Design criteria

For each experiment, all 20 sequences must have:

1. A common prefix of at least 5 amino acids.
2. A common postfix of at least 5 amino acids.
3. More than 1 and fewer than 10 amino acids (so 2 to 9) between the longest common prefix and the longest common postfix.

The rules live in one place, `backend/.../experiment/domain/SequenceDesign.java`, and are covered by `SequenceDesignTest`, which includes both example sets from the exercise. The frontend only checks that the form can be sent (a name, 20 lines of letters) and leaves the design rules to the backend.

## API

| Method | Path | Result |
|---|---|---|
| `GET` | `/api/experiments?cursor=&limit=` | A page of experiments, newest first, plus `nextCursor` (`null` on the last page). `limit` is 1 to 100, default 20. |
| `GET` | `/api/experiments/{id}` | One experiment with its sequence analysis, or 404. |
| `POST` | `/api/experiments` | 201 with the experiment, 400 for invalid fields, or 422 with every broken rule if the design is rejected. |
| `POST` | `/api/experiments/validate` | The analysis of 20 sequences, without creating anything. |
| `DELETE` | `/api/experiments/{id}` | 204, or 404. |

Errors use the standard problem format (RFC 9457, `application/problem+json`).

## Assumptions

- **Rejected means not stored.** A rejected experiment returns 422 with the reasons and is not saved. Only accepted experiments appear in the list.
- **Valid letters** are the IUPAC one-letter amino acid codes: the 20 standard amino acids (`ACDEFGHIKLMNPQRSTVWY`) plus the ambiguity codes `B`, `Z` and `X`. Other letters (for example `J`, `O`, `U`) are rejected. The list is one constant in `SequenceDesign.java`.
- **Input is normalized**: whitespace is removed and letters are uppercased, so `mkta yia` is read as `MKTAYIA`.
- **Prefix and postfix never overlap.** The postfix is measured only in what is left after the prefix. For example, 20 identical sequences have an empty postfix and a middle of 0, so they are rejected.
- **Sequence lengths**: sequences in one experiment may have different lengths. Each sequence is limited to 1000 amino acids, and names to 100 characters.
- **Experiment names don't have to be unique.**

## Limitations

- Experiments are stored in memory, as the exercise allows: they are shared by all users but lost when the app restarts. Storage is behind `ExperimentRepository`, so a database could replace it without touching the rest.
- No user accounts or access control: anyone can create or delete any experiment.
- The list does not update live; it refreshes when you return to the tab or load it again.

## Project structure

```
backend/                       Spring Boot (Java 27, Maven)
  experiment/domain/           Design rules, no framework code
  experiment/                  Experiment, in-memory repository, service
  experiment/api/              REST controller and request/response records
  web/                         Error handling, OpenAPI config, serving the frontend
frontend/                      React + TypeScript (Vite)
  src/api/                     Typed API client; schema.ts is generated from the OpenAPI spec
  src/experiments/             Pages, queries, form schema, sequence table
Dockerfile                     Builds the frontend and backend, runs the app
```

## Stack

**Frontend:** TypeScript, React, Vite, MUI, React Router, TanStack Query (cursor pagination with `useInfiniteQuery`), React Hook Form + Zod, openapi-typescript + openapi-fetch (API types generated from the backend's spec), ESLint + Prettier, Vitest + React Testing Library + MSW.

**Backend:** Java 27, Spring Boot 4 (Spring Web MVC, Bean Validation), springdoc-openapi, JUnit 5, AssertJ, Mockito, MockMvc.

## AI use

I used Claude Code, an AI coding assistant, for:

- Git commit messages
- Code analysis
- Doc comments
- API references
- This README
