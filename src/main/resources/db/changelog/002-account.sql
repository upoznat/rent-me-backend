--liquibase formatted sql

--changeset rentme:002-account
--comment: One account per person. Public registration always creates USER.
CREATE TABLE account (
    id uuid PRIMARY KEY,
    email varchar(320) NOT NULL,
    password_hash varchar(100) NOT NULL,
    display_name varchar(80) NOT NULL,
    role varchar(16) NOT NULL,
    created_at timestamptz NOT NULL,
    CONSTRAINT account_email_key UNIQUE (email),
    CONSTRAINT account_email_lowercase_check CHECK (email = lower(email)),
    CONSTRAINT account_display_name_check CHECK (length(btrim(display_name)) > 0),
    CONSTRAINT account_role_check CHECK (role IN ('USER', 'ADMIN'))
);

--rollback DROP TABLE account;
