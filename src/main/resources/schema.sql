DROP TABLE IF EXISTS trainee_to_trainer CASCADE;
DROP TABLE IF EXISTS trainees CASCADE;
DROP TABLE IF EXISTS trainers CASCADE;
DROP TABLE IF EXISTS trainings CASCADE;
DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users
(
    id         BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name  VARCHAR(255) NOT NULL,
    username   VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    is_active  BOOLEAN      NOT NULL
);

CREATE TABLE trainees
(
    id            BIGSERIAL PRIMARY KEY,
    date_of_birth DATE,
    address       VARCHAR(255),

    CONSTRAINT fk_trainee_user
        FOREIGN KEY (id) REFERENCES users (id)
            ON DELETE CASCADE
);

CREATE TABLE trainers
(
    id             BIGINT PRIMARY KEY,
    specialization VARCHAR(50),

    CONSTRAINT fk_trainer_user
        FOREIGN KEY (id) REFERENCES users (id)
            ON DELETE CASCADE
);

CREATE TABLE trainings
(
    id                BIGSERIAL PRIMARY KEY,
    trainee_id        BIGINT       NOT NULL,
    trainer_id        BIGINT       NOT NULL,
    training_name     VARCHAR(255) NOT NULL,
    training_type     VARCHAR(50)  NOT NULL,
    training_date     DATE         NOT NULL,
    training_duration INTEGER      NOT NULL,

    CONSTRAINT fk_training_trainee
        FOREIGN KEY (trainee_id)
            REFERENCES trainees (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_training_trainer
        FOREIGN KEY (trainer_id)
            REFERENCES trainers (id)
            ON DELETE CASCADE
);

CREATE TABLE trainee_to_trainer
(
    trainee_id BIGINT NOT NULL,
    trainer_id BIGINT NOT NULL,

    CONSTRAINT pk_trainee_to_trainer
        PRIMARY KEY (trainee_id, trainer_id),

    CONSTRAINT fk_ttt_trainee
        FOREIGN KEY (trainee_id)
            REFERENCES trainees (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_ttt_trainer
        FOREIGN KEY (trainer_id)
            REFERENCES trainers (id)
            ON DELETE CASCADE
);