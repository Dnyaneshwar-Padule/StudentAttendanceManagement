INSERT INTO Departments (department_name)
VALUES
    ('Mechanical Engineering'),
    ('Civil Engineering'),
    ('Automobile Engineering'),
    ('Electrical Engineering'),
    ('Computer Engineering'),
    ('Electronics and Telecommunication Engineering'),
    ('Industrial Electronics Engineering'),
    ('Production Technology'),
    ('Information Technology'),
    ('Chemical Engineering'),
    ('Textile Technology'),
    ('Artificial Intelligence and Machine Learning');

    
CREATE OR REPLACE FUNCTION insert_class_records_for_departments()
RETURNS void AS $$
DECLARE
    dept_record RECORD;
    year_label TEXT;
    year_array TEXT[] := ARRAY['FY', 'SY', 'TY'];
BEGIN
    FOR dept_record IN SELECT department_id, department_name FROM departments LOOP
        FOREACH year_label IN ARRAY year_array LOOP
            INSERT INTO classes (class_name, department_id, created_at)
            VALUES (
                year_label || ' - ' || dept_record.department_name,
                dept_record.department_id,
                CURRENT_TIMESTAMP
            );
        END LOOP;
    END LOOP;
END;
$$ LANGUAGE plpgsql;


SELECT insert_class_records_for_departments();


    
    