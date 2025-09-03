-- Create sequence for employees
CREATE SEQUENCE EMPLOYEE_SEQ START WITH 1 INCREMENT BY 1;

-- Create employees table (simplified)
CREATE TABLE EMPLOYEES (
    id NUMBER(19) NOT NULL,
    first_name VARCHAR2(100) NOT NULL,
    last_name VARCHAR2(100) NOT NULL,
    email VARCHAR2(255) NOT NULL,
    phone VARCHAR2(20),
    document_type VARCHAR2(20) NOT NULL,
    document_number VARCHAR2(50) NOT NULL,
    position VARCHAR2(100) NOT NULL,
    salary NUMBER(15,2),
    hire_date DATE NOT NULL,
    status VARCHAR2(20) NOT NULL,
    is_active NUMBER(1) DEFAULT 1 NOT NULL,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR2(100),
    updated_by VARCHAR2(100),
    version NUMBER(19) DEFAULT 0,
    CONSTRAINT pk_employees PRIMARY KEY (id),
    CONSTRAINT uq_employees_email UNIQUE (email),
    CONSTRAINT uq_employees_document UNIQUE (document_number),
    CONSTRAINT chk_employees_document_type CHECK (document_type IN ('DNI', 'PASSPORT', 'FOREIGN_ID', 'RUC')),
    CONSTRAINT chk_employees_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'ON_LEAVE', 'TERMINATED'))
);

-- Create employee skills table
CREATE TABLE EMPLOYEE_SKILLS (
    employee_id NUMBER(19) NOT NULL,
    skill VARCHAR2(100) NOT NULL,
    CONSTRAINT pk_employee_skills PRIMARY KEY (employee_id, skill),
    CONSTRAINT fk_employee_skills_employee FOREIGN KEY (employee_id) REFERENCES EMPLOYEES(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_employee_email ON EMPLOYEES(email);
CREATE INDEX idx_employee_document ON EMPLOYEES(document_number);
CREATE INDEX idx_employee_status ON EMPLOYEES(status);
CREATE INDEX idx_employee_name ON EMPLOYEES(first_name, last_name);
CREATE INDEX idx_employee_hire_date ON EMPLOYEES(hire_date);
CREATE INDEX idx_employee_skills_employee ON EMPLOYEE_SKILLS(employee_id);
CREATE INDEX idx_employee_skills_skill ON EMPLOYEE_SKILLS(skill);

COMMIT;