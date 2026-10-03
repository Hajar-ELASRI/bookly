# Bookly

Bookly is a social reading and book-discovery platform. It is being built incrementally as a learning-focused portfolio project with Spring Boot and Angular.

## Current milestone

Milestone 10 prepares Bookly for a production deployment. The production container builds Angular, packages it inside Spring Boot, and serves the UI and API from one origin.

- `POST /api/auth/register` creates an account.
- `POST /api/auth/login` verifies credentials and starts an HTTP session.
- `GET /api/auth/me` returns the signed-in user's safe account details.
- `POST /api/auth/logout` ends the session.
- `GET /api/books` lists the public catalogue. `POST /api/books` requires sign-in and automatically saves the new book to its creator's shelf.
- `GET /api/me/books` lists only the signed-in reader's saved books. `POST /api/me/books/{bookId}` saves an existing catalogue book; `DELETE /api/me/books/{bookId}` removes it from that reader's shelf without deleting the catalogue book.
- `GET /api/me/notes` lists the signed-in reader's notes. `POST /api/me/notes` adds a note for a book currently on that reader's shelf. Removing a book from the shelf does not delete its notes.
- `GET /api/discovery/books?q=...` searches real works through Open Library. `POST /api/me/books/import` accepts an Open Library work ID, verifies its metadata server-side, adds it to the shared catalogue if needed, and saves it to the reader's shelf.
- `GET /api/discovery/books/{workKey}` returns a real work description and readable subjects. `PATCH /api/me/books/{bookId}/status` stores `WANT_TO_READ`, `READING`, or `FINISHED` on that reader's shelf entry.

## Structure

```text
Bookly/
├── backend/   # Spring Boot REST API
└── frontend/  # Angular web client
```

## Prerequisites

- Java 21
- Maven 3.9+
- Node.js 24+
- npm 11+
- PostgreSQL 17+

## Configure the database

Bookly expects a local PostgreSQL database named `bookly` and a database user named `bookly`. `.env.example` documents the required variable names; set their real values in the terminal that starts the backend. Never commit or paste the real password.

Configure the same values as environment variables in your IDE or terminal before running the backend:

```powershell
$env:BOOKLY_DB_URL = 'jdbc:postgresql://localhost:5432/bookly'
$env:BOOKLY_DB_USERNAME = 'bookly'
$env:BOOKLY_DB_PASSWORD = 'your-local-password'
```

## Run the backend

```powershell
cd backend
mvn spring-boot:run
```

Then request `http://localhost:8080/api/health`.

## Current API

- `GET /api/health` verifies that the API is running.
- `GET /api/books` lists catalogue books alphabetically by title.
- `POST /api/books` adds a catalogue book and saves it to the creator's shelf.
- `GET /api/me/books` lists the signed-in reader's shelf.
- `POST /api/me/books/{bookId}` saves an existing catalogue book to that shelf.
- `DELETE /api/me/books/{bookId}` removes a book from that shelf, but leaves it in the catalogue.
- `GET /api/me/notes` lists the signed-in reader's journal entries, newest first.
- `POST /api/me/notes` creates a note with a `bookId` and `content` (up to 2,000 characters); the book must currently be on the reader's shelf or the API returns `409 Conflict`.
- `GET /api/discovery/books?q=piranesi` searches Open Library through Bookly's API. The default query browses fiction, and results are cached briefly.
- `POST /api/me/books/import` with `{ "workKey": "OL20893680W" }` imports a verified Open Library work and saves it to the signed-in reader's shelf. Repeating the request reuses the catalogue book.
- `POST /api/auth/register` creates a user account.
- `POST /api/auth/login` signs in and starts a server-side session.
- `GET /api/auth/me` returns the current account; `POST /api/auth/logout` ends its session.
- `GET /api/auth/csrf` sets the `XSRF-TOKEN` cookie. Browser write requests send that cookie's value in the `X-XSRF-TOKEN` header; Angular handles this for relative `/api` calls.

To create a book, send this JSON body to `POST /api/books`:

```json
{
  "title": "The Left Hand of Darkness",
  "author": "Ursula K. Le Guin"
}
```

Invalid requests return `400 Bad Request` with a stable JSON response containing `status`, `error`, and field-specific messages in `fieldErrors`.

To register, send this JSON body to `POST /api/auth/register`:

```json
{
  "email": "reader@example.com",
  "password": "a-long-local-password"
}
```

The API returns `201 Created` with the new user's id, normalized email, and creation time. It returns `409 Conflict` when the email is already registered.

## Run the frontend

```powershell
cd frontend
npm install
npm start
```

The catalogue screen runs at `http://localhost:4200`. Its `/api` requests are proxied to the backend at `http://localhost:8080`. Start the backend first.

The discovery page can be previewed while the API is offline; saved books and adding a book require the backend and local PostgreSQL database.

The Angular development server proxies relative `/api` requests to the backend on port 8080. Use the local URL printed by `npm start`; same-origin requests carry the session and CSRF cookies. Restart `npm start` after changing `frontend/angular.json` or `frontend/proxy.conf.json`.

To try sign-in, open the Bookly page, select **Sign in**, then **Create an account**. Use your own email and a password of at least 12 characters; do not paste the password into a chat. After registration, search for a real book, save it to your shelf, then use **Reading journal** to write a note. Restart the backend after code changes so Flyway can apply new migrations, including `V5__add_open_library_book_metadata.sql`.

Discovery and cover images depend on Open Library being reachable. If it is temporarily unavailable, your saved Bookly catalogue and journal still work. Bookly links each discovery result back to Open Library and displays cover images from its Covers API; it does not download or store those images locally.

## Deploy on Render

Bookly includes a root `Dockerfile` and `render.yaml` Blueprint. The Blueprint creates one Docker web service and one private PostgreSQL 17 database in the Frankfurt region. Angular is served by Spring Boot, so browser sessions, CSRF protection, and `/api` calls remain same-origin in production.

1. Push this repository to GitHub without committing any real `.env` file or credentials.
2. In Render, choose **New → Blueprint** and connect the GitHub repository.
3. Confirm the resources described by `render.yaml` and apply the Blueprint.
4. Wait for `/api/health` to pass, then open the generated `bookly-web.onrender.com` address.

Render injects the database host, port, name, username, and password directly from the managed database. Flyway applies the schema migrations when the web service starts. The committed configuration contains no production password.
