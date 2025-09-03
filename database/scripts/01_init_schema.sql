-- Initial Database Setup for Postular System - RRHH Schema
-- This script creates the RRHH schema for employee management

-- Switch to PDB for local user creation
ALTER SESSION SET CONTAINER = XEPDB1;

-- Create RRHH schema user (local user in PDB)
CREATE USER rrhh_user IDENTIFIED BY qS9GVvw6GMVJE97vj7;
GRANT CONNECT, RESOURCE TO rrhh_user;
GRANT CREATE VIEW TO rrhh_user;
GRANT CREATE SEQUENCE TO rrhh_user;
GRANT CREATE SYNONYM TO rrhh_user;
GRANT CREATE PROCEDURE TO rrhh_user;

-- Grant additional privileges
GRANT UNLIMITED TABLESPACE TO rrhh_user;

-- Connect as RRHH user to PDB
CONNECT rrhh_user/qS9GVvw6GMVJE97vj7@localhost:1521/XEPDB1;

-- Create sequences
CREATE SEQUENCE employee_seq START WITH 1 INCREMENT BY 1;

-- Create main tables
CREATE TABLE employees (
    employee_id NUMBER DEFAULT employee_seq.NEXTVAL PRIMARY KEY,
    employee_uuid VARCHAR2(36) UNIQUE NOT NULL,
    first_name VARCHAR2(100) NOT NULL,
    last_name VARCHAR2(100) NOT NULL,
    email VARCHAR2(255) UNIQUE NOT NULL,
    position_title VARCHAR2(100) NOT NULL,
    department VARCHAR2(100) NOT NULL,
    hire_date DATE DEFAULT SYSDATE,
    salary NUMBER(10,2),
    status VARCHAR2(20) DEFAULT 'ACTIVE',
    created_by VARCHAR2(100) DEFAULT USER,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_by VARCHAR2(100),
    modified_date TIMESTAMP
);


-- Create indexes for performance
CREATE INDEX idx_employees_email ON employees(email);
CREATE INDEX idx_employees_status ON employees(status);
CREATE INDEX idx_employees_department ON employees(department);

-- Create constraints
ALTER TABLE employees ADD CONSTRAINT chk_employee_status 
    CHECK (status IN ('ACTIVE', 'INACTIVE', 'TERMINATED', 'SUSPENDED'));

ALTER TABLE employees ADD CONSTRAINT chk_employee_salary 
    CHECK (salary > 0);

-- Add comments
COMMENT ON TABLE employees IS 'Main employee information table';

COMMIT;

-- Show table creation status
SELECT table_name, status FROM user_tables ORDER BY table_name;