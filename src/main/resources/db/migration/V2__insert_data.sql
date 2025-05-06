INSERT INTO university.persons (first_name, last_name, email, role, password)
VALUES
('John', 'Doe', 'johndoe@example.com', 'STUDENT', '{noop}password123'),
('Jane', 'Smith', 'janesmith@example.com', 'TEACHER', '{noop}password123'),
('Alice', 'Johnson', 'alicejohnson@example.com', 'STUDENT', 'password123'),
('Bob', 'Brown', 'bobbrown@example.com', 'TEACHER', 'password123'),
('Charlie', 'Davis', 'charliedavis@example.com', 'STUDENT', 'password123'),
('Joel', 'Dock', 'joeldock@example.com', 'STUDENT', 'password123'),
('Janis', 'Swift', 'janisswift@example.com', 'STUDENT', 'password123'),
('Ali', 'John', 'alijohn@example.com', 'STUDENT', 'password123'),
('Bobi', 'Borrow', 'bobiborrow@example.com', 'STUDENT', 'password123'),
('Charly', 'Chaplin', 'charlychaplin@example.com', 'STUDENT', 'password123'),
('Jack', 'Post', 'jackpost@example.com', 'TEACHER', 'password123'),
('Alisa', 'Tulo', 'alisatulo@example.com', 'TEACHER', 'password123'),
('Karl', 'Mood', 'mood@example.com', 'ADMIN', '{noop}d123');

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