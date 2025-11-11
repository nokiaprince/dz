-- Add role column to users and ensure default USER
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(20) NOT NULL DEFAULT 'USER';

-- Unique constraint to enforce one review per movie per user
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_reviews_movie_user'
    ) THEN
        ALTER TABLE reviews ADD CONSTRAINT uk_reviews_movie_user UNIQUE (movie_id, user_id);
    END IF;
END $$;

-- Set existing users to USER role if null
UPDATE users SET role = 'USER' WHERE role IS NULL;

-- Make demo 'bob' an ADMIN if present
UPDATE users SET role = 'ADMIN' WHERE username = 'bob';
