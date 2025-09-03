package com.postular.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.postular.lambda.database.DatabaseConnection;
import com.postular.lambda.model.Employee;
import com.postular.lambda.repository.EmployeeRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeeHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final EmployeeRepository employeeRepository = new EmployeeRepository();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        
        try {
            String httpMethod = input.getHttpMethod();
            String path = input.getPath();
            String stage = System.getenv("STAGE");
            
            context.getLogger().log("Processing " + httpMethod + " request to " + path + " in stage: " + stage);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("timestamp", System.currentTimeMillis());
            responseData.put("stage", stage);
            responseData.put("method", httpMethod);
            responseData.put("path", path);

            // Route based on HTTP method and path
            if ("GET".equals(httpMethod) && "/employees".equals(path)) {
                // Get all employees
                List<Employee> employees = employeeRepository.getAllEmployees();
                responseData.put("action", "LIST_EMPLOYEES");
                responseData.put("data", Map.of(
                    "employees", employees,
                    "total", employees.size()
                ));
                
            } else if ("POST".equals(httpMethod) && "/employees".equals(path)) {
                // Create new employee
                String body = input.getBody();
                Employee newEmployee = objectMapper.readValue(body, Employee.class);
                
                // Validate required fields
                if (newEmployee.getFirstName() == null || newEmployee.getLastName() == null || 
                    newEmployee.getEmail() == null) {
                    return buildErrorResponse(400, "Missing required fields: firstName, lastName, email");
                }
                
                Employee savedEmployee = employeeRepository.saveEmployee(newEmployee);
                responseData.put("action", "CREATE_EMPLOYEE");
                responseData.put("data", Map.of(
                    "employee", savedEmployee,
                    "status", "created"
                ));
                
            } else if ("GET".equals(httpMethod) && path.startsWith("/employees/")) {
                // Get employee by ID
                String employeeIdStr = extractEmployeeId(path);
                try {
                    Long employeeId = Long.parseLong(employeeIdStr);
                    Employee employee = employeeRepository.getEmployeeById(employeeId);
                    
                    if (employee == null) {
                        return buildErrorResponse(404, "Employee not found with ID: " + employeeId);
                    }
                    
                    responseData.put("action", "GET_EMPLOYEE");
                    responseData.put("employeeId", employeeId);
                    responseData.put("data", Map.of(
                        "employee", employee,
                        "status", "found"
                    ));
                } catch (NumberFormatException e) {
                    return buildErrorResponse(400, "Invalid employee ID: " + employeeIdStr);
                }
                
            } else if ("PUT".equals(httpMethod) && path.startsWith("/employees/")) {
                // Update employee
                String employeeIdStr = extractEmployeeId(path);
                try {
                    Long employeeId = Long.parseLong(employeeIdStr);
                    String body = input.getBody();
                    Employee updateEmployee = objectMapper.readValue(body, Employee.class);
                    updateEmployee.setEmployeeId(employeeId);
                    
                    Employee savedEmployee = employeeRepository.saveEmployee(updateEmployee);
                    responseData.put("action", "UPDATE_EMPLOYEE");
                    responseData.put("data", Map.of(
                        "employee", savedEmployee,
                        "status", "updated"
                    ));
                } catch (NumberFormatException e) {
                    return buildErrorResponse(400, "Invalid employee ID: " + employeeIdStr);
                }
                
            } else if ("DELETE".equals(httpMethod) && path.startsWith("/employees/")) {
                // Delete employee (logical delete)
                String employeeIdStr = extractEmployeeId(path);
                try {
                    Long employeeId = Long.parseLong(employeeIdStr);
                    boolean deleted = employeeRepository.deleteEmployee(employeeId);
                    
                    if (!deleted) {
                        return buildErrorResponse(404, "Employee not found with ID: " + employeeId);
                    }
                    
                    responseData.put("action", "DELETE_EMPLOYEE");
                    responseData.put("data", Map.of(
                        "employeeId", employeeId,
                        "status", "deleted"
                    ));
                } catch (NumberFormatException e) {
                    return buildErrorResponse(400, "Invalid employee ID: " + employeeIdStr);
                }
                
            } else {
                return buildErrorResponse(404, "Endpoint not found: " + httpMethod + " " + path);
            }

            return buildResponse(200, responseData);

        } catch (Exception e) {
            context.getLogger().log("Error processing request: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("error", "Internal server error");
            errorResponse.put("message", e.getMessage());
            
            return buildResponse(500, errorResponse);
            
        } finally {
            // Always close database connection
            DatabaseConnection.closeConnection();
        }
    }

    private String extractEmployeeId(String path) {
        String[] parts = path.split("/");
        return parts.length > 2 ? parts[2] : "unknown";
    }

    private APIGatewayProxyResponseEvent buildResponse(int statusCode, Object body) {
        try {
            APIGatewayProxyResponseEvent response = new APIGatewayProxyResponseEvent();
            response.setStatusCode(statusCode);
            response.setBody(objectMapper.writeValueAsString(body));
            
            // CRITICAL: Set isBase64Encoded - required by serverless-offline
            response.setIsBase64Encoded(false);
            
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Access-Control-Allow-Origin", "*");
            headers.put("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            headers.put("Access-Control-Allow-Headers", "Content-Type, Authorization");
            response.setHeaders(headers);
            
            return response;
        } catch (Exception e) {
            APIGatewayProxyResponseEvent errorResponse = new APIGatewayProxyResponseEvent();
            errorResponse.setStatusCode(500);
            errorResponse.setBody("{\"error\":\"Failed to serialize response\"}");
            // CRITICAL: Set isBase64Encoded for error responses too
            errorResponse.setIsBase64Encoded(false);
            
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            errorResponse.setHeaders(headers);
            
            return errorResponse;
        }
    }
    
    private APIGatewayProxyResponseEvent buildErrorResponse(int statusCode, String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("timestamp", System.currentTimeMillis());
        errorResponse.put("error", message);
        
        return buildResponse(statusCode, errorResponse);
    }
}