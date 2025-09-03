package com.app.employee.mapper;

import com.app.employee.dto.request.EmployeeCreateRequest;
import com.app.employee.dto.request.EmployeeUpdateRequest;
import com.app.employee.dto.response.EmployeeResponse;
import com.app.employee.entity.Employee;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EmployeeMapper {
    
    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "employeeUuid", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    Employee toEntity(EmployeeCreateRequest request);
    
    @Mapping(target = "fullName", expression = "java(employee.getFirstName() + \" \" + employee.getLastName())")
    EmployeeResponse toResponse(Employee employee);
    
    List<EmployeeResponse> toResponseList(List<Employee> employees);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "employeeUuid", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    void updateEmployeeFromRequest(@MappingTarget Employee employee, EmployeeUpdateRequest request);
}