INSERT INTO university.persons (first_name, last_name, email, role, password)
VALUES
('John', 'Doe', 'johndoe@example.com', 'STUDENT', '{bcrypt}$2a$10$zIfznvIhDBabRalWlf7cRe34Lxwv7Kkv3Rs215Bq1Y62UfKjA1RgS'),
('Jane', 'Smith', 'janesmith@example.com', 'TEACHER', '{bcrypt}$2a$10$/S/1vPdUIhWmX/dWHT/hxOL1NobCKsHsGc8UpMVpXMSHmD/xFQGqa'),
('Alice', 'Johnson', 'alicejohnson@example.com', 'STUDENT', '{bcrypt}$2a$10$WIXnJNvwSXzA9JIH/aSYee/qmizujG/vTHYXg8Y4b2VQIUvFoVI2W'),
('Bob', 'Brown', 'bobbrown@example.com', 'TEACHER', '{bcrypt}$2a$10$Qso4JUtCO04tAmv9H72B9.61Zj7oJQNIIdNyooAU80D7iPI7pHk42'),
('Charlie', 'Davis', 'charliedavis@example.com', 'STUDENT', '{bcrypt}$2a$10$oThQSti7mi8NkR8ewUoUi.y534iCutRu.4509yyyXdu0Fb97i7VwG'),
('Joel', 'Dock', 'joeldock@example.com', 'STUDENT', '{bcrypt}$2a$10$FBiCX9mbWZt/V5NeYIu0F.PGC7ShRpDMVYFiVm9N4LENt7psv5yvu'),
('Janis', 'Swift', 'janisswift@example.com', 'STUDENT', '{bcrypt}$2a$10$M3bZvM5haA0ys9BWp7zNyuuEXn7gx0SqL70dnCuCIQpdS8ydlhA4O'),
('Ali', 'John', 'alijohn@example.com', 'STUDENT', '{bcrypt}$2a$10$yogeUkEMf1.MiMY.miOMZOuL2NY0ltfEpmPDuSAyR.G8nPFuGoFIy'),
('Bobi', 'Borrow', 'bobiborrow@example.com', 'STUDENT', '{bcrypt}$2a$10$ljylt/EVECeRiK4aCzjR0uEIeR85miLYRp4Kl2jrG6ur/XjQm6JdG'),
('Charly', 'Chaplin', 'charlychaplin@example.com', 'STUDENT', '{bcrypt}$2a$10$DXKrmCjdrfRQvFzAgFZL1OVJYJ27ikfe/bBLOO4TYqiEEW7uMpcDy'),
('Jack', 'Post', 'jackpost@example.com', 'TEACHER', '{bcrypt}$2a$10$m0owBd.E7ck3R0XHY8C/MOQU5Mm8Ni/q.QluskEWiwjkMOei4wR.2'),
('Alisa', 'Tulo', 'alisatulo@example.com', 'TEACHER', '{bcrypt}$2a$10$Q8Rnp.JOiH25vUwyRXFBGOFO7nUltuu9yQSJthNAFu8lRZlErjpvq'),
('Karl', 'Mood', 'mood@example.com', 'ADMIN', '{bcrypt}$2a$10$QgQ.vJxJhxFJAI29VKWNXOwM.MePhd8Qc6iQfFPAgY2ZpSZmFU90O');

INSERT INTO university.faculties (name)
VALUES
('Engineering'),
('Mathematics'),
('Physics'),
('Computer Science'),
('Chemistry');

INSERT INTO university.groups (name, faculty_id)
VALUES
('EN-11', 1),
('MA-32', 2),
('PH-06', 3),
('CS-42', 4),
('CH-10', 5);

INSERT INTO university.students (student_id, group_id)
VALUES
(1, 1),
(3, 2),
(5, 3),
(6, 1),
(7, 1),
(8, 2),
(9, 1),
(10, 2);

INSERT INTO university.classrooms (name, floor)
VALUES
('B101', 1),
('B102', 1),
('C201', 2),
('C202', 2),
('C301', 3),
('D401', 4);

INSERT INTO university.teachers (teacher_id, degree)
VALUES
(2, 'Professor'),
(4, 'Doctor of Science'),
(11, 'Professor'),
(12, 'Doctor of Science');

INSERT INTO university.courses (name, description)
VALUES
('Computer Science', 'The study of algorithms, computing systems, and data processing'),
('Physics', 'Basic principles of mechanics and thermodynamics'),
('Programming', 'Introduction to programming concepts using Java');

INSERT INTO university.lessons (type, start_time, end_time, teacher_id, classroom_id, course_id)
VALUES
('LECTURE', '2025-04-22 08:00:00', '2025-04-22 09:30:00', 2, 1, 1),
('LAB', '2025-04-22 10:00:00', '2025-04-22 11:30:00', 4, 2, 2),
('LECTURE', '2025-04-22 12:00:00', '2025-04-22 13:30:00', 2, 4, 3),
('LECTURE', '2025-04-22 14:00:00', '2025-04-22 15:30:00', 2, 3, 3),
('LAB', '2025-04-22 15:45:00', '2025-04-22 17:00:00', 4, 2, 1);

INSERT INTO university.teachers_courses (teacher_id, course_id)
VALUES
(2, 1),
(4, 2);

INSERT INTO university.teachers_lessons (teacher_id, lesson_id)
VALUES
(2, 1),
(4, 2),
(2, 3),
(2, 4),
(4, 5);

INSERT INTO university.groups_courses (group_id, course_id)
VALUES
(1, 1),
(2, 2),
(4, 3);

INSERT INTO university.groups_lessons (group_id, lesson_id)
VALUES
(1, 1),
(2, 2),
(4, 3);