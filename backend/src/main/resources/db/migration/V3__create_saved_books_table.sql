CREATE TABLE saved_books (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    book_id UUID NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    saved_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_saved_books_user_book UNIQUE (user_id, book_id)
);

CREATE INDEX idx_saved_books_user_saved_at ON saved_books (user_id, saved_at DESC);
