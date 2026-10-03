# Bookly Interview Knowledge

This is a living study guide for the technical decisions and concepts used in Bookly. It is updated at the end of every milestone.

## Milestone 10 — Production packaging and deployment

### Goal and concepts

- Package the Angular client, Spring Boot API, and PostgreSQL configuration for a repeatable production deployment without committing secrets.
- Serve Angular and the API from one web origin. This preserves the relative `/api` contract and avoids adding cross-origin complexity to session cookies and CSRF protection.

### Architecture and decisions

- A multi-stage Docker build uses Node to compile Angular, copies the browser bundle into Spring Boot's static resources, packages the executable JAR with Maven, and runs only the JRE plus the finished JAR in the final image.
- The runtime image uses a non-root `bookly` user. Build tools, source package caches, `node_modules`, and Maven output do not enter the production layer.
- The `prod` Spring profile reads discrete database values from environment variables and constructs the JDBC URL. Render supplies those values from its managed PostgreSQL resource, so no production credential is stored in Git.
- Render's Blueprint keeps the web service and PostgreSQL 17 database in Frankfurt, restricts the database to private-network access, and checks `/api/health` before routing traffic to a new deployment.
- Production cookies are secure, HTTP-only, and same-site. Forwarded headers are honored because TLS terminates at the hosting platform's proxy.

### How to explain this milestone in an interview

> I used a multi-stage image to build Angular and Spring Boot separately, then shipped a small runtime containing only Java and the packaged application. Serving both layers from one origin keeps session and CSRF behavior simple. Infrastructure is described in a Render Blueprint, while database credentials are injected from the managed service instead of committed to source control.

### I should confidently understand

- [ ] Why multi-stage Docker builds reduce production image size and attack surface.
- [ ] Why same-origin hosting simplifies cookie-based authentication and CSRF.
- [ ] Why secrets belong in deployment environment variables rather than Git.
- [ ] How health checks and Flyway migrations participate in a safe deployment.

## Milestone 9D — Brand mark and scalable identity

### Goal and concepts

- Replace the temporary letter tile with a recognisable Bookly mark that works in the header, footer, browser tab, and future mobile surfaces.
- Use a simple visual story: an open book represents reading, the central spark represents discovery, and the circular seal makes the mark stable at small sizes.

### Architecture and decisions

- The final mark is a hand-authored SVG rather than a generated bitmap. Vector geometry stays crisp at every size, has a tiny payload, and can share the application's existing paper, carbon, and yellow palette.
- The header and footer reuse one `/bookly-mark.svg` asset. The browser tab uses a simplified `/favicon.svg`, because very small icons need fewer details than full brand marks.
- Decorative logo images use an empty alternative text because the surrounding home link already has the accessible name `Bookly home`. Repeating the brand name in the image would create noisy screen-reader output.
- Explicit image dimensions reserve layout space before the SVG loads and avoid movement in the sticky header.

### How to explain this milestone in an interview

> I treated the logo as part of the interface system rather than a standalone picture. I converted the selected concept into a lightweight SVG, made a simplified favicon, reused one asset across the application, and kept the linked brand accessible without duplicating its screen-reader label.

### Verification status

- All four Angular tests pass.
- The Angular production build passes.

### I should confidently understand

- [ ] Why SVG is a strong format for interface logos.
- [ ] Why a favicon often needs less detail than the primary brand mark.
- [ ] Why a decorative image inside an already-labelled link should have empty alternative text.

## Milestone 9C — UI/UX system and purposeful motion

### Goal and concepts

- Turn the growing single-page application into one coherent reading experience rather than a sequence of unrelated feature blocks.
- Use visual hierarchy, spacing, contrast, predictable navigation, compact empty states, responsive layouts, and accessible motion as parts of the product architecture—not final decoration.
- Add motion only when it explains change: one orchestrated hero entrance establishes the page, book covers respond like physical objects, controls acknowledge interaction, and dialogs clarify their layer. Readers who request reduced motion receive the same information without animation.

### Architecture and decisions

- A sticky header keeps the primary destinations available during a long page. An `IntersectionObserver` tracks the most visible section so the navigation communicates current location. The observer is disconnected during component destruction and has a no-observer fallback for tests and older environments.
- The redesign deliberately avoids animating every section. The hero carries the single automatic entrance; later motion is triggered by reader actions and uses `transform` and `opacity` instead of layout-changing properties.
- `prefers-reduced-motion: reduce` disables smooth scrolling and compresses animations and transitions. Motion is an enhancement, never required to reveal content or use a control.
- Signed-out journal and add-book states are intentionally compact. Empty-state UI should describe the benefit and offer one next action without preserving space for content that does not yet exist.
- Accessibility improvements include a keyboard skip link, visible focus styles, semantic landmarks, named form controls, autocomplete hints, explicit image dimensions to reduce layout shift, and `aria-current` on the active destination.
- Responsive navigation accounts for its taller wrapped mobile header through breakpoint-specific scroll padding. Discovery is a horizontally browsable curated shelf on both desktop and mobile, while the page itself never gains horizontal overflow.
- The sticky-header offset has one owner: global `scroll-padding-top`. Removing duplicate per-section `scroll-margin-top` prevents anchor links from leaving an unintended band from the previous section above the destination.
- Discovery keeps native touch and trackpad scrolling but also exposes labelled previous/next buttons. The rail itself is keyboard-focusable, has a visible focus ring, and respects reduced-motion preferences when a control scrolls it.
- Guest states communicate value before authentication. The shelf previews saving, progress tracking, and notes; the journal uses a paper-note preview instead of displaying a large empty feature area.
- Repeated utility labels use sentence case, the reading-room eyebrow uses oxblood on paper for stronger contrast, and the footer year is generated from the current date instead of becoming stale content.
- The hero flows directly into discovery without an intermediate separator. A small shift from carbon black to midnight navy creates a new chapter without interrupting the reader's scroll.
- The visual system stays deliberately small but creates clear chapters: carbon black for the cinematic hero, midnight navy for discovery, oxblood for the journal, and electric yellow for actions. Georgia supplies the literary display voice while the interface type stays quiet.

### How to explain this milestone in an interview

> I treated the redesign as a system rather than a collection of CSS effects. I built a night-bookstore identity with a title-first cinematic hero, a midnight discovery floor, a horizontal curated shelf, and distinct reading-room and journal chapters. Navigation stays sticky and context-aware, motion is concentrated in the hero and direct interactions, and reduced-motion preferences preserve the full experience.

### Practice questions

1. Why use `IntersectionObserver` instead of listening to every scroll event?
2. Why should animation favor `transform` and `opacity`?
3. What does `prefers-reduced-motion` protect, and how should a UI respond?
4. How do explicit image dimensions improve perceived performance?
5. Why is a compact, action-oriented empty state better than rendering an empty feature layout?
6. Why should one layout mechanism own the sticky-header anchor offset?
7. Why provide explicit carousel controls when a horizontal rail already supports touch scrolling?

### I should confidently understand

- [ ] How the active-section navigation observer works and is cleaned up.
- [ ] The difference between purposeful feedback and decorative motion.
- [ ] How the layout adapts from a desktop grid to a mobile rail.
- [ ] Why keyboard access, focus visibility, reduced motion, and stable image layout are UI quality requirements.
- [ ] How native scrolling, explicit controls, and a focusable rail support different input methods without duplicating content.
- [ ] Why guest empty states should preview product value as well as present a sign-in action.

### Verification status

- Angular production build passes cleanly. The component style budget reflects that this single root component currently owns the full one-page experience.
- All four Angular tests pass.
- Live desktop verification passed for sticky navigation, active-section feedback, compact guest states, anchor positioning, reading-room contrast, the journal preview, and discovery rail controls.
- Live mobile verification passed at the browser's 416 px effective viewport with correct anchor positioning, responsive guest states, a horizontal book rail, and no page-level horizontal overflow.

Recommended branch: `feature/ui-ux-system`. Recommended commit: `feat: refine Bookly UI and motion system`.

## Milestone 9B — Book details and reading status

### Goal and concepts

- Make each real cover and title open a focused detail view with a large cover, description, publication year, subjects, shelf action, reading status, and notes for that book.
- Learn why a shared `Book` and a reader's `SavedBook` relationship have different responsibilities. Title and author belong to the shared book; `WANT_TO_READ`, `READING`, or `FINISHED` belongs to one reader's shelf relationship.
- Learn the difference between Open Library Works and Editions. Bookly uses a Work ID for the conceptual book and the Works JSON endpoint for description and subjects. Edition-specific data can be added later when ISBNs and publishers matter.

### Architecture and decisions

- `GET /api/discovery/books/{workKey}` combines Bookly's validated search summary with the Open Library Works response. The frontend receives one stable `BookDetails` DTO instead of provider-shaped JSON.
- Descriptions can arrive as either a string or an object containing `value`, so the adapter handles both shapes, limits oversized text, and filters provider taxonomy markers from the displayed subjects.
- Migration V6 adds `reading_status` to `saved_books`, with a database check constraint. This models status per reader and prevents invalid values even if application validation is bypassed.
- `PATCH /api/me/books/{bookId}/status` requires authentication and only updates a book already on that reader's shelf. The detail view updates the local shelf state from the server response.
- The full-screen detail dialog uses a dust-jacket composition: the cover is the visual anchor, while description, status, and notes form a calm reading column. It remains keyboard focusable and becomes a single-column view on mobile.
- Discovery requests Open Library's large cover asset and uses a consistent 2:3 frame with `object-fit: contain`. This keeps text and artwork sharp and prevents a book jacket from being cropped to fit the card.
- The discovery shelf was first refined from a flat image grid into bookstore-style cards. Milestone 9C later evolved it into one horizontally browsable curated shelf on every breakpoint, keeping framed jackets, aligned metadata, clear shelf actions, and touch-friendly scrolling.

### How to explain this milestone in an interview

> I modeled reading status on the user-to-book relationship because different readers can be at different stages of the same book. I added a constrained database column, a narrow authenticated PATCH endpoint, and a frontend detail view. External Work metadata stays behind a server adapter that normalizes inconsistent description shapes and caches the result.

### Practice questions

1. Why does reading status belong to `SavedBook` instead of `Book`?
2. Why expose a Bookly `BookDetails` DTO instead of returning Open Library JSON directly?
3. When should an API use `PATCH` rather than `POST` or `PUT`?
4. What protection does the database check constraint add beyond a Java enum?
5. What is the difference between an Open Library Work and Edition?

### I should confidently understand

- [ ] Shared catalogue data versus user-specific relationship data.
- [ ] How migration V6, the Java enum, validation, and the PATCH endpoint work together.
- [ ] Why external response normalization belongs in the backend adapter.
- [ ] How the detail view connects shelf status and journal notes without duplicating them.

### Verification status

- Backend tests, Angular tests, and the Angular production build pass.
- A backend restart is required to apply migration V6 and activate the new detail/status endpoints before live browser verification.

Recommended branch: `feature/book-details`. Recommended commit: `feat: add book details and reading status`.

## Milestone 9A — Real book discovery and verified import

### Goal and concepts

- Replace the hard-coded sample discovery cards with real works from the [Open Library Search API](https://openlibrary.org/dev/docs/api/search). Search supplies work IDs, titles, authors, cover IDs, and first-published years. [Open Library's Covers API](https://openlibrary.org/dev/docs/api/covers) serves the images directly; Bookly links back to the source.
- Learn the distinction between external discovery data and Bookly-owned persistence. A search result is not yet a row in `books`; importing it creates or reuses one catalogue book and links it to the signed-in reader's shelf.
- Learn external API boundaries, timeouts, short-lived caching, data mapping, attribution, and failure states.

### Architecture and decisions

- Angular calls Bookly's relative `/api/discovery/books` endpoint, not Open Library directly. Spring Boot owns the provider integration and converts a large, changeable provider response into the small `DiscoveredBook` shape the UI needs.
- The backend requests only selected fields and at most 24 Open Library results, retaining up to 10 results with a work ID, title, author, and real cover ID. Search runs on page load or when a reader submits a query, not on every keystroke. Results are cached for ten minutes to reduce repeated provider traffic.
- `POST /api/me/books/import` accepts only a work ID. The backend resolves that ID through Open Library (or a recent cached result), rather than trusting title and author values from the browser. A unique `open_library_key` in migration V5 prevents the same external work from becoming separate catalogue rows in ordinary sequential imports.
- The import runs in a transaction: the shared book and personal shelf link succeed together. Existing manual books remain untouched and have null source metadata. A manually entered book and an imported work with the same visible title can therefore both appear until a deliberate matching policy is designed.
- Covers are displayed from `covers.openlibrary.org` by cover ID. Bookly stores only the numeric cover ID, not the image. If Open Library is unavailable, discovery shows an error while existing catalogue and journal data remain local.
- The discovery page replaces CSS sample covers with real cover images and makes the featured novel's cover genuine. It retains the current dark/yellow visual language rather than copying the movie site's content.

### How to explain this milestone in an interview

> I added Open Library as a discovery source behind a Spring Boot adapter. The adapter requests a small set of fields, validates provider data, uses timeouts and a short cache, and returns my own DTO. Search results remain transient until a signed-in reader imports a work. At import time, the server resolves the work ID itself, persists the catalogue identity under a unique constraint, and adds the shelf relationship in one transaction. Cover files remain hosted by Open Library with attribution.

### Practice questions

1. Why route Open Library search through Spring Boot instead of calling it directly from Angular?
2. Why is an external work ID more reliable than title and author for deduplication?
3. What happens to Bookly if the external provider is slow or offline?
4. Why does import re-fetch or cache the work instead of trusting browser-sent metadata?
5. Why do we distinguish a search result from a persisted catalogue book?

### I should confidently understand

- [ ] The external API adapter and why Bookly returns its own DTO.
- [ ] Search result versus imported catalogue row versus personal shelf relationship.
- [ ] How a unique external key and a transaction protect imports.
- [ ] Why timeouts, caching, attribution, and clear offline behavior matter.

### Verification status

- Sample Open Library search responses for `piranesi`, fiction, and the featured novel were read successfully, including a real cover ID for each selected work.
- Backend tests, Angular tests, and the Angular production build passed.
- The restarted backend applied migration V5 and returned real `piranesi` search results through Bookly's discovery endpoint.
- Live browser verification passed: the discovery grid rendered genuine titles, authors, publication years, and cover images from Open Library.

Recommended branch: `feature/real-book-discovery`. Recommended commit: `feat: discover and save Open Library books`.

## Milestone 8A — First reading-journal notes

### Goal and architecture

- A signed-in reader can write and list short notes about books currently saved to their personal shelf. This is a focused first journal feature; editing, deletion, quotes, page numbers, and reviews are later milestones.
- Flyway migration V4 creates `reading_notes` with a UUID primary key, foreign keys to `app_users` and `books`, a 2,000-character content field, and a creation timestamp. An index on `(user_id, created_at DESC)` supports one reader's newest-first journal.
- A note belongs to a user and a shared catalogue book, rather than to the removable `saved_books` row. The service requires the book to be on the user's shelf when creating the note, but removing it from the shelf does not silently erase written thoughts.
- `ReadingNoteController` handles HTTP and validation; `ReadingNoteService` checks the authenticated reader's ownership and makes the business decision; `ReadingNoteRepository` fetches only that reader's notes. The API returns response DTOs, not JPA entities.

### API and Angular concepts

- `GET /api/me/notes` requires a session and returns the current reader's entries. The client does not supply a user id; Spring Security supplies the authenticated email, which the service resolves to a user.
- `POST /api/me/notes` requires a session and CSRF header, accepts `{ "bookId": "UUID", "content": "text" }`, and returns `201 Created` with the saved note. A blank or overlong note returns `400`; a book not on this reader's shelf returns `409`.
- Angular's `ReadingNoteService` keeps HTTP calls out of the page component. The reactive form binds a saved-book selector and note text to validated form controls. The page has explicit guest, empty, loading, and error states.
- The existing page keeps its near-black, paper-white, and yellow palette. Entries are laid out as reading notes with typographic hierarchy instead of another set of generic cards.

### Alternative considered

- Linking a note directly to `saved_books` would make the ownership check simpler, but deleting a saved-book row could cascade into destroying notes. Separate user and book foreign keys preserve journal writing even after a reader removes the book from their shelf.

### How to explain this milestone in an interview

> I introduced journal notes as a separate domain concept. Each note is scoped to the authenticated reader and a catalogue book. The service checks that the book is on the reader's shelf at creation time, while the schema preserves notes if the shelf link is later removed. I used a request DTO for validation and a response DTO so the REST API never serializes JPA entity relationships or user credentials.

### Practice questions

1. Why does the note store both `user_id` and `book_id` instead of a `saved_book_id`?
2. Why does the service check shelf membership even though the form only offers saved books?
3. What problem does the `(user_id, created_at DESC)` index help solve?
4. Why return a DTO rather than a JPA entity from the controller?
5. What is the difference between a unit test for the ownership rule and a live API test of the migration?

### I should confidently understand

- [ ] How the note relates to the reader and catalogue book through foreign keys.
- [ ] Why the server derives ownership from the session and rechecks shelf membership.
- [ ] How `@Valid` and the Angular reactive form provide complementary validation.
- [ ] Why notes survive removal from the shelf.

### Verification status

- Backend tests and Angular UI tests passed; the Angular production build completed.
- After restarting the backend, a live local API check verified registration and login, an empty journal, note creation (`201`), trimming of the note text, listing the note, retention after removing the book from the shelf, and logout. This confirms migration V4 is available to the running application.
- A request to add a note for a book outside the shelf initially returned an empty `403` instead of the intended `409`. An explicit `ResponseStatusException` JSON handler prevents MVC error handling from masking the service status. After restart, a live authenticated request returned `409` with `{ "status": 409, "error": "Save this book to your shelf first", "fieldErrors": {} }`; the journal remained empty. This is also covered by a controller-advice test.
- The live check left two disposable `@example.invalid` accounts and one harmless test note in the local development database. It did not add a catalogue book.
- The final status-code recheck left one additional disposable `@example.invalid` account, with no note or saved book.

Recommended branch: `feature/reading-journal-notes`. Recommended commit: `feat: add personal reading journal notes`.

## Milestone 7 — A personal shelf backed by a relationship table

### Data model and API

- `books` remains a shared catalogue. `app_users` holds reader accounts. `saved_books` links one reader to one catalogue book, so multiple readers can save the same book without duplicating it.
- Flyway migration `V3__create_saved_books_table.sql` creates foreign keys, a unique `(user_id, book_id)` constraint, and an index for fetching one reader's most recently saved books.
- `GET /api/me/books` returns only the signed-in reader's saved books. The server derives the reader from the authenticated session, not from a user id supplied by the browser. This prevents one reader from choosing someone else's shelf by changing a URL parameter.
- `POST /api/me/books/{bookId}` saves an existing catalogue book. Saving the same book again is idempotent from the user's point of view. `DELETE /api/me/books/{bookId}` removes only the relationship; it does not delete the catalogue book.
- When an authenticated reader creates a catalogue book with `POST /api/books`, the book and its shelf link are saved in one database transaction. If either write fails, the transaction rolls back both changes.

### Frontend behavior

- "My shelf" reads `/api/me/books`, while "The catalogue" reads public `/api/books`. The interface no longer presents everybody's books as if they belong to the current reader.
- The catalogue offers a clear "Save to my shelf" action. A saved book shows "On my shelf" instead, and the personal shelf offers "Remove from shelf."
- In this Angular setup, asynchronous HTTP subscriptions call `ChangeDetectorRef.markForCheck()` after changing component state so the page refreshes reliably. A frontend test exposed the missing update before release.

### How to explain this milestone in an interview

> I kept a shared catalogue and modeled personal shelves as a many-to-many relationship through `saved_books`. The database enforces that a reader cannot save the same book twice. Shelf requests use the authenticated principal rather than trusting a client-supplied user id. Adding a new catalogue book also saves it to the creator's shelf in one transaction, while removing a book from a shelf never deletes the shared catalogue entry.

### Practice questions

1. Why is a join table better than adding `user_id` to `books` for this feature?
2. What does the unique `(user_id, book_id)` constraint protect against?
3. Why should `/api/me/books` derive the user from the session?
4. What would happen if book creation and saving to the shelf were not in one transaction?
5. What is the difference between removing a saved book and deleting a catalogue book?

### Verification status

- Backend unit and controller tests passed with `mvn test`.
- Angular production build and UI tests passed; the UI test confirms the signed-in shelf is loaded separately from the catalogue.
- After the backend restart, health and the public catalogue returned `200`; an anonymous request to `/api/me/books` returned `401`.
- A live local API journey succeeded: register (`201`), login (`200`), empty shelf (`[]`), save an existing book (the shelf contained it), remove it (`204`, then `[]`), logout (`204`), and `/api/auth/me` returning `401` afterward. This also proves the `saved_books` table was available after migration V3.
- The live check created two disposable `@example.invalid` accounts; it removed their saved-book links but left the accounts in the local development database. Authenticated creation of a new catalogue book was not exercised to avoid leaving an unwanted catalogue entry.

## Milestone 6C — Session login and authenticated writes

### Authentication architecture

- `AppUserDetailsService` loads an account by normalized email and supplies Spring Security with the stored BCrypt hash and a user authority.
- `AuthenticationManager` delegates credential checking to Spring Security's password authentication provider. Login errors use one generic message to avoid revealing whether an email exists.
- `AuthenticationController` authenticates a request, rotates the session id, places the authenticated principal in a new `SecurityContext`, and explicitly saves that context to the HTTP session. Explicit saving matters for controller-based authentication in modern Spring Security.
- The browser receives an HTTP-only session cookie. Angular does not keep the session id or password in local storage.
- `GET /api/auth/me` reports the authenticated user's id and email. `POST /api/auth/logout` invalidates the session.

### CSRF and browser integration

- Session cookies are sent automatically by browsers. That convenience also creates CSRF risk, so state-changing requests require a CSRF token.
- Spring writes the CSRF value to an `XSRF-TOKEN` cookie and expects it back in the `X-XSRF-TOKEN` header. Angular's built-in HTTP XSRF support reads this cookie and adds the header to same-origin write requests.
- The token returned in the `/api/auth/csrf` JSON body is masked by Spring's request handler and is not identical to the raw cookie value. Manual clients should send the value from the `XSRF-TOKEN` cookie in the header, matching what Angular does.
- The dev server proxies relative `/api` requests to Spring Boot. Relative same-origin requests let the browser share session cookies and allow Angular to attach its XSRF header; direct absolute API URLs would not get the same Angular default behavior.
- Login and logout rotate or clear the CSRF token as well as changing authentication state. The Angular auth service fetches a fresh CSRF token before login, registration, and logout, and refreshes it after login.

### Authorization scope

- Health, book listing, CSRF token, registration, and login are public.
- Current-user information and logout require an authenticated session. Creating catalogue books also requires authentication.
- `books` is still a shared catalogue table. A logged-in user is not yet assigned ownership of a book; personal library relationships need their own join table and migration in a later milestone.

### How to explain this milestone in an interview

> I used a server-side session for the browser client. Spring Security verifies the normalized email and BCrypt hash, then the login controller explicitly saves the authenticated security context in the session and rotates the session id. Because browsers attach session cookies automatically, I kept CSRF protection enabled and paired Spring's CSRF cookie with Angular's same-origin XSRF support. Authorization is deliberately narrow for now: reading the shared catalogue is public, while writing books requires a signed-in user.

### Practice questions

1. What does a server-side session store, and what does the browser cookie contain?
2. Why must a controller-based login explicitly save the `SecurityContext`?
3. How does CSRF protection complement an HTTP-only session cookie?
4. Why use a generic login failure response?
5. Why does authenticating a user not automatically make the book catalogue user-owned?

### I should confidently understand

- [ ] The `AuthenticationManager` → `UserDetailsService` → `PasswordEncoder` login path.
- [ ] Why the session id is rotated after successful login.
- [ ] How Spring's CSRF cookie/header pair works with Angular.
- [ ] Public versus authenticated routes in `SecurityConfig`.
- [ ] Why per-reader libraries require a relationship table beyond the shared catalogue.

### Verification status

- Java compilation completed successfully with `mvn compile`.
- The Angular production build completed successfully with `npm run build`.
- The restarted Angular dev proxy returned the live PostgreSQL-backed book list, and the page rendered that saved book.
- After restarting Spring Boot, `GET /api/health` and `GET /api/auth/csrf` both returned `200`, including through the Angular `/api` proxy.
- An anonymous `GET /api/auth/me`, anonymous `POST /api/books`, and login with a nonexistent account all returned `401`. These checks did not create test accounts or books.
- The existing backend and frontend test suites passed with `mvn test` and `npm test -- --watch=false`.
- Registration, login, authenticated shelf save/remove, and logout passed a live local API check in Milestone 7. Authenticated creation of a new catalogue book and the full browser journey have not yet been exercised.

## Milestone 6B — Book discovery visual redesign

### Frontend decisions

- The Angular page now uses a cinematic featured-book hero, a horizontal discovery shelf, the reader's live API-backed shelf, and a reading-room introduction. The visual reference's movie rows become book covers and reading moods.
- The featured cover and discovery covers are CSS illustrations, so the first render does not depend on external image services. These are editorial display picks; the personal shelf remains sourced from `GET /api/books`.
- `BookService` remains the HTTP boundary. The component owns only this page's search term and view state; filtering matches a reader's saved book title or author.
- The discovery shelf scrolls horizontally on small screens; the navigation and add-book form adapt to narrow screens.
- API failure, loading, empty shelf, and no search matches each have separate UI messages. Users can still explore the visual page if the API is offline.

### Accessibility and design concepts

- Semantic sections and headings describe page structure. Navigation links point to page sections, and the search field has an accessible label.
- Keyboard focus uses a visible yellow outline; reduced-motion preferences shorten transitions.
- Colors carry the identity: near-black establishes the cinema-like frame, warm yellow marks actions, and typographic cover art makes the subject unmistakably books.

### How to explain this milestone in an interview

> I translated a visual reference into a book-specific interface rather than copying its content. I kept the primary catalogue backed by the API, built self-contained CSS cover art for the discovery presentation, and designed loading, empty, search, and API-error states. I also adapted the shelves for horizontal touch scrolling on mobile and kept keyboard focus visible.

### Practice questions

1. Why separate editorial discovery picks from a reader's API-backed collection?
2. Why does a search box need an accessible name even when it has a placeholder?
3. What are useful loading, empty, and error states for a collection screen?
4. When is horizontal scrolling a reasonable pattern for a mobile shelf?
5. How can an interface preserve its visual identity without depending on external image assets?

### I should confidently understand

- [ ] How to keep editorial/sample content distinct from persisted user data.
- [ ] Why accessible labels and keyboard focus are necessary.
- [ ] How responsive shelves change from grid to horizontal rail.
- [ ] Why the UI represents API loading, errors, empty data, and empty search separately.

## Milestone 6A — Safe registration foundation

### Architecture decisions

- `app_users` is separate from `books`: a catalogue book is shared product data, while an account represents a person who can later own shelves, reviews, and club memberships.
- `UserRegistrationService` owns the registration rules: it normalizes email addresses, rejects duplicates, hashes the password, and returns a safe response DTO.
- `UserRepository` checks email uniqueness before saving, while the database also enforces a `UNIQUE` constraint. The service gives a clear API response; the constraint preserves data integrity under concurrent requests.
- The registration response deliberately excludes the submitted password and the stored password hash.

### Authentication and security concepts

- **Authentication** establishes who a user is. Registration creates the credentials that a later login flow will verify.
- **Authorization** decides what an authenticated user may do. It is intentionally not implemented yet because there are no protected Bookly features.
- BCrypt is a one-way password-hashing algorithm with a per-password salt. The server stores the resulting hash and later uses BCrypt to compare a login attempt; it cannot recover the original password.
- `SecurityConfig` temporarily permits all routes and disables CSRF protection. This is appropriate only for the current stateless, public-registration stage. Cookie-based authenticated sessions will require a deliberate CSRF design later.

### API behavior

- `POST /api/auth/register` accepts an email and a password of at least 12 characters.
- Email is trimmed and lower-cased using `Locale.ROOT`, so `Reader@Example.com` and `reader@example.com` represent one account.
- A successful registration returns `201 Created` and safe user data: id, email, and creation time.
- A duplicate email returns `409 Conflict` with `{ "status": 409, "error": "Email already registered", "fieldErrors": {} }`.

### Testing concepts

- `UserRegistrationServiceTest` is a unit test using mocked repository and password encoder dependencies.
- One test proves normalized email and hashed-password flow; another proves that duplicate registration is rejected without saving a second account.

### How to explain this milestone in an interview

> I treated registration as a security boundary. The controller accepts a small validated DTO, but the service owns normalization, uniqueness checks, and BCrypt hashing. I never return or persist a plain-text password. I also use a database unique constraint as the final integrity guard, because an application-level duplicate check alone can race under concurrent requests.

### Practice questions

1. What is the difference between authentication and authorization?
2. Why should passwords be hashed rather than encrypted?
3. Why use BCrypt instead of a fast hash such as SHA-256?
4. Why enforce email uniqueness in both the service and database?
5. Why must password hashes never be returned by an API?

### I should confidently understand

- [ ] How BCrypt verifies a password without decrypting it.
- [ ] Authentication versus authorization.
- [ ] Why email normalization must use `Locale.ROOT`.
- [ ] Why a database constraint is still necessary when the service checks duplicates.
- [ ] Why a temporary `permitAll` configuration is not an authorization solution.

### Verification completed

- The backend test suite passed with 4 tests, including two registration-service unit tests.
- Flyway applied the `app_users` migration when the updated backend started successfully against local PostgreSQL.
- A live `POST /api/auth/register` request created a user and returned its id, email, and creation timestamp without returning the password or hash.
- A second registration attempt for that email returned `409 Conflict`.
- `GET /api/books` remained available and returned the existing catalogue entry.

## Milestone 5 — Predictable API validation errors

### Architecture decisions

- `GlobalExceptionHandler` is a `@RestControllerAdvice`, which applies to all REST controllers. It translates framework exceptions into Bookly's public API error format.
- Validation handling belongs outside the catalogue controller because it is shared API behavior, not book-specific business logic.
- `ApiValidationError` contains only stable, useful information: a status code, summary, and map of field names to messages. It does not expose stack traces or internal exception details.

### API behavior

- Invalid `POST /api/books` input returns `400 Bad Request`.
- Example response: `{ "status": 400, "error": "Validation failed", "fieldErrors": { "title": "Title is required" } }`.
- Browser validation improves the immediate user experience, but the backend remains authoritative because direct API callers can bypass Angular entirely.

### Testing concepts

- `BookControllerValidationTest` is a Spring MVC slice test. It starts the web layer for the controller while mocking `BookService`, so it verifies request validation and JSON response formatting without requiring PostgreSQL.
- Spring Boot 4 provides MVC slice-test support through the test-scoped `spring-boot-starter-webmvc-test` dependency, separate from the general-purpose test starter.

### How to explain this milestone in an interview

> I used a global controller advice to define a consistent validation-error contract. This keeps individual controllers small and gives frontend clients predictable field errors. I deliberately return only client-safe details; implementation stack traces are logged server-side, not exposed through the API.

### Practice questions

1. What does `@RestControllerAdvice` solve?
2. Why does Bookly return a custom validation response instead of the default Spring response?
3. Why should an API not return stack traces to clients?
4. What does a Spring MVC slice test include and exclude?
5. Why is backend validation required when Angular already validates the form?

### I should confidently understand

- [ ] The role of global exception handling.
- [ ] The meaning of `400 Bad Request`.
- [ ] Why error-response contracts matter to frontend clients.
- [ ] Why client-side validation is not a security boundary.

### Verification completed

- The backend test suite passed with 2 tests: the catalogue service unit test and the MVC validation-error slice test.
- A live invalid `POST /api/books` request returned `400 Bad Request` with Bookly's structured `fieldErrors` response.

## Milestone 4 — Angular catalogue integration

### Frontend architecture

- `BookService` is the frontend's HTTP boundary. It centralizes the catalogue API URL and exposes typed `getBooks()` and `createBook()` methods.
- `Book` and `CreateBookRequest` are TypeScript interfaces. They make the expected JSON shape explicit in the browser code.
- The root `App` component owns this one small screen's display state and form state. A dedicated feature component is unnecessary until the application has routing and multiple pages.
- `provideHttpClient()` registers Angular's HTTP client with dependency injection. `BookService` obtains it with `inject(HttpClient)`.

### Angular concepts

- `HttpClient` methods return **Observables**, which represent values that may arrive later. The component subscribes to receive successful data or handle errors.
- A **reactive form** keeps the title and author values, validity, and submission state in TypeScript rather than relying on DOM state.
- The form uses `Validators.required` and `Validators.maxLength(255)` for immediate client feedback. Backend validation remains essential because clients cannot be trusted.
- `provideHttpClientTesting()` and `HttpTestingController` let the component test control HTTP responses without a running API.

### CORS

- The browser's same-origin policy blocks an application on port 4200 from calling an API on port 8080 unless the API explicitly permits it.
- `WebConfig` permits only `http://localhost:4200` to use `GET` and `POST` under `/api/**` during local development. CORS is a browser security policy, not authentication or authorization.

### How to explain this milestone in an interview

> I kept Angular's HTTP work in a service so components stay focused on presentation and interaction. The service returns typed Observables, while the reactive form gives immediate feedback without replacing server-side validation. I configured narrowly scoped development CORS so the browser can call the separate API origin without opening the whole backend to every origin.

### Practice questions

1. Why does Angular use a service for HTTP requests?
2. What is an Observable, and why do we subscribe to it?
3. Why validate on both the client and server?
4. What does CORS solve, and what does it not solve?
5. Why use a reactive form for this screen?

### I should confidently understand

- [ ] Component versus service responsibilities in Angular.
- [ ] How `HttpClient` sends JSON to Spring Boot.
- [ ] The purpose of TypeScript interfaces.
- [ ] Reactive-form validation and API error handling.
- [ ] Why CORS is needed for local frontend/backend development.

### Verification completed

- The Angular production build completed successfully.
- The backend unit test suite passed after adding the CORS configuration.
- A CORS preflight request from `http://localhost:4200` received `200 OK` and allowed `GET, POST` requests.

## Milestone 3A — First book catalogue API

### Database design

- `books` represents catalogue entries. It currently has a UUID primary key, required `title` and `author` attributes, and `created_at` as immutable creation metadata.
- `V1__create_books_table.sql` is the first Flyway migration. Its version number makes the table creation reproducible and ordered.
- There are deliberately no relationships yet. A book is globally shared catalogue data; a user's relationship to a book belongs to a later personal-library feature.

### Backend architecture

- `Book` is the JPA entity that maps to the `books` table. It is not returned directly to API clients.
- `BookRepository` is the data-access boundary. Spring Data generates its implementation from the `JpaRepository` interface and the query method name.
- `BookService` creates books, reads books, and maps entities to response DTOs. This is a real boundary: it prevents persistence details from leaking through the HTTP API.
- `CreateBookRequest` and `BookResponse` are Java records used as API DTOs. A request DTO describes accepted client input; a response DTO defines the data the API promises to return.
- `@Valid` activates Bean Validation. Blank titles/authors and values over 255 characters are rejected before the service runs.

### API design

- `POST /api/books` accepts `{ "title": "...", "author": "..." }`, creates a book, and returns `201 Created`, the created resource, and a `Location` header.
- `GET /api/books` returns `200 OK` and a title-sorted JSON array. It is read-only.

### Testing concepts

- `BookServiceTest` is a unit test. It uses a mocked repository, so it verifies service behavior without requiring PostgreSQL or a running Spring application.
- An integration test will later verify the full HTTP-to-database path. Unit tests and integration tests have different scopes and both matter.

### How to explain this milestone in an interview

> I built the first feature as a vertical slice: a Flyway migration, JPA entity, repository, service, DTOs, controller, and a unit test. I do not expose the JPA entity directly because the persistence model should remain free to evolve without unintentionally breaking API clients. The service layer maps that internal model to an explicit response contract.

### Practice questions

1. What is the difference between a JPA entity and a DTO?
2. Why does the repository return entities while the controller returns DTOs?
3. Why does `POST /api/books` return `201 Created` instead of `200 OK`?
4. What does `@Valid` do in this controller?
5. What does the `Location` response header communicate?

### I should confidently understand

- [ ] The `books` table's primary key and constraints.
- [ ] The entity → repository → service → controller flow.
- [ ] Request versus response DTOs.
- [ ] Bean Validation and the meaning of `201 Created`.
- [ ] Unit-test scope versus integration-test scope.

### Verification completed

- Flyway created `flyway_schema_history` and applied `V1__create_books_table.sql` to PostgreSQL.
- `POST /api/books` returned `201 Created` with a `Location` header.
- `GET /api/books` returned the book stored through the API.

## Milestone 2 — Database foundation

### Architecture decisions

- PostgreSQL is Bookly's relational database. The backend is its only client; Angular communicates with PostgreSQL only indirectly through the REST API.
- Spring Data JPA will later map Java domain objects to relational tables. We added its dependency before creating entities because persistence will be part of the next vertical slice.
- Flyway owns database schema evolution. Each intentional schema change will be a numbered migration committed with the code that requires it.
- Spring Boot 4 requires the `spring-boot-starter-flyway` integration dependency to auto-configure Flyway and invoke `migrate()` during startup. The PostgreSQL-specific Flyway dependency supplies database support; it does not enable Spring Boot's integration by itself.
- Hibernate schema generation is set to `validate`, not `update` or `create`. Hibernate will check that mapped entities match the migrated schema, but it cannot silently alter the database.

### Configuration concepts

- A Spring **profile** selects environment-specific configuration. `local` is the default profile for development on this machine.
- `application.yml` stores shared settings. `application-local.yml` stores local datasource settings.
- `${BOOKLY_DB_PASSWORD}` reads an environment variable. Secrets do not belong in source control.
- `.env.example` documents the required variable names without containing a usable password. A real `.env` file is ignored by Git.

### How to explain this milestone in an interview

> I chose PostgreSQL as Bookly's source of truth because the product has clear relational data: users, books, shelves, reviews, and club memberships. I use Flyway to make every schema change explicit and repeatable. Hibernate validates the schema instead of mutating it, which prevents application startup from silently changing a shared database.

### Practice questions

1. Why is PostgreSQL a suitable choice for Bookly?
2. What problem does Flyway solve?
3. What is the difference between `ddl-auto: validate` and `ddl-auto: update`?
4. Why should passwords be supplied through environment variables?
5. What is a Spring profile?

### I should confidently understand

- [ ] Why the backend, rather than Angular, owns database access.
- [ ] Why migrations are preferable to automatic schema changes.
- [ ] How a Spring profile separates local configuration from shared configuration.
- [ ] Why secrets must not be committed.

### Verification completed

- The backend started successfully with the local PostgreSQL `bookly` database configured.
- `GET /api/health` returned a successful response while the database-backed application context was running.

## Milestone 1 — Project foundation

### Architecture decisions

- Bookly uses a **modular monolith**: one Spring Boot backend application with clear internal boundaries. This keeps the system easier to build, test, deploy, and explain than microservices at this stage.
- The Angular frontend and Spring Boot backend are separate applications. Angular owns the browser user interface; Spring Boot owns server-side logic and exposes an HTTP API. The frontend never accesses the database directly.
- The repository uses `backend/` and `frontend/` directories to make that separation explicit.

### Backend concepts

- **Maven** manages Java dependencies and repeatable build tasks. The backend declares its dependencies in `backend/pom.xml`.
- `BooklyApiApplication` is the Spring Boot entry point. `@SpringBootApplication` enables component scanning, auto-configuration, and Spring Boot configuration.
- A **controller** accepts HTTP requests and returns HTTP responses. `HealthController` handles `GET /api/health`.
- `GET /api/health` returns `200 OK` and `{ "status": "UP" }`. It confirms that the API process is available.
- The health endpoint does not use a service or repository. Those layers solve business-logic and data-access problems; adding them here would be unnecessary abstraction.

### Frontend concepts

- **Angular** is the browser application framework. Its root `App` component renders the current Bookly landing page.
- A **component** combines a TypeScript class, an HTML template, and styles for a focused section of the UI.
- **npm** manages JavaScript dependencies and scripts. `npm start` starts the development server; `npm run build` produces an optimized production bundle.

### Git and project hygiene

- Git tracks source code and documentation, not generated output or local dependencies.
- `frontend/node_modules/` is ignored because npm can recreate it from `package.json` and the lockfile.
- `backend/target/` and `frontend/dist/` are ignored because build tools recreate them.
- Recommended branch: `chore/project-foundation`.
- Recommended commit: `chore: initialize Bookly project foundation`.

### How to explain this milestone in an interview

> I started Bookly as a modular monolith with a separate Angular client and Spring Boot REST API. This gives me clean client-server boundaries without the operational complexity of microservices. I added a small health endpoint to prove the API is running, but deliberately did not introduce a service or repository because there is no business logic or persistence yet.

### Practice questions

1. What is the responsibility of Angular versus Spring Boot in Bookly?
2. What does `@SpringBootApplication` enable?
3. Why is a health endpoint useful?
4. Why is there no service layer for `GET /api/health`?
5. Why should `node_modules` and build directories not be committed?

### I should confidently understand

- [ ] The frontend/backend separation.
- [ ] Maven versus npm.
- [ ] The role of a Spring Boot application class and a REST controller.
- [ ] Why architectural layers should be introduced only when they solve a real problem.
