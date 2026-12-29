CREATE TABLE instructors (
                             id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             full_name  VARCHAR(150) NOT NULL,
                             created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE instructor_identities (
                                       instructor_id    BIGINT       NOT NULL REFERENCES instructors (id),
                                       provider         VARCHAR(30)  NOT NULL,
                                       external_user_id VARCHAR(100) NOT NULL,
                                       PRIMARY KEY (instructor_id, provider),
                                       UNIQUE (provider, external_user_id)
);

CREATE TABLE assignments (
                             id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             instructor_id BIGINT       NOT NULL REFERENCES instructors (id),
                             title         VARCHAR(200) NOT NULL,
                             description   TEXT,
                             share_token   VARCHAR(64)  NOT NULL UNIQUE,
                             deadline      TIMESTAMPTZ  NOT NULL,
                             max_score     NUMERIC(5, 2) NOT NULL DEFAULT 20 CHECK (max_score > 0),
                             is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
                             created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_assignments_instructor ON assignments (instructor_id);

CREATE TABLE roster_entries (
                                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                assignment_id  BIGINT       NOT NULL REFERENCES assignments (id),
                                student_name   VARCHAR(150) NOT NULL,
                                student_number VARCHAR(50)  NOT NULL,
                                phone_number   VARCHAR(12)  NOT NULL CHECK (phone_number ~ '^989[0-9]{9}$'),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (assignment_id, student_number),
    UNIQUE (assignment_id, phone_number),
    UNIQUE (id, assignment_id)
);

CREATE TABLE roster_identities (
                                   roster_entry_id  BIGINT       NOT NULL,
                                   assignment_id    BIGINT       NOT NULL,
                                   provider         VARCHAR(30)  NOT NULL,
                                   external_user_id VARCHAR(100) NOT NULL,
                                   linked_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                   PRIMARY KEY (roster_entry_id, provider),
                                   UNIQUE (assignment_id, provider, external_user_id),
                                   FOREIGN KEY (roster_entry_id, assignment_id)
                                       REFERENCES roster_entries (id, assignment_id)
);

CREATE TABLE submissions (
                             id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             roster_entry_id BIGINT NOT NULL UNIQUE REFERENCES roster_entries (id)
);

-- One row per successful upload; review and grade belong to that exact file
CREATE TABLE submission_versions (
                                     id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                     submission_id   BIGINT       NOT NULL REFERENCES submissions (id),
                                     version_no      INTEGER      NOT NULL CHECK (version_no > 0),
                                     stored_name     VARCHAR(255) NOT NULL UNIQUE,
                                     original_name   VARCHAR(255) NOT NULL,
                                     file_size       BIGINT       NOT NULL CHECK (file_size > 0),
                                     file_hash       CHAR(64)     NOT NULL,
                                     uploaded_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                     file_deleted_at TIMESTAMPTZ,
                                     reviewed_at     TIMESTAMPTZ,
                                     grade           NUMERIC(5, 2) CHECK (grade >= 0),
                                     feedback        TEXT,
                                     graded_at       TIMESTAMPTZ,
                                     UNIQUE (submission_id, version_no),
                                     CHECK ((grade IS NULL) = (graded_at IS NULL))
);