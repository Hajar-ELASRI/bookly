ALTER TABLE books
    ADD COLUMN open_library_key VARCHAR(32) UNIQUE,
    ADD COLUMN cover_id BIGINT,
    ADD COLUMN first_publish_year INTEGER;
