-- users
INSERT INTO users (id, first_name, last_name, username, password, is_active)
VALUES (1, 'Peter', 'Parker', 'Peter.Parker', 'pwd', TRUE),
       (2, 'Crocodile', 'Gena', 'Crocodile.Gena', 'pwd', TRUE),
       (3, 'Alex', 'Ronaldo', 'Alex.Ronaldo', 'pwd', TRUE),
       (4, 'Lionel', 'Nessi', 'Lionel.Nessi', 'pwd', TRUE);

-- trainees
INSERT INTO trainees (id, date_of_birth, address)
VALUES (1, '1990-01-01', 'NYC'),
       (2, '1985-05-20', 'Moscow');

-- trainers
INSERT INTO trainers (id, specialization)
VALUES (3, 'FITNESS'),
       (4, 'YOGA');

-- trainings
INSERT INTO trainings (id, trainee_id, trainer_id, training_name, training_date, training_type, training_duration)
VALUES (1, 1, 3, 'Cardio', '2025-01-10', 'FITNESS', 60),
       (2, 1, 4, 'Lifting', '2025-02-15', 'STRENGTH', 45),
       (3, 2, 4, 'Sitting', '2025-03-01', 'YOGA', 30);
