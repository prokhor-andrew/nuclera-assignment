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
