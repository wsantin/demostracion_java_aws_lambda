package com.postular.lambda.repository;

import com.postular.lambda.database.DatabaseConnection;
import com.postular.lambda.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRepository {
    
    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "SELECT employee_id, employee_uuid, first_name, last_name, email, " +
                        "position_title, department, hire_date, salary, status, " +
                        "created_by, created_date, modified_by, modified_date " +
                        "FROM employees WHERE status = 'ACTIVE' ORDER BY employee_id";
            
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        }
        
        return employees;
    }
    
    public Employee getEmployeeById(Long employeeId) throws SQLException {
        Employee employee = null;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "SELECT employee_id, employee_uuid, first_name, last_name, email, " +
                        "position_title, department, hire_date, salary, status, " +
                        "created_by, created_date, modified_by, modified_date " +
                        "FROM employees WHERE employee_id = ?";
            
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, employeeId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                employee = mapResultSetToEmployee(rs);
            }
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        }
        
        return employee;
    }
    
    public Employee saveEmployee(Employee employee) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            
            if (employee.getEmployeeId() != null) {
                // UPDATE existing employee
                String sql = "UPDATE employees SET first_name = ?, last_name = ?, email = ?, " +
                           "position_title = ?, department = ?, salary = ?, status = ?, " +
                           "modified_by = ?, modified_date = CURRENT_TIMESTAMP " +
                           "WHERE employee_id = ?";
                
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, employee.getFirstName());
                stmt.setString(2, employee.getLastName());
                stmt.setString(3, employee.getEmail());
                stmt.setString(4, employee.getPositionTitle());
                stmt.setString(5, employee.getDepartment());
                stmt.setDouble(6, employee.getSalary());
                stmt.setString(7, employee.getStatus() != null ? employee.getStatus() : "ACTIVE");
                stmt.setString(8, "lambda-user");
                stmt.setLong(9, employee.getEmployeeId());
                
                int updatedRows = stmt.executeUpdate();
                if (updatedRows == 0) {
                    throw new SQLException("Employee not found for update: " + employee.getEmployeeId());
                }
                
            } else {
                // INSERT new employee
                String sql = "INSERT INTO employees (employee_uuid, first_name, last_name, email, " +
                           "position_title, department, salary, status, created_by, created_date) " +
                           "VALUES (SYS_GUID(), ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
                
                stmt = conn.prepareStatement(sql, new String[]{"employee_id"});
                stmt.setString(1, employee.getFirstName());
                stmt.setString(2, employee.getLastName());
                stmt.setString(3, employee.getEmail());
                stmt.setString(4, employee.getPositionTitle());
                stmt.setString(5, employee.getDepartment());
                stmt.setDouble(6, employee.getSalary());
                stmt.setString(7, employee.getStatus() != null ? employee.getStatus() : "ACTIVE");
                stmt.setString(8, "lambda-user");
                
                int insertedRows = stmt.executeUpdate();
                if (insertedRows > 0) {
                    rs = stmt.getGeneratedKeys();
                    if (rs.next()) {
                        employee.setEmployeeId(rs.getLong(1));
                    }
                }
            }
            
            conn.commit();
            return employee;
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        }
    }
    
    public boolean deleteEmployee(Long employeeId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            
            // Logical delete - change status to TERMINATED
            String sql = "UPDATE employees SET status = 'TERMINATED', " +
                        "modified_by = ?, modified_date = CURRENT_TIMESTAMP " +
                        "WHERE employee_id = ?";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, "lambda-user");
            stmt.setLong(2, employeeId);
            
            int updatedRows = stmt.executeUpdate();
            conn.commit();
            
            return updatedRows > 0;
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (stmt != null) stmt.close();
        }
    }
    
    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmployeeId(rs.getLong("employee_id"));
        employee.setEmployeeUuid(rs.getString("employee_uuid"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPositionTitle(rs.getString("position_title"));
        employee.setDepartment(rs.getString("department"));
        employee.setHireDate(rs.getDate("hire_date"));
        employee.setSalary(rs.getDouble("salary"));
        employee.setStatus(rs.getString("status"));
        employee.setCreatedBy(rs.getString("created_by"));
        employee.setCreatedDate(rs.getTimestamp("created_date"));
        employee.setModifiedBy(rs.getString("modified_by"));
        employee.setModifiedDate(rs.getTimestamp("modified_date"));
        return employee;
    }
}