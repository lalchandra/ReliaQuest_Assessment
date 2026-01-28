package com.reliaquest.api.service;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.MockEmployee;

public class EmployeeMapper {

    public static Employee toEmployee(MockEmployee mockEmployee) {
        if (mockEmployee == null) {
            return null;
        }
        return Employee.builder()
                .id(mockEmployee.getId())
                .name(mockEmployee.getName())
                .salary(mockEmployee.getSalary())
                .age(mockEmployee.getAge())
                .title(mockEmployee.getTitle())
                .email(mockEmployee.getEmail())
                .build();
    }
}
