package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.MockEmployee;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private MockEmployeeClient mockEmployeeClient;

    @InjectMocks
    private EmployeeService employeeService;

    private MockEmployee mockEmployee1;
    private MockEmployee mockEmployee2;
    private MockEmployee mockEmployee3;

    @BeforeEach
    void setUp() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        mockEmployee1 = new MockEmployee();
        mockEmployee1.setId(id1);
        mockEmployee1.setName("John Doe");
        mockEmployee1.setSalary(100000);
        mockEmployee1.setAge(30);
        mockEmployee1.setTitle("Software Engineer");
        mockEmployee1.setEmail("john@company.com");

        mockEmployee2 = new MockEmployee();
        mockEmployee2.setId(id2);
        mockEmployee2.setName("Jane Smith");
        mockEmployee2.setSalary(150000);
        mockEmployee2.setAge(35);
        mockEmployee2.setTitle("Senior Engineer");
        mockEmployee2.setEmail("jane@company.com");

        mockEmployee3 = new MockEmployee();
        mockEmployee3.setId(id3);
        mockEmployee3.setName("Bob Johnson");
        mockEmployee3.setSalary(80000);
        mockEmployee3.setAge(25);
        mockEmployee3.setTitle("Junior Engineer");
        mockEmployee3.setEmail("bob@company.com");
    }

    @Test
    void getAllEmployees_ShouldReturnListOfEmployees() {
        when(mockEmployeeClient.getAllEmployees())
                .thenReturn(Arrays.asList(mockEmployee1, mockEmployee2, mockEmployee3));

        List<Employee> employees = employeeService.getAllEmployees();

        assertNotNull(employees);
        assertEquals(3, employees.size());
        assertEquals("John Doe", employees.get(0).getName());
        assertEquals("Jane Smith", employees.get(1).getName());
        assertEquals("Bob Johnson", employees.get(2).getName());
        verify(mockEmployeeClient, times(1)).getAllEmployees();
    }

    @Test
    void getAllEmployees_ShouldReturnEmptyListWhenNoEmployees() {
        when(mockEmployeeClient.getAllEmployees()).thenReturn(List.of());

        List<Employee> employees = employeeService.getAllEmployees();

        assertNotNull(employees);
        assertTrue(employees.isEmpty());
        verify(mockEmployeeClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnMatchingEmployees() {
        when(mockEmployeeClient.getAllEmployees())
                .thenReturn(Arrays.asList(mockEmployee1, mockEmployee2, mockEmployee3));

        List<Employee> employees = employeeService.getEmployeesByNameSearch("John");

        assertNotNull(employees);
        assertEquals(2, employees.size());
        assertTrue(employees.stream().anyMatch(e -> e.getName().equals("John Doe")));
        assertTrue(employees.stream().anyMatch(e -> e.getName().equals("Bob Johnson")));
    }

    @Test
    void getEmployeesByNameSearch_ShouldBeCaseInsensitive() {
        when(mockEmployeeClient.getAllEmployees())
                .thenReturn(Arrays.asList(mockEmployee1, mockEmployee2, mockEmployee3));

        List<Employee> employees = employeeService.getEmployeesByNameSearch("JANE");

        assertNotNull(employees);
        assertEquals(1, employees.size());
        assertEquals("Jane Smith", employees.get(0).getName());
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnEmptyListWhenNoMatches() {
        when(mockEmployeeClient.getAllEmployees())
                .thenReturn(Arrays.asList(mockEmployee1, mockEmployee2, mockEmployee3));

        List<Employee> employees = employeeService.getEmployeesByNameSearch("XYZ");

        assertNotNull(employees);
        assertTrue(employees.isEmpty());
    }

    @Test
    void getEmployeeById_ShouldReturnEmployeeWhenFound() {
        UUID id = mockEmployee1.getId();
        when(mockEmployeeClient.getEmployeeById(id)).thenReturn(mockEmployee1);

        Employee employee = employeeService.getEmployeeById(id.toString());

        assertNotNull(employee);
        assertEquals(id, employee.getId());
        assertEquals("John Doe", employee.getName());
        verify(mockEmployeeClient, times(1)).getEmployeeById(id);
    }

    @Test
    void getEmployeeById_ShouldThrowExceptionWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(mockEmployeeClient.getEmployeeById(id)).thenReturn(null);

        assertThrows(
                EmployeeService.EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(id.toString()));
        verify(mockEmployeeClient, times(1)).getEmployeeById(id);
    }

    @Test
    void getEmployeeById_ShouldThrowExceptionForInvalidUUID() {
        String invalidId = "invalid-uuid";

        assertThrows(EmployeeService.EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(invalidId));
        verify(mockEmployeeClient, never()).getEmployeeById(any());
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnHighestSalary() {
        when(mockEmployeeClient.getAllEmployees())
                .thenReturn(Arrays.asList(mockEmployee1, mockEmployee2, mockEmployee3));

        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();

        assertEquals(150000, highestSalary);
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnZeroWhenNoEmployees() {
        when(mockEmployeeClient.getAllEmployees()).thenReturn(List.of());

        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();

        assertEquals(0, highestSalary);
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnTop10SortedBySalary() {
        List<MockEmployee> employees = Arrays.asList(mockEmployee1, mockEmployee2, mockEmployee3);
        when(mockEmployeeClient.getAllEmployees()).thenReturn(employees);

        List<String> names = employeeService.getTopTenHighestEarningEmployeeNames();

        assertNotNull(names);
        assertEquals(3, names.size());
        assertEquals("Jane Smith", names.get(0));
        assertEquals("John Doe", names.get(1));
        assertEquals("Bob Johnson", names.get(2));
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldLimitTo10() {
        List<MockEmployee> manyEmployees = new java.util.ArrayList<>();
        for (int i = 0; i < 15; i++) {
            MockEmployee emp = new MockEmployee();
            emp.setId(UUID.randomUUID());
            emp.setName("Employee " + i);
            emp.setSalary(100000 - (i * 1000));
            manyEmployees.add(emp);
        }
        when(mockEmployeeClient.getAllEmployees()).thenReturn(manyEmployees);

        List<String> names = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(10, names.size());
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldFilterNullSalaries() {
        MockEmployee empWithNullSalary = new MockEmployee();
        empWithNullSalary.setId(UUID.randomUUID());
        empWithNullSalary.setName("No Salary");
        empWithNullSalary.setSalary(null);

        when(mockEmployeeClient.getAllEmployees())
                .thenReturn(Arrays.asList(mockEmployee1, empWithNullSalary, mockEmployee2));

        List<String> names = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(2, names.size());
        assertFalse(names.contains("No Salary"));
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() {
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("New Employee");
        input.setSalary(75000);
        input.setAge(28);
        input.setTitle("Developer");

        MockEmployee createdMock = new MockEmployee();
        createdMock.setId(UUID.randomUUID());
        createdMock.setName("New Employee");
        createdMock.setSalary(75000);
        createdMock.setAge(28);
        createdMock.setTitle("Developer");
        createdMock.setEmail("new@company.com");

        when(mockEmployeeClient.createEmployee(input)).thenReturn(createdMock);

        Employee employee = employeeService.createEmployee(input);

        assertNotNull(employee);
        assertEquals("New Employee", employee.getName());
        assertEquals(75000, employee.getSalary());
        verify(mockEmployeeClient, times(1)).createEmployee(input);
    }

    @Test
    void createEmployee_ShouldThrowExceptionWhenCreationFails() {
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("New Employee");
        input.setSalary(75000);
        input.setAge(28);
        input.setTitle("Developer");

        when(mockEmployeeClient.createEmployee(input)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> employeeService.createEmployee(input));
        verify(mockEmployeeClient, times(1)).createEmployee(input);
    }

    @Test
    void deleteEmployeeById_ShouldReturnEmployeeNameWhenDeleted() {
        UUID id = mockEmployee1.getId();
        when(mockEmployeeClient.getEmployeeById(id)).thenReturn(mockEmployee1);
        when(mockEmployeeClient.deleteEmployeeByName("John Doe")).thenReturn(true);

        String employeeName = employeeService.deleteEmployeeById(id.toString());

        assertEquals("John Doe", employeeName);
        verify(mockEmployeeClient, times(1)).getEmployeeById(id);
        verify(mockEmployeeClient, times(1)).deleteEmployeeByName("John Doe");
    }

    @Test
    void deleteEmployeeById_ShouldThrowExceptionWhenEmployeeNotFound() {
        UUID id = UUID.randomUUID();
        when(mockEmployeeClient.getEmployeeById(id)).thenReturn(null);

        assertThrows(
                EmployeeService.EmployeeNotFoundException.class,
                () -> employeeService.deleteEmployeeById(id.toString()));
        verify(mockEmployeeClient, times(1)).getEmployeeById(id);
        verify(mockEmployeeClient, never()).deleteEmployeeByName(anyString());
    }

    @Test
    void deleteEmployeeById_ShouldThrowExceptionWhenDeletionFails() {
        UUID id = mockEmployee1.getId();
        when(mockEmployeeClient.getEmployeeById(id)).thenReturn(mockEmployee1);
        when(mockEmployeeClient.deleteEmployeeByName("John Doe")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(id.toString()));
        verify(mockEmployeeClient, times(1)).getEmployeeById(id);
        verify(mockEmployeeClient, times(1)).deleteEmployeeByName("John Doe");
    }
}
