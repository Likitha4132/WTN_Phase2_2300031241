USE student_service_db;
 SELECT id, student_name, department, email, marks FROM student_records;
 USE course_service_db;
 SELECT id, course_name, credits FROM course_records;
 USE marks_service_db;
 SELECT student_id, course_id, marks FROM mark_records;
 SELECT student_id, student_name, event_type FROM registration_event;

