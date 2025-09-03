-- Insert sample employees
INSERT INTO EMPLOYEES (
    id, first_name, last_name, email, phone, document_type, document_number,
    position, salary, hire_date, status, is_active, created_by
) VALUES (
    EMPLOYEE_SEQ.NEXTVAL, 'Juan', 'Pérez', 'juan.perez@company.com', '+51987654321', 
    'DNI', '12345678', 'Software Developer', 5000.00, DATE '2023-01-15', 'ACTIVE', 1, 'system'
);

INSERT INTO EMPLOYEES (
    id, first_name, last_name, email, phone, document_type, document_number,
    position, salary, hire_date, status, is_active, created_by
) VALUES (
    EMPLOYEE_SEQ.NEXTVAL, 'María', 'González', 'maria.gonzalez@company.com', '+51987654322', 
    'DNI', '87654321', 'Senior Developer', 7500.00, DATE '2022-06-01', 'ACTIVE', 1, 'system'
);

INSERT INTO EMPLOYEES (
    id, first_name, last_name, email, phone, document_type, document_number,
    position, salary, hire_date, status, is_active, created_by
) VALUES (
    EMPLOYEE_SEQ.NEXTVAL, 'Carlos', 'López', 'carlos.lopez@company.com', '+51987654323', 
    'DNI', '11223344', 'Tech Lead', 9000.00, DATE '2021-03-10', 'ACTIVE', 1, 'system'
);

-- Insert sample skills
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (1, 'Java');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (1, 'Spring Boot');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (1, 'Oracle');

INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (2, 'Java');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (2, 'React');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (2, 'Angular');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (2, 'PostgreSQL');

INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (3, 'Java');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (3, 'Spring Boot');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (3, 'Microservices');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (3, 'AWS');
INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) VALUES (3, 'Docker');

COMMIT;