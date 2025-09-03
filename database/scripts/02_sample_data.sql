-- Sample Data for Testing
-- Connect as application user
CONNECT rrhh_user/qS9GVvw6GMVJE97vj7@localhost:1521/XEPDB1;

-- Insert sample employees
INSERT INTO employees (employee_uuid, first_name, last_name, email, position_title, department, salary, status) VALUES
    (SYS_GUID(), 'John', 'Doe', 'john.doe@postular.com', 'Software Engineer', 'Technology', 75000.00, 'ACTIVE');

INSERT INTO employees (employee_uuid, first_name, last_name, email, position_title, department, salary, status) VALUES
    (SYS_GUID(), 'Jane', 'Smith', 'jane.smith@postular.com', 'Product Manager', 'Product', 85000.00, 'ACTIVE');

INSERT INTO employees (employee_uuid, first_name, last_name, email, position_title, department, salary, status) VALUES
    (SYS_GUID(), 'Bob', 'Johnson', 'bob.johnson@postular.com', 'DevOps Engineer', 'Technology', 80000.00, 'ACTIVE');

INSERT INTO employees (employee_uuid, first_name, last_name, email, position_title, department, salary, status) VALUES
    (SYS_GUID(), 'Alice', 'Brown', 'alice.brown@postular.com', 'UX Designer', 'Design', 70000.00, 'ACTIVE');

INSERT INTO employees (employee_uuid, first_name, last_name, email, position_title, department, salary, status) VALUES
    (SYS_GUID(), 'Charlie', 'Wilson', 'charlie.wilson@postular.com', 'Data Analyst', 'Analytics', 65000.00, 'ACTIVE');

COMMIT;

-- Verify data insertion
SELECT 
    employee_id,
    first_name || ' ' || last_name AS full_name,
    email,
    position_title,
    department,
    status,
    TO_CHAR(created_date, 'YYYY-MM-DD HH24:MI:SS') as created
FROM employees
ORDER BY employee_id;

-- Show record counts
SELECT 
    'EMPLOYEES' as table_name, 
    COUNT(*) as record_count 
FROM employees
