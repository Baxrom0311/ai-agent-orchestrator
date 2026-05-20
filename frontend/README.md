# Kitobxon Admin Panel

Web admin panel for the Kitobxon book platform. Built with React 18, Vite,
TypeScript, Tailwind CSS, and React Query.

## Prerequisites

- Node.js 18+ (tested with Node 25)
- A running Kitobxon backend on `http://localhost:8000`

## Setup

```bash
cd frontend
npm install
```

## Development

```bash
npm run dev
```

The dev server listens on `http://localhost:3000` and proxies `/api/*` to
`http://localhost:8000` so the browser never sees CORS during local work.
The proxy target lives in `vite.config.ts`.

To open the panel, browse to `http://localhost:3000` and log in with an admin
account that exists in the backend (use the FastAPI register endpoint or seed
the database).

## Production build

```bash
npm run build
```

The build runs `tsc` for type-checking then `vite build`, emitting static
assets in `frontend/dist/`. Serve `dist/` with any static host (nginx,
CloudFront, GitHub Pages, etc.) and reverse-proxy `/api` to the backend.

To preview the production build locally:

```bash
npm run preview
```

## Tests

```bash
npm test            # run once (CI mode)
npm run test:watch  # interactive watcher
```

The test suite uses Vitest + React Testing Library and pins the auth boundary:

- `src/__tests__/login.test.tsx` — login form renders, persists tokens, and
  surfaces a localized error on bad credentials.
- `src/__tests__/client.test.ts` — axios interceptors add the bearer token,
  refresh-on-401 coalesces concurrent calls, refresh failure clears tokens,
  and `withoutAuthRefresh()` opts out of the refresh path.
- `src/__tests__/errors.test.ts` — backend `detail` strings, FastAPI 422
  validation arrays, and known status codes are mapped to a normalized
  `ApiError` shape.

The test setup installs an in-memory `Storage` shim because Node 22+ ships an
experimental `localStorage` global that, without `--localstorage-file`, shadows
jsdom's storage with an empty `{}`.

## Auth model

- JWT access + refresh tokens are stored in `localStorage` under
  `kitobxon_token` and `kitobxon_refresh`.
- The axios client (`src/api/client.ts`) attaches `Authorization: Bearer …`
  to every request, transparently retries once on 401 by hitting
  `/auth/refresh`, and redirects to `/login` if the refresh itself fails.
- `useAuth` (`src/hooks/useAuth.ts`) drives `<PrivateRoute>`. Non-admin users
  are blocked at the route level — only `is_admin = true` accounts can enter
  the panel.

## Backend deviations (intentional)

The brief lists full CRUD for two areas the live backend does not yet expose.
We render explanatory placeholders rather than fake the missing endpoints:

- **Categories** (`/categories`) — create + list only. The backend does not
  expose `PUT`/`DELETE` on categories, so the page surfaces the same
  limitation in the UI copy.
- **Users** (`/users`) — read-only. The backend does not expose an admin
  user-listing endpoint; the page shows the current admin's profile from
  `/auth/me`.

When the backend grows those endpoints, the placeholders in
`src/pages/Categories.tsx` and `src/pages/Users.tsx` are the only files to
update.

## Project layout

```
frontend/
  src/
    api/           # axios client + endpoint wrappers
    components/    # Layout, Modal, TagInput, FileUpload-style widgets
    hooks/         # useAuth, useDebouncedValue
    pages/         # Login, Dashboard, Books, BookForm, Categories, Users
    test/          # Vitest setup (storage shim, jest-dom)
    types/         # shared TS types
    utils/         # token helpers
  vite.config.ts
  vitest.config.ts
  tailwind.config.js
  tsconfig.json
```
