package com.swissre.employee.repository;

import com.swissre.employee.model.Employee;
import com.swissre.employee.util.CsvReader;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeeRepository {

    private final CsvReader csvReader;

    public EmployeeRepository(CsvReader csvReader) {
        this.csvReader = csvReader;
    }

    public Map<Integer, Employee> loadEmployees(Path csvPath) throws IOException {
        List<String[]> rows = csvReader.read(csvPath);
        Map<Integer, Employee> employees = new HashMap<>();
        for (String[] row : rows) {
            Employee employee = mapToEmployee(row);
            employees.put(employee.getId(), employee);
        }
        return employees;
    }

    private Employee mapToEmployee(String[] row) {
        int id = Integer.parseInt(row[0].trim());
        String firstName = row[1].trim();
        String lastName = row[2].trim();
        double salary = Double.parseDouble(row[3].trim());
        Integer managerId = row.length < 5 || row[4].isBlank() ? null : Integer.parseInt(row[4].trim());
        return new Employee(id, firstName, lastName, salary, managerId);
    }
}