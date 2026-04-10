package com.swissre.employee;

import com.swissre.employee.model.Employee;
import com.swissre.employee.service.EmployeeAnalysisService;
import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeAnalysisServiceTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream out;

    @BeforeEach
    void setup() {
        originalOut = System.out;
        out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void underpaidManagerIsPrinted() {
        Map<Integer, Employee> employees = new HashMap<>();

        employees.put(1, new Employee(1, "Jonathan", "Miller", 90000d, null));
        employees.put(2, new Employee(2, "Martin", "Chekov", 45000d, 1));
        employees.put(3, new Employee(3, "Alice", "Hasacat", 50000d, 2));

        new EmployeeAnalysisService(employees).runAnalysis();

        String output = out.toString();

        assertTrue(output.contains("Martin Chekov"));
        assertTrue(output.contains("earns less than they should"));
        assertTrue(output.contains("15000"));
    }

    @Test
    void overpaidManagerIsPrinted() {
        Map<Integer, Employee> employees = new HashMap<>();

        employees.put(1, new Employee(1, "Robert", "Anderson", 90000d, null));
        employees.put(2, new Employee(2, "Emily", "Turner", 50000d, 1));

        new EmployeeAnalysisService(employees).runAnalysis();

        String output = out.toString();

        assertTrue(output.contains("Robert Anderson"));
        assertTrue(output.contains("earns more than they should"));
        assertTrue(output.contains("15000"));
    }

    @Test
    void correctlyPaidManagerIsNotPrinted() {
        Map<Integer, Employee> employees = new HashMap<>();

        employees.put(1, new Employee(1, "Sophia", "Bennett", 65000d, null));
        employees.put(2, new Employee(2, "Liam", "Walker", 50000d, 1));

        new EmployeeAnalysisService(employees).runAnalysis();

        assertEquals("", out.toString().trim());
    }

    @Test
    void employeeWithLongReportingLineIsPrinted() {
        Map<Integer, Employee> employees = new HashMap<>();

        employees.put(1, new Employee(1, "William", "Harris", 120000d, null));
        employees.put(2, new Employee(2, "Olivia", "Clark", 100000d, 1));
        employees.put(3, new Employee(3, "Daniel", "Lewis", 85000d, 2));
        employees.put(4, new Employee(4, "Emma", "Roberts", 75000d, 3));
        employees.put(5, new Employee(5, "Noah", "Evans", 65000d, 4));
        employees.put(6, new Employee(6, "Michael", "Brown", 55000d, 5));

        new EmployeeAnalysisService(employees).runAnalysis();

        String output = out.toString();

        assertTrue(output.contains("Michael Brown"));
        assertTrue(output.contains("reporting line too long"));
        assertTrue(output.contains("1"));
    }
}