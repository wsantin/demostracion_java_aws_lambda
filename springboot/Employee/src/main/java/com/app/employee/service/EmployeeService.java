package com.app.employee.service;

import com.app.employee.dto.request.EmployeeCreateRequest;
import com.app.employee.dto.request.EmployeeUpdateRequest;
import com.app.employee.dto.response.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {
    
    EmployeeResponse createEmployee(EmployeeCreateRequest request, String userId, String ipAddress);
    
    EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request, String userId, String ipAddress);
    
    EmployeeResponse getEmployeeById(Long id, String userId, String ipAddress);
    
    Page<EmployeeResponse> getAllEmployees(Pageable pageable, String userId, String ipAddress);
    
    Page<EmployeeResponse> searchEmployees(String searchTerm, Pageable pageable, String userId, String ipAddress);
    
    List<EmployeeResponse> getEmployeesByDepartment(String department, String userId, String ipAddress);
    
    void deleteEmployee(Long id, String userId, String ipAddress);
    
    void deactivateEmployee(Long id, String userId, String ipAddress);
    
    void activateEmployee(Long id, String userId, String ipAddress);
    
    boolean existsByEmail(String email);
    
    boolean existsByDocumentNumber(String documentNumber);
    
    Long getActiveEmployeeCount();
    
    List<String> getAllDepartments();
}