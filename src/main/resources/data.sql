INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (1, 'Peter', 'Parker', 'Peter.Parker', 'pwd', TRUE);
INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (2, 'Crocodile', 'Gena', 'Crocodile.Gena', 'pwd', TRUE);
INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (3, 'Alex', 'Ronaldo', 'Alex.Ronaldo', 'pwd', TRUE);
INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (4, 'Lionel', 'Nessi', 'Lionel.Nessi', 'pwd', TRUE);

INSERT INTO trainees (id, date_of_birth, address) VALUES (1, '1990-01-01', 'NYC');
INSERT INTO trainees (id, date_of_birth, address) VALUES (2, '1985-05-20', 'Moscow');

INSERT INTO trainers (id, specialization) VALUES (3, 'FITNESS');
INSERT INTO trainers (id, specialization) VALUES (4, 'YOGA');

INSERT INTO trainings (id, trainee_id, trainer_id, training_name, training_date, training_type, training_duration) VALUES (1, 1, 3, 'Cardio', '2025-01-10', 'FITNESS', 60);
INSERT INTO trainings (id, trainee_id, trainer_id, training_name, training_date, training_type, training_duration) VALUES (2, 1, 4, 'Lifting', '2025-02-15', 'RESISTANCE', 45);
INSERT INTO trainings (id, trainee_id, trainer_id, training_name, training_date, training_type, training_duration) VALUES (3, 2, 4, 'Sitting', '2025-03-01', 'YOGA', 30);

SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('trainings_id_seq', (SELECT MAX(id) FROM trainings));
