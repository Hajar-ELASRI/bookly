ALTER TABLE saved_books
    ADD COLUMN reading_status VARCHAR(20) NOT NULL DEFAULT 'WANT_TO_READ';

ALTER TABLE saved_books
    ADD CONSTRAINT saved_books_reading_status_check
        CHECK (reading_status IN ('WANT_TO_READ', 'READING', 'FINISHED'));
