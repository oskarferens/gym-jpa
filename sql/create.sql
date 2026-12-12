DROP DATABASE IF EXISTS gymdb;
CREATE DATABASE gymdb;
USE gymdb;

CREATE TABLE instructor (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    phone VARCHAR(20)
);

CREATE TABLE workout_class (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    weekday       VARCHAR(10)  NOT NULL,
    start_time    TIME         NOT NULL,
    max_spots     INT          NOT NULL CHECK (max_spots > 0),
    instructor_id INT          NOT NULL,
    FOREIGN KEY (instructor_id) REFERENCES instructor(id)
);

-- VG
CREATE TABLE member (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE booking (
    member_id        INT NOT NULL,
    workout_class_id INT NOT NULL,
    PRIMARY KEY (member_id, workout_class_id),
    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    FOREIGN KEY (workout_class_id) REFERENCES workout_class(id) ON DELETE CASCADE
);

-- Testdata
INSERT INTO instructor (name, phone) VALUES
    ('Anna Berg', '070-1111111'),
    ('Erik Lund', '070-2222222'),
    ('Sara Holm', '070-3333333'); -- utan pass

INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES
    ('Yoga',     'MONDAY',    '07:00', 20, 1),
    ('Spinning', 'MONDAY',    '18:00', 15, 2),
    ('Pilates',  'WEDNESDAY', '12:00', 12, 1),
    ('Boxning',  'FRIDAY',    '17:30', 10, 2);

INSERT INTO member (name, email) VALUES
    ('Lisa Ek',   'lisa@mail.se'),
    ('Omar Ali',  'omar@mail.se'),
    ('Karin Sjo', 'karin@mail.se');

INSERT INTO booking (member_id, workout_class_id) VALUES
    (1,1),(1,2),(2,1),(2,3),(3,1),(3,4);