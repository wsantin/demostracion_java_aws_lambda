-- Create employee skills table
CREATE TABLE EMPLOYEE_SKILLS (
    employee_id NUMBER(19) NOT NULL,
    skill VARCHAR2(100) NOT NULL,
    CONSTRAINT pk_employee_skills PRIMARY KEY (employee_id, skill),
    CONSTRAINT fk_employee_skills_employee FOREIGN KEY (employee_id) REFERENCES EMPLOYEES(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_employee_skills_employee ON EMPLOYEE_SKILLS(employee_id);
CREATE INDEX idx_employee_skills_skill ON EMPLOYEE_SKILLS(skill);

COMMIT;