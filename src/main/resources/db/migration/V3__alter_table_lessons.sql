ALTER TABLE university.lessons
ADD COLUMN course_id INT,
ADD CONSTRAINT fk_lessons_courses FOREIGN KEY (course_id) REFERENCES university.courses(course_id) ON DELETE SET NULL;