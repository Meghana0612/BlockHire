-- ==========================================================
-- BlockHire Database — Schema Reference & Demo Data (Phase 14)
-- CORRECTED in Phase 15: enum-backed columns changed from native
-- MySQL ENUM(...) to VARCHAR(20), matching exactly what Hibernate's
-- @Enumerated(EnumType.STRING) + ddl-auto=update actually generates.
-- Native ENUM columns are NOT auto-widened by Hibernate if a new
-- enum constant is added later — VARCHAR has no such constraint and
-- is what every entity in this project was actually designed around.
-- ==========================================================
--
-- WHAT THIS FILE DOES:
--   - Creates the blockhire_db database and every table Hibernate
--     would otherwise auto-create via ddl-auto=update, as a standalone
--     reference/DBA-facing schema definition.
--
-- WHAT THIS FILE DELIBERATELY DOES NOT DO:
--   - It does NOT insert any user accounts or demo data. See
--     DemoDataSeeder.java (Phase 14), which creates the 3 documented
--     demo accounts and the full sample dataset via the real
--     BCryptPasswordEncoder bean and the same JPA repositories the
--     running app uses, since a static SQL file cannot contain a
--     trustworthy BCrypt hash without that hash having come from an
--     actual encoder run.
--
-- USAGE:
--   Running this file is OPTIONAL — Hibernate's ddl-auto=update will
--   create identical tables automatically on first backend startup.
--   Run this only if you want the schema to exist before first
--   startup, or want explicit DDL-level control.
-- ==========================================================

CREATE DATABASE IF NOT EXISTS blockhire_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE blockhire_db;

-- ----------------------------------------------------------
-- users
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
                                     id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     full_name       VARCHAR(150)  NOT NULL,
    email           VARCHAR(150)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255)  NOT NULL,
    role            VARCHAR(20)   NOT NULL,
    wallet_address  VARCHAR(100)  NULL,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- students
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
                                        id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        user_id             BIGINT       NOT NULL UNIQUE,
                                        roll_number         VARCHAR(50)  UNIQUE,
    branch              VARCHAR(100),
    cgpa                DOUBLE,
    backlogs            INT          NOT NULL DEFAULT 0,
    phone               VARCHAR(20),
    resume_status       VARCHAR(30)  DEFAULT 'NOT_UPLOADED',
    certificate_status  VARCHAR(30)  DEFAULT 'NOT_UPLOADED',
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id)
    ) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- companies
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS companies (
                                         id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         user_id        BIGINT        NOT NULL UNIQUE,
                                         company_name   VARCHAR(150)  NOT NULL,
    description    TEXT,
    website        VARCHAR(200),
    industry       VARCHAR(100),
    location       VARCHAR(150),
    CONSTRAINT fk_companies_user FOREIGN KEY (user_id) REFERENCES users(id)
    ) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- job_drives
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS job_drives (
                                          id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          company_id          BIGINT        NOT NULL,
                                          job_role            VARCHAR(150)  NOT NULL,
    job_description     TEXT,
    min_cgpa            DOUBLE        NOT NULL,
    eligible_branches   VARCHAR(300)  NOT NULL,
    max_backlogs        INT           NOT NULL,
    package_lpa         DOUBLE        NOT NULL,
    location            VARCHAR(150),
    deadline            DATE          NOT NULL,
    drive_status        VARCHAR(20)   NOT NULL DEFAULT 'UPCOMING',
    created_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobdrives_company FOREIGN KEY (company_id) REFERENCES companies(id)
    ) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- applications
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS applications (
                                            id                BIGINT AUTO_INCREMENT PRIMARY KEY,
                                            student_id        BIGINT    NOT NULL,
                                            job_drive_id      BIGINT    NOT NULL,
                                            application_date  DATETIME  NOT NULL DEFAULT