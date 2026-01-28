package com.reliaquest.api.service;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.MockEmployee;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final MockEmployeeClient mockEmployeeClient;

    @Cacheable(value = "employees", key = "'all'")
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees from server module (cache miss)");
        List<MockEmployee> mockEmployees = mockEmployeeClient.getAllEmployees();
        return mockEmployees.stream()
                .map(EmployeeMapper::toEmployee)
                .collect(Collectors.toList());
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        log.info("Searching employees by name: {}", searchString);
        List<Employee> allEmployees = getAllEmployees();
        return allEmployees.stream()
                .filter(employee -> employee.getName() != null
                        && employee.getName().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());
    }

    public Employee getEmployeeById(String id) {
        log.info("Fetching employee by id: {}", id);
        try {
            UUID uuid = UUID.fromString(id);
            MockEmployee mockEmployee = mockEmployeeClient.getEmployeeById(uuid);
            if (mockEmployee == null) {
                throw new EmployeeNotFoundException("Employee not found with id: " + id);
            }
            return EmployeeMapper.toEmployee(mockEmployee);
        } catch (IllegalArgumentException e) {
            log.error("Invalid UUID format: {}", id);
            throw new EmployeeNotFoundException("Invalid employee id format: " + id);
        }
    }

    public Integer getHighestSalaryOfEmployees() {
        log.info("Finding highest salary");
        List<Employee> employees = getAllEmployees();
        return employees.stream()
                .map(Employee::getSalary)
                .filter(salary -> salary != null)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Finding top 10 highest earning employees");
        List<Employee> employees = getAllEmployees();
        return employees.stream()
                .filter(employee -> employee.getSalary() != null)
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(10)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = "employees", allEntries = true)
    public Employee createEmployee(CreateEmployeeInput input) {
        log.info("Creating employee: {}", input.getName());
        MockEmployee mockEmployee = mockEmployeeClient.createEmployee(input);
        if (mockEmployee == null) {
            throw new RuntimeException("Failed to create employee");
        }
        return EmployeeMapper.toEmployee(mockEmployee);
    }

    @CacheEvict(value = "employees", allEntries = true)
    public String deleteEmployeeById(String id) {
        log.info("Deleting employee by id: {}", id);
        Employee employee = getEmployeeById(id);
        String employeeName = employee.getName();
        boolean deleted = mockEmployeeClient.deleteEmployeeByName(employeeName);
        if (!deleted) {
            throw new RuntimeException("Failed to delete employee with id: " + id);
        }
        return employeeName;
    }

    public static class EmployeeNotFoundException extends RuntimeException {
        public EmployeeNotFoundException(String message) {
            super(message);
        }
    }
}
