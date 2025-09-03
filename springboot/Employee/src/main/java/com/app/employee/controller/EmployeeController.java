package com.app.employee.controller;

import com.app.employee.dto.request.EmployeeCreateRequest;
import com.app.employee.dto.request.EmployeeUpdateRequest;
import com.app.employee.dto.response.ApiResponse;
import com.app.employee.dto.response.EmployeeResponse;
import com.app.employee.service.EmployeeService;
import com.app.employee.utils.IpAddressUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Employee Management", description = "Employee CRUD operations for RRHH system")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {
    
    private final EmployeeService employeeService;
    private final IpAddressUtil ipAddressUtil;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new employee", description = "Creates a new employee record in RRHH system")
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeCreateRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Creating new employee with email: {}", request.getEmail());
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        EmployeeResponse employee = employeeService.createEmployee(request, userId, ipAddress);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<EmployeeResponse>builder()
                        .success(true)
                        .message("Employee created successfully")
                        .data(employee)
                        .build());
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update employee", description = "Updates an existing employee record")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeUpdateRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Updating employee with id: {}", id);
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        EmployeeResponse employee = employeeService.updateEmployee(id, request, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<EmployeeResponse>builder()
                .success(true)
                .message("Employee updated successfully")
                .data(employee)
                .build());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get employee by ID", description = "Retrieves an employee by their ID")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Fetching employee with id: {}", id);
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        EmployeeResponse employee = employeeService.getEmployeeById(id, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<EmployeeResponse>builder()
                .success(true)
                .message("Employee retrieved successfully")
                .data(employee)
                .build());
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get all employees", description = "Retrieves all active employees with pagination")
    public ResponseEntity<ApiResponse<Page<EmployeeResponse>>> getAllEmployees(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "employeeId") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "ASC") String sortDirection,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Fetching all employees - page: {}, size: {}", page, size);
        String userId = authentication != null ? authentication.getName() : "anonymous";
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("DESC") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<EmployeeResponse> employees = employeeService.getAllEmployees(pageable, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<Page<EmployeeResponse>>builder()
                .success(true)
                .message("Employees retrieved successfully")
                .data(employees)
                .build());
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Search employees", description = "Search active employees by name, email, position or department")
    public ResponseEntity<ApiResponse<Page<EmployeeResponse>>> searchEmployees(
            @Parameter(description = "Search term") @RequestParam String query,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Searching employees with query: {}", query);
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<EmployeeResponse> employees = employeeService.searchEmployees(query, pageable, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<Page<EmployeeResponse>>builder()
                .success(true)
                .message("Search completed successfully")
                .data(employees)
                .build());
    }
    
    @GetMapping("/department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get employees by department", description = "Retrieves all active employees from a specific department")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getEmployeesByDepartment(
            @PathVariable String department,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Fetching employees from department: {}", department);
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        List<EmployeeResponse> employees = employeeService.getEmployeesByDepartment(department, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<List<EmployeeResponse>>builder()
                .success(true)
                .message("Employees from department retrieved successfully")
                .data(employees)
                .build());
    }
    
    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get active employee count", description = "Returns the total count of active employees")
    public ResponseEntity<ApiResponse<Long>> getActiveEmployeeCount() {
        
        log.info("Fetching active employee count");
        Long count = employeeService.getActiveEmployeeCount();
        
        return ResponseEntity.ok(ApiResponse.<Long>builder()
                .success(true)
                .message("Active employee count retrieved successfully")
                .data(count)
                .build());
    }
    
    @GetMapping("/departments")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get all departments", description = "Returns list of unique departments from active employees")
    public ResponseEntity<ApiResponse<List<String>>> getAllDepartments() {
        
        log.info("Fetching all departments");
        
        List<String> departments = employeeService.getAllDepartments();
        
        return ResponseEntity.ok(ApiResponse.<List<String>>builder()
                .success(true)
                .message("Departments retrieved successfully")
                .data(departments)
                .build());
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete employee", description = "Soft delete - changes employee status to TERMINATED")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Deleting employee with id: {}", id);
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        employeeService.deleteEmployee(id, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Employee deleted successfully")
                .build());
    }
    
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate employee", description = "Changes employee status to INACTIVE")
    public ResponseEntity<ApiResponse<Void>> deactivateEmployee(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Deactivating employee with id: {}", id);
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        employeeService.deactivateEmployee(id, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Employee deactivated successfully")
                .build());
    }
    
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate employee", description = "Changes employee status to ACTIVE")
    public ResponseEntity<ApiResponse<Void>> activateEmployee(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        log.info("Activating employee with id: {}", id);
        String userId = authentication.getName();
        String ipAddress = ipAddressUtil.getClientIp(httpRequest);
        
        employeeService.activateEmployee(id, userId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Employee activated successfully")
                .build());
    }
    
    @GetMapping("/check-email")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Check email availability", description = "Checks if an email is already in use")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @RequestParam String email) {
        
        boolean exists = employeeService.existsByEmail(email);
        
        return ResponseEntity.ok(ApiResponse.<Boolean>builder()
                .success(true)
                .message(exists ? "Email already exists" : "Email is available")
                .data(!exists)
                .build());
    }
}