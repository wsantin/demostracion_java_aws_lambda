package com.app.employee.dto.response;

import com.app.employee.entity.Employee;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmployeeResponse {
    
    private Long employeeId;
    private String employeeUuid;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String positionTitle;
    private String department;
    private LocalDate hireDate;
    private BigDecimal salary;
    private Employee.EmployeeStatus status;
    private String createdBy;
    private LocalDateTime createdDate;
    private String modifiedBy;
    private LocalDateTime modifiedDate;
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public boolean isActive() {
        return Employee.EmployeeStatus.ACTIVE.equals(status);
    }
}