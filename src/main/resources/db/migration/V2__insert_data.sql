-- Insert into persons
INSERT INTO university.persons (first_name, last_name, email, role, password)
VALUES
('John', 'Doe', 'johndoe@example.com', 'STUDENT', 'password123'),
('Jane', 'Smith', 'janesmith@example.com', 'TEACHER', 'password123'),
('Alice', 'Johnson', 'alicejohnson@example.com', 'STUDENT', 'password123'),
('Bob', 'Brown', 'bobbrown@example.com', 'TEACHER', 'password123'),
('Charlie', 'Davis', 'charliedavis@example.com', 'STUDENT', 'password123');

-- Insert into faculties
INSERT INTO university.faculties (name)
VALUES
('Engineering'),
('Mathematics'),
('Physics'),
('Computer Science'),
('Chemistry');

-- Insert into groups
INSERT INTO university.groups (name, faculty_id)
VALUES
('ENG101', 1),
('MATH102', 2),
('PHYS103', 3),
('CS104', 4),
('CHEM105', 5);

-- Insert into students
INSERT INTO university.students (student_id, group_id)
VALUES
(1, 1),
(3, 2),
(5, 3);

-- Insert into classrooms
INSERT INTO university.classrooms (room_number, floor)
VALUES
(101, 1),
(102, 1),
(201, 2),
(202, 2),
(301, 3);

-- Insert into teachers
INSERT INTO university.teachers (teacher_id, degree)
VALUES
(2, 'PhD in Mathematics'),
(4, 'PhD in Physics');

-- Insert into lessons
INSERT INTO university.lessons (type, start_time, end_time, teacher_id, classroom_id)
VALUES
('Lecture', '08:00:00', '09:30:00', 2, 1),
('Lab', '10:00:00', '11:30:00', 4, 2),
('Lecture', '12:00:00', '13:30:00', 2, 4);

-- Insert into courses
INSERT INTO university.courses (name, description)
VALUES
('Calculus I', 'Introduction to differential and integral calculus'),
('Physics I', 'Basic principles of mechanics and thermodynamics'),
('Programming I', 'Introduction to programming concepts using Java');

-- Insert into teachers_courses
INSERT INTO university.teachers_courses (teacher_id, course_id)
VALUES
(2, 1),
(4, 2);

-- Insert into teachers_lessons
INSERT INTO university.teachers_lessons (teacher_id, lesson_id)
VALUES
(2, 1),
(4, 2);

-- Insert into groups_courses
INSERT INTO university.groups_courses (group_id, course_id)
VALUES
(1, 1),
(2, 2),
(4, 3);

-- Insert into groups_lessons
INSERT INTO university.groups_lessons (group_id, lesson_id)
VALUES
(1, 1),
(2, 2),
(4, 3);