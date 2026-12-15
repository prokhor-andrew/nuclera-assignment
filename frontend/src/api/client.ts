import createClient from 'openapi-fetch';
import type { paths } from './schema';

/**
 * Typed HTTP client: paths, parameters and response bodies all come from the
 * backend's OpenAPI spec (`npm run gen:api` regenerates `schema.ts`).
 */
export const api = createClient<paths>({
  baseUrl: window.location.origin,
  // Look up `fetch` on every call rather than once at startup, so test mocks
  // (MSW) that replace it later still see the requests.
  fetch: (request) => globalThis.fetch(request),
});

/** A non-2xx response, with the problem body the backend sent. */
export class ApiError<Body = unknown> extends Error {
  readonly status: number;
  readonly body: Body;

  constructor(status: number, body: Body) {
    super(`Request failed with status ${String(status)}`);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}
