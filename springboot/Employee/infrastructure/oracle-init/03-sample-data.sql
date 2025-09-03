-- Sample data for testing
DECLARE
    v_employee_id NUMBER;
    v_result VARCHAR2(100);
BEGIN
    -- Create sample employee 1
    SP_CREATE_EMPLOYEE(
        'Juan',
        'Pérez',
        'juan.perez@company.com',
        '+51987654321',
        'DNI',
        '12345678',
        'Software Developer',
        5000.00,
        SYSDATE,
        'ACTIVE',
        'SYSTEM',
        v_employee_id,
        v_result
    );
    
    -- Add skills for employee 1
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Java', v_result);
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Spring Boot', v_result);
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Oracle', v_result);
    
    -- Create sample employee 2
    SP_CREATE_EMPLOYEE(
        'María',
        'González',
        'maria.gonzalez@company.com',
        '+51987654322',
        'DNI',
        '87654321',
        'Data Analyst',
        4500.00,
        SYSDATE - 30,
        'ACTIVE',
        'SYSTEM',
        v_employee_id,
        v_result
    );
    
    -- Add skills for employee 2
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'SQL', v_result);
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Python', v_result);
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Data Analysis', v_result);
    
    -- Create sample employee 3
    SP_CREATE_EMPLOYEE(
        'Carlos',
        'Rodriguez',
        'carlos.rodriguez@company.com',
        '+51987654323',
        'PASSPORT',
        'A1234567',
        'Project Manager',
        6000.00,
        SYSDATE - 60,
        'ACTIVE',
        'SYSTEM',
        v_employee_id,
        v_result
    );
    
    -- Add skills for employee 3
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Project Management', v_result);
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Agile', v_result);
    SP_ADD_EMPLOYEE_SKILL(v_employee_id, 'Leadership', v_result);
    
    COMMIT;
END;
/