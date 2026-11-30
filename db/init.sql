-- Script reproductible d'initialisation PostgreSQL pour le TP
-- À exécuter avec un compte d'administration PostgreSQL (ex: postgres).
-- Remplacez <mot_de_passe_local_a_definir> par un mot de passe fort choisi localement.

CREATE ROLE tp_api WITH
    LOGIN
    NOSUPERUSER
    NOCREATEDB
    NOCREATEROLE
    NOINHERIT
    NOREPLICATION
    PASSWORD 'passer';

CREATE DATABASE tp_rest
    WITH OWNER = tp_api
    ENCODING = 'UTF8';

\connect tp_rest

GRANT USAGE, CREATE ON SCHEMA public TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO tp_api;

-- Base dédiée aux tests d'intégration PostgreSQL (séparée de la démonstration)
CREATE DATABASE tp_rest_test
    WITH OWNER = tp_api
    ENCODING = 'UTF8';

\connect tp_rest_test

GRANT USAGE, CREATE ON SCHEMA public TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO tp_api;
