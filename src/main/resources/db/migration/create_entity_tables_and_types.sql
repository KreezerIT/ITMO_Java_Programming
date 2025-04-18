DO $$ BEGIN
    CREATE TYPE pet_color AS ENUM ('BLACK', 'WHITE', 'BROWN', 'GRAY', 'GOLDEN');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

CREATE TABLE IF NOT EXISTS owner (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    birth_date DATE
);

CREATE TABLE IF NOT EXISTS pet
(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    birth_date DATE,
    breed VARCHAR(255),
    color VARCHAR(255),
    owner_id BIGINT,
    CONSTRAINT pet_owner_id_fkey FOREIGN KEY (owner_id)
        REFERENCES owner(id)
        ON DELETE SET NULL
);