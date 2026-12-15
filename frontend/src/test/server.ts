import { setupServer } from 'msw/node';

/** Fake backend for tests. Each test adds the handlers it needs with `server.use(...)`. */
export const server = setupServer();
