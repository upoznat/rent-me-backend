--liquibase formatted sql

--changeset rentirajme:001-baseline
--comment: Schema baseline. Domain tables arrive in later changesets.
SELECT 1;

--rollback SELECT 1;
