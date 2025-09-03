package com.app.employee.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employees", indexes = {
    @Index(name = "idx_employees_email", columnList = "email", unique = true),
    @Index(name = "idx_employees_status", columnList = "status"),
    @Index(name = "idx_employees_department", columnList = "department")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(callSuper = false)
public class Employee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "employee_seq")
    @SequenceGenerator(name = "employee_seq", sequenceName = "employee_seq", allocationSize = 1)
    @Column(name = "employee_id")
    private Long employeeId;
    
    @Column(name = "employee_uuid", unique = true, length = 36)
    private String employeeUuid;
    
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;
    
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;
    
    @Column(name = "position_title", nullable = false, length = 100)
    private String positionTitle;
    
    @Column(name = "department", nullable = false, length = 100)
    private String department;
    
    @Column(name = "hire_date")
    @Builder.Default
    private LocalDate hireDate = LocalDate.now();
    
    @Column(name = "salary", precision = 10, scale = 2)
    private BigDecimal salary;
    
    @Column(name = "status", length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EmployeeStatus status = EmployeeStatus.ACTIVE;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "created_date")
    private LocalDateTime createdDate;
    
    @Column(name = "modified_by", length = 100)
    private String modifiedBy;
    
    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;
    
    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
        if (createdBy == null) {
            createdBy = "system";
        }
        if (hireDate == null) {
            hireDate = LocalDate.now();
        }
        if (status == null) {
            status = EmployeeStatus.ACTIVE;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
        if (modifiedBy == null) {
            modifiedBy = "system";
        }
    }
    
    public enum EmployeeStatus {
        ACTIVE, INACTIVE, TERMINATED, SUSPENDED
    }
    
    // Helper methods
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public boolean isActive() {
        return EmployeeStatus.ACTIVE.equals(status);
    }
}