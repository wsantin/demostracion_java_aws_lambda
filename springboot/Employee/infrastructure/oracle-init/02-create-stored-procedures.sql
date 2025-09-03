-- Stored procedure to create an employee
CREATE OR REPLACE PROCEDURE SP_CREATE_EMPLOYEE (
    p_first_name IN VARCHAR2,
    p_last_name IN VARCHAR2,
    p_email IN VARCHAR2,
    p_phone IN VARCHAR2,
    p_document_type IN VARCHAR2,
    p_document_number IN VARCHAR2,
    p_position IN VARCHAR2,
    p_salary IN NUMBER,
    p_hire_date IN DATE,
    p_status IN VARCHAR2,
    p_created_by IN VARCHAR2,
    o_employee_id OUT NUMBER,
    o_result OUT VARCHAR2
) AS
BEGIN
    -- Get next sequence value
    SELECT EMPLOYEE_SEQ.NEXTVAL INTO o_employee_id FROM DUAL;
    
    -- Insert employee
    INSERT INTO EMPLOYEES (
        id, first_name, last_name, email, phone, document_type, 
        document_number, position, salary, hire_date, status, 
        is_active, created_at, updated_at, created_by, version
    ) VALUES (
        o_employee_id, p_first_name, p_last_name, p_email, p_phone, p_document_type,
        p_document_number, p_position, p_salary, p_hire_date, p_status,
        1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, p_created_by, 0
    );
    
    o_result := 'SUCCESS';
    COMMIT;
    
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        ROLLBACK;
        o_result := 'ERROR: Duplicate email or document number';
    WHEN OTHERS THEN
        ROLLBACK;
        o_result := 'ERROR: ' || SQLERRM;
END SP_CREATE_EMPLOYEE;
/

-- Stored procedure to update an employee
CREATE OR REPLACE PROCEDURE SP_UPDATE_EMPLOYEE (
    p_employee_id IN NUMBER,
    p_first_name IN VARCHAR2,
    p_last_name IN VARCHAR2,
    p_email IN VARCHAR2,
    p_phone IN VARCHAR2,
    p_position IN VARCHAR2,
    p_salary IN NUMBER,
    p_status IN VARCHAR2,
    p_updated_by IN VARCHAR2,
    p_version IN NUMBER,
    o_result OUT VARCHAR2
) AS
    v_count NUMBER;
BEGIN
    -- Check if employee exists with correct version (optimistic locking)
    SELECT COUNT(*) INTO v_count 
    FROM EMPLOYEES 
    WHERE id = p_employee_id AND version = p_version;
    
    IF v_count = 0 THEN
        o_result := 'ERROR: Employee not found or version mismatch';
        RETURN;
    END IF;
    
    -- Update employee
    UPDATE EMPLOYEES SET
        first_name = p_first_name,
        last_name = p_last_name,
        email = p_email,
        phone = p_phone,
        position = p_position,
        salary = p_salary,
        status = p_status,
        updated_at = CURRENT_TIMESTAMP,
        updated_by = p_updated_by,
        version = version + 1
    WHERE id = p_employee_id AND version = p_version;
    
    o_result := 'SUCCESS';
    COMMIT;
    
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        ROLLBACK;
        o_result := 'ERROR: Duplicate email';
    WHEN OTHERS THEN
        ROLLBACK;
        o_result := 'ERROR: ' || SQLERRM;
END SP_UPDATE_EMPLOYEE;
/

-- Stored procedure to get an employee by ID
CREATE OR REPLACE PROCEDURE SP_GET_EMPLOYEE_BY_ID (
    p_employee_id IN NUMBER,
    o_employee_cursor OUT SYS_REFCURSOR
) AS
BEGIN
    OPEN o_employee_cursor FOR
        SELECT id, first_name, last_name, email, phone, document_type,
               document_number, position, salary, hire_date, status,
               is_active, created_at, updated_at, created_by, updated_by, version
        FROM EMPLOYEES
        WHERE id = p_employee_id AND is_active = 1;
END SP_GET_EMPLOYEE_BY_ID;
/

-- Stored procedure to get all employees with pagination
CREATE OR REPLACE PROCEDURE SP_GET_ALL_EMPLOYEES (
    p_page IN NUMBER DEFAULT 1,
    p_size IN NUMBER DEFAULT 10,
    o_employees_cursor OUT SYS_REFCURSOR,
    o_total_count OUT NUMBER
) AS
    v_offset NUMBER;
BEGIN
    -- Calculate offset
    v_offset := (p_page - 1) * p_size;
    
    -- Get total count
    SELECT COUNT(*) INTO o_total_count 
    FROM EMPLOYEES 
    WHERE is_active = 1;
    
    -- Get employees with pagination
    OPEN o_employees_cursor FOR
        SELECT * FROM (
            SELECT ROWNUM rn, e.* FROM (
                SELECT id, first_name, last_name, email, phone, document_type,
                       document_number, position, salary, hire_date, status,
                       is_active, created_at, updated_at, created_by, updated_by, version
                FROM EMPLOYEES
                WHERE is_active = 1
                ORDER BY created_at DESC
            ) e
            WHERE ROWNUM <= (v_offset + p_size)
        ) WHERE rn > v_offset;
END SP_GET_ALL_EMPLOYEES;
/

-- Stored procedure to soft delete an employee
CREATE OR REPLACE PROCEDURE SP_DELETE_EMPLOYEE (
    p_employee_id IN NUMBER,
    p_updated_by IN VARCHAR2,
    o_result OUT VARCHAR2
) AS
    v_count NUMBER;
BEGIN
    -- Check if employee exists
    SELECT COUNT(*) INTO v_count 
    FROM EMPLOYEES 
    WHERE id = p_employee_id AND is_active = 1;
    
    IF v_count = 0 THEN
        o_result := 'ERROR: Employee not found';
        RETURN;
    END IF;
    
    -- Soft delete employee
    UPDATE EMPLOYEES SET
        is_active = 0,
        updated_at = CURRENT_TIMESTAMP,
        updated_by = p_updated_by,
        version = version + 1
    WHERE id = p_employee_id;
    
    -- Delete employee skills
    DELETE FROM EMPLOYEE_SKILLS WHERE employee_id = p_employee_id;
    
    o_result := 'SUCCESS';
    COMMIT;
    
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        o_result := 'ERROR: ' || SQLERRM;
END SP_DELETE_EMPLOYEE;
/

-- Stored procedure to add employee skill
CREATE OR REPLACE PROCEDURE SP_ADD_EMPLOYEE_SKILL (
    p_employee_id IN NUMBER,
    p_skill IN VARCHAR2,
    o_result OUT VARCHAR2
) AS
    v_count NUMBER;
BEGIN
    -- Check if employee exists
    SELECT COUNT(*) INTO v_count 
    FROM EMPLOYEES 
    WHERE id = p_employee_id AND is_active = 1;
    
    IF v_count = 0 THEN
        o_result := 'ERROR: Employee not found';
        RETURN;
    END IF;
    
    -- Insert skill
    INSERT INTO EMPLOYEE_SKILLS (employee_id, skill) 
    VALUES (p_employee_id, p_skill);
    
    o_result := 'SUCCESS';
    COMMIT;
    
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        o_result := 'ERROR: Skill already exists for this employee';
    WHEN OTHERS THEN
        ROLLBACK;
        o_result := 'ERROR: ' || SQLERRM;
END SP_ADD_EMPLOYEE_SKILL;
/

-- Stored procedure to get employee skills
CREATE OR REPLACE PROCEDURE SP_GET_EMPLOYEE_SKILLS (
    p_employee_id IN NUMBER,
    o_skills_cursor OUT SYS_REFCURSOR
) AS
BEGIN
    OPEN o_skills_cursor FOR
        SELECT skill
        FROM EMPLOYEE_SKILLS
        WHERE employee_id = p_employee_id
        ORDER BY skill;
END SP_GET_EMPLOYEE_SKILLS;
/

-- Stored procedure to remove employee skill
CREATE OR REPLACE PROCEDURE SP_REMOVE_EMPLOYEE_SKILL (
    p_employee_id IN NUMBER,
    p_skill IN VARCHAR2,
    o_result OUT VARCHAR2
) AS
BEGIN
    DELETE FROM EMPLOYEE_SKILLS 
    WHERE employee_id = p_employee_id AND skill = p_skill;
    
    IF SQL%ROWCOUNT = 0 THEN
        o_result := 'ERROR: Skill not found for this employee';
    ELSE
        o_result := 'SUCCESS';
    END IF;
    
    COMMIT;
    
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        o_result := 'ERROR: ' || SQLERRM;
END SP_REMOVE_EMPLOYEE_SKILL;
/