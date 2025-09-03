package com.app.employee.repository;

import com.app.employee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {
    
    Optional<Employee> findByEmail(String email);
    
    Optional<Employee> findByEmployeeUuid(String employeeUuid);
    
    boolean existsByEmail(String email);
    
    boolean existsByEmployeeUuid(String employeeUuid);
    
    @Query("SELECT e FROM Employee e WHERE e.status = 'ACTIVE'")
    Page<Employee> findAllActive(Pageable pageable);
    
    @Query("SELECT e FROM Employee e WHERE e.status = 'ACTIVE'")
    List<Employee> findAllActiveEmployees();
    
    @Query("SELECT e FROM Employee e WHERE e.status = :status")
    List<Employee> findByStatus(@Param("status") Employee.EmployeeStatus status);
    
    @Query("SELECT e FROM Employee e WHERE e.department = :department AND e.status = 'ACTIVE'")
    List<Employee> findByDepartmentAndActive(@Param("department") String department);
    
    @Query("SELECT e FROM Employee e WHERE e.hireDate BETWEEN :startDate AND :endDate")
    List<Employee> findByHireDateBetween(@Param("startDate") LocalDate startDate, 
                                         @Param("endDate") LocalDate endDate);
    
    @Query("SELECT e FROM Employee e WHERE " +
           "(LOWER(e.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.positionTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.department) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND e.status = 'ACTIVE'")
    Page<Employee> searchActiveEmployees(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Modifying
    @Query("UPDATE Employee e SET e.status = 'TERMINATED', e.modifiedBy = :modifiedBy, e.modifiedDate = CURRENT_TIMESTAMP WHERE e.employeeId = :id")
    void softDelete(@Param("id") Long id, @Param("modifiedBy") String modifiedBy);
    
    @Modifying
    @Query("UPDATE Employee e SET e.status = :status, e.modifiedBy = :modifiedBy, e.modifiedDate = CURRENT_TIMESTAMP WHERE e.employeeId = :id")
    void updateStatus(@Param("id") Long id, @Param("status") Employee.EmployeeStatus status, @Param("modifiedBy") String modifiedBy);
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.status = 'ACTIVE'")
    Long countActiveEmployees();
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department = :department AND e.status = 'ACTIVE'")
    Long countByDepartment(@Param("department") String department);
    
    @Query("SELECT DISTINCT e.department FROM Employee e WHERE e.status = 'ACTIVE' ORDER BY e.department")
    List<String> findAllDepartments();
}