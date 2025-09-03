package com.app.employee.service.impl;

import com.app.employee.dto.request.EmployeeCreateRequest;
import com.app.employee.dto.request.EmployeeUpdateRequest;
import com.app.employee.dto.response.EmployeeResponse;
import com.app.employee.entity.Employee;
import com.app.employee.exception.DuplicateResourceException;
import com.app.employee.exception.ResourceNotFoundException;
import com.app.employee.mapper.EmployeeMapper;
import com.app.employee.repository.EmployeeRepository;
import com.app.employee.service.EmployeeService;
import com.app.employee.service.audit.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeServiceImpl implements EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;
    
    @Override
    @CacheEvict(value = "employees", allEntries = true)
    public EmployeeResponse createEmployee(EmployeeCreateRequest request, String userId, String ipAddress) {
        log.debug("Creating new employee with email: {}", request.getEmail());
        
        // Validate unique constraints
        if (existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee with email " + request.getEmail() + " already exists");
        }
        
        Employee employee = employeeMapper.toEntity(request);
        employee.setEmployeeUuid(UUID.randomUUID().toString());
        employee.setCreatedBy(userId);
        
        Employee savedEmployee = employeeRepository.save(employee);
        
        // Audit the creation
        Map<String, Object> employeeData = objectMapper.convertValue(savedEmployee, Map.class);
        auditService.auditEmployeeCreate(userId, userId, savedEmployee.getEmployeeId(), employeeData, ipAddress);
        
        log.info("Employee created successfully with id: {}", savedEmployee.getEmployeeId());
        return employeeMapper.toResponse(savedEmployee);
    }
    
    @Override
    @CacheEvict(value = "employees", allEntries = true)
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request, String userId, String ipAddress) {
        log.debug("Updating employee with id: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        // Capture old values for audit
        Map<String, Object> oldValues = objectMapper.convertValue(employee, Map.class);
        
        // Validate email uniqueness if changed
        if (request.getEmail() != null && !request.getEmail().equals(employee.getEmail())) {
            if (existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Employee with email " + request.getEmail() + " already exists");
            }
        }
        
        // Update employee
        employeeMapper.updateEmployeeFromRequest(employee, request);
        employee.setModifiedBy(userId);
        
        Employee updatedEmployee = employeeRepository.save(employee);
        
        // Audit the update
        Map<String, Object> newValues = objectMapper.convertValue(updatedEmployee, Map.class);
        auditService.auditEmployeeUpdate(userId, userId, id, oldValues, newValues, ipAddress);
        
        log.info("Employee updated successfully with id: {}", id);
        return employeeMapper.toResponse(updatedEmployee);
    }
    
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "employees", key = "#id")
    public EmployeeResponse getEmployeeById(Long id, String userId, String ipAddress) {
        log.debug("Fetching employee with id: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        // Audit the read operation
        auditService.auditEmployeeRead(userId, userId, id, ipAddress);
        
        return employeeMapper.toResponse(employee);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable, String userId, String ipAddress) {
        log.debug("Fetching all employees with pagination");
        
        Page<Employee> employeePage = employeeRepository.findAllActive(pageable);
        
        // Audit the read operation
        Map<String, Object> searchParams = new HashMap<>();
        searchParams.put("page", pageable.getPageNumber());
        searchParams.put("size", pageable.getPageSize());
        searchParams.put("totalElements", employeePage.getTotalElements());
        auditService.auditEmployeeList(userId, userId, searchParams, ipAddress);
        
        return employeePage.map(employeeMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchEmployees(String searchTerm, Pageable pageable, String userId, String ipAddress) {
        log.debug("Searching employees with term: {}", searchTerm);
        
        Page<Employee> employeePage = employeeRepository.searchActiveEmployees(searchTerm, pageable);
        
        // Audit the search operation
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("searchTerm", searchTerm);
        metadata.put("page", pageable.getPageNumber());
        metadata.put("size", pageable.getPageSize());
        metadata.put("results", employeePage.getTotalElements());
        auditService.audit(com.app.employee.service.audit.AuditEvent.builder()
                .eventType(com.app.employee.service.audit.AuditEvent.EventType.READ.name())
                .entityType("EMPLOYEE")
                .action("SEARCH_EMPLOYEES")
                .userId(userId)
                .ipAddress(ipAddress)
                .metadata(metadata)
                .status(com.app.employee.service.audit.AuditEvent.Status.SUCCESS.name())
                .build());
        
        return employeePage.map(employeeMapper::toResponse);
    }
    
    @Override
    @CacheEvict(value = "employees", allEntries = true)
    public void deleteEmployee(Long id, String userId, String ipAddress) {
        log.debug("Soft deleting employee with id: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        // Capture employee data for audit
        Map<String, Object> employeeData = objectMapper.convertValue(employee, Map.class);
        
        // Soft delete - change status to TERMINATED
        employeeRepository.softDelete(id, userId);
        
        // Audit the deletion
        auditService.auditEmployeeDelete(userId, userId, id, employeeData, ipAddress);
        
        log.info("Employee soft deleted successfully with id: {}", id);
    }
    
    @Override
    @CacheEvict(value = "employees", allEntries = true)
    public void deactivateEmployee(Long id, String userId, String ipAddress) {
        log.debug("Deactivating employee with id: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        // Update status to INACTIVE
        employeeRepository.updateStatus(id, Employee.EmployeeStatus.INACTIVE, userId);
        
        // Audit the deactivation
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("action", "DEACTIVATE");
        auditService.audit(com.app.employee.service.audit.AuditEvent.builder()
                .eventType(com.app.employee.service.audit.AuditEvent.EventType.UPDATE.name())
                .entityType("EMPLOYEE")
                .entityId(String.valueOf(id))
                .action("DEACTIVATE_EMPLOYEE")
                .userId(userId)
                .ipAddress(ipAddress)
                .metadata(metadata)
                .status(com.app.employee.service.audit.AuditEvent.Status.SUCCESS.name())
                .build());
        
        log.info("Employee deactivated successfully with id: {}", id);
    }
    
    @Override
    @CacheEvict(value = "employees", allEntries = true)
    public void activateEmployee(Long id, String userId, String ipAddress) {
        log.debug("Activating employee with id: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        // Update status to ACTIVE
        employeeRepository.updateStatus(id, Employee.EmployeeStatus.ACTIVE, userId);
        
        // Audit the activation
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("action", "ACTIVATE");
        auditService.audit(com.app.employee.service.audit.AuditEvent.builder()
                .eventType(com.app.employee.service.audit.AuditEvent.EventType.UPDATE.name())
                .entityType("EMPLOYEE")
                .entityId(String.valueOf(id))
                .action("ACTIVATE_EMPLOYEE")
                .userId(userId)
                .ipAddress(ipAddress)
                .metadata(metadata)
                .status(com.app.employee.service.audit.AuditEvent.Status.SUCCESS.name())
                .build());
        
        log.info("Employee activated successfully with id: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return employeeRepository.existsByEmail(email);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocumentNumber(String documentNumber) {
        // This method is not needed for RRHH schema but kept for interface compatibility
        return false;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByDepartment(String department, String userId, String ipAddress) {
        log.debug("Fetching employees by department: {}", department);
        
        List<Employee> employees = employeeRepository.findByDepartmentAndActive(department);
        
        // Audit the read operation
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("department", department);
        metadata.put("results", employees.size());
        auditService.audit(com.app.employee.service.audit.AuditEvent.builder()
                .eventType(com.app.employee.service.audit.AuditEvent.EventType.READ.name())
                .entityType("EMPLOYEE")
                .action("LIST_EMPLOYEES_BY_DEPARTMENT")
                .userId(userId)
                .ipAddress(ipAddress)
                .metadata(metadata)
                .status(com.app.employee.service.audit.AuditEvent.Status.SUCCESS.name())
                .build());
        
        return employees.stream()
                .map(employeeMapper::toResponse)
                .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long getActiveEmployeeCount() {
        return employeeRepository.countActiveEmployees();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllDepartments() {
        return employeeRepository.findAllDepartments();
    }
}