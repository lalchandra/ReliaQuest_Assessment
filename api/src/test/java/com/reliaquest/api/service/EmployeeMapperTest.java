package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.MockEmployee;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmployeeMapperTest {

    @Test
    void toEmployee_ShouldMapMockEmployeeToEmployee() {
        UUID id = UUID.randomUUID();
        MockEmployee mockEmployee = new MockEmployee();
        mockEmployee.setId(id);
        mockEmployee.setName("John Doe");
        mockEmployee.setSalary(50000);
        mockEmployee.setAge(30);
        mockEmployee.setTitle("Software Engineer");
        mockEmployee.setEmail("john.doe@company.com");

        Employee employee = EmployeeMapper.toEmployee(mockEmployee);

        assertNotNull(employee);
        assertEquals(id, employee.getId());
        assertEquals("John Doe", employee.getName());
        assertEquals(50000, employee.getSalary());
        assertEquals(30, employee.getAge());
        assertEquals("Software Engineer", employee.getTitle());
        assertEquals("john.doe@company.com", employee.getEmail());
    }

    @Test
    void toEmployee_ShouldReturnNullWhenMockEmployeeIsNull() {
        Employee employee = EmployeeMapper.toEmployee(null);
        assertNull(employee);
    }

    @Test
    void toEmployee_ShouldHandleNullFields() {
        MockEmployee mockEmployee = new MockEmployee();
        mockEmployee.setId(UUID.randomUUID());
        mockEmployee.setName(null);
        mockEmployee.setSalary(null);
        mockEmployee.setAge(null);
        mockEmployee.setTitle(null);
        mockEmployee.setEmail(null);

        Employee employee = EmployeeMapper.toEmployee(mockEmployee);

        assertNotNull(employee);
        assertNull(employee.getName());
        assertNull(employee.getSalary());
        assertNull(employee.getAge());
        assertNull(employee.getTitle());
        assertNull(employee.getEmail());
    }
}
