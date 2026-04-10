package com.swissre;

import com.swissre.employee.model.Employee;
import com.swissre.employee.repository.EmployeeRepository;
import com.swissre.employee.service.EmployeeAnalysisService;
import com.swissre.employee.util.CsvReader;

import java.net.URL;
import java.nio.file.Path;
import java.util.Map;

public class Application {

    public static void main(String[] args) {
        try {
            URL resource = Application.class.getClassLoader().getResource("employees.csv");
            if (resource == null) {
                throw new RuntimeException("employees.csv not found in resources");
            }

            Path csvPath = Path.of(resource.toURI());
            CsvReader csvReader = new CsvReader();
            EmployeeRepository repository = new EmployeeRepository(csvReader);
            Map<Integer, Employee> employees = repository.loadEmployees(csvPath);
            EmployeeAnalysisService service = new EmployeeAnalysisService(employees);

            service.runAnalysis();

        } catch (Exception e) {
            System.err.println("Error running employee analysis");
            e.printStackTrace();
        }
    }
}