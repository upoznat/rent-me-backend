--liquibase formatted sql

--changeset rentme:001-baseline
--comment: Schema baseline. Domain tables arrive in later changesets.
SELECT 1;

--rollback SELECT 1;
