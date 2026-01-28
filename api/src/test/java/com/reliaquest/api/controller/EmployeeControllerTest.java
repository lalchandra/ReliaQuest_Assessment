package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private Employee employee1;
    private Employee employee2;
    private CreateEmployeeInput createInput;

    @BeforeEach
    void setUp() {
        employee1 = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john@company.com")
                .build();

        employee2 = Employee.builder()
                .id(UUID.randomUUID())
                .name("Jane Smith")
                .salary(150000)
                .age(35)
                .title("Senior Engineer")
                .email("jane@company.com")
                .build();

        createInput = new CreateEmployeeInput();
        createInput.setName("New Employee");
        createInput.setSalary(75000);
        createInput.setAge(28);
        createInput.setTitle("Developer");
    }

    @Test
    void getAllEmployees_ShouldReturnListOfEmployees() {
        List<Employee> employees = Arrays.asList(employee1, employee2);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnMatchingEmployees() {
        List<Employee> employees = Arrays.asList(employee1);
        when(employeeService.getEmployeesByNameSearch("John")).thenReturn(employees);

        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch("John");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("John Doe", response.getBody().get(0).getName());
        verify(employeeService, times(1)).getEmployeesByNameSearch("John");
    }

    @Test
    void getEmployeeById_ShouldReturnEmployeeWhenFound() {
        String id = employee1.getId().toString();
        when(employeeService.getEmployeeById(id)).thenReturn(employee1);

        ResponseEntity<Employee> response = employeeController.getEmployeeById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(id, response.getBody().getId().toString());
        assertEquals("John Doe", response.getBody().getName());
        verify(employeeService, times(1)).getEmployeeById(id);
    }

    @Test
    void getEmployeeById_ShouldReturnNotFoundWhenEmployeeNotFound() {
        String id = UUID.randomUUID().toString();
        when(employeeService.getEmployeeById(id)).thenThrow(new EmployeeService.EmployeeNotFoundException("Not found"));

        ResponseEntity<Employee> response = employeeController.getEmployeeById(id);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(employeeService, times(1)).getEmployeeById(id);
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnHighestSalary() {
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(150000);

        ResponseEntity<Integer> response = employeeController.getHighestSalaryOfEmployees();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(150000, response.getBody());
        verify(employeeService, times(1)).getHighestSalaryOfEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnTop10Names() {
        List<String> names = Arrays.asList("Jane Smith", "John Doe", "Bob Johnson");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(names);

        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().size());
        assertEquals("Jane Smith", response.getBody().get(0));
        verify(employeeService, times(1)).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() {
        when(employeeService.createEmployee(createInput)).thenReturn(employee1);

        ResponseEntity<Employee> response = employeeController.createEmployee(createInput);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("John Doe", response.getBody().getName());
        verify(employeeService, times(1)).createEmployee(createInput);
    }

    @Test
    void createEmployee_ShouldReturnInternalServerErrorOnException() {
        when(employeeService.createEmployee(createInput)).thenThrow(new RuntimeException("Creation failed"));

        ResponseEntity<Employee> response = employeeController.createEmployee(createInput);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(employeeService, times(1)).createEmployee(createInput);
    }

    @Test
    void deleteEmployeeById_ShouldReturnEmployeeNameWhenDeleted() {
        String id = employee1.getId().toString();
        when(employeeService.deleteEmployeeById(id)).thenReturn("John Doe");

        ResponseEntity<String> response = employeeController.deleteEmployeeById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("John Doe", response.getBody());
        verify(employeeService, times(1)).deleteEmployeeById(id);
    }

    @Test
    void deleteEmployeeById_ShouldReturnNotFoundWhenEmployeeNotFound() {
        String id = UUID.randomUUID().toString();
        when(employeeService.deleteEmployeeById(id))
                .thenThrow(new EmployeeService.EmployeeNotFoundException("Not found"));

        ResponseEntity<String> response = employeeController.deleteEmployeeById(id);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(employeeService, times(1)).deleteEmployeeById(id);
    }

    @Test
    void deleteEmployeeById_ShouldReturnInternalServerErrorOnException() {
        String id = employee1.getId().toString();
        when(employeeService.deleteEmployeeById(id)).thenThrow(new RuntimeException("Deletion failed"));

        ResponseEntity<String> response = employeeController.deleteEmployeeById(id);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(employeeService, times(1)).deleteEmployeeById(id);
    }
}
