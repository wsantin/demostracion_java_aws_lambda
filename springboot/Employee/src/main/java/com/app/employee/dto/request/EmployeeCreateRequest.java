package com.app.employee.dto.request;

import com.app.employee.entity.Employee;
import com.app.employee.validation.XSSValidation;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeCreateRequest {
    
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    @XSSValidation
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    @XSSValidation
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;
    
    @NotBlank(message = "Position title is required")
    @Size(min = 2, max = 100, message = "Position title must be between 2 and 100 characters")
    @XSSValidation
    private String positionTitle;
    
    @NotBlank(message = "Department is required")
    @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
    @XSSValidation
    private String department;
    
    @PastOrPresent(message = "Hire date cannot be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be positive")
    @DecimalMax(value = "99999999.99", message = "Salary exceeds maximum allowed")
    private BigDecimal salary;
    
    private Employee.EmployeeStatus status;
}