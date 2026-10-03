CREATE TABLE reading_notes (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    book_id UUID NOT NULL REFERENCES books(id),
    content VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_reading_notes_user_created_at ON reading_notes (user_id, created_at DESC);
