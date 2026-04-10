package com.swissre.employee.service;

import com.swissre.employee.model.Employee;

import java.util.*;

public class EmployeeAnalysisService {

    private static final double MIN_MULTIPLIER = 1.2;
    private static final double MAX_MULTIPLIER = 1.5;
    private static final int MAX_REPORTING_DEPTH = 4;

    private final Map<Integer, Employee> employees;

    public EmployeeAnalysisService(Map<Integer, Employee> employees) {
        this.employees = employees;
    }

    public void runAnalysis() {
        printSalaryIssues();
        printReportingLineIssues();
    }

    private void printSalaryIssues() {
        for (Employee manager : getManagers()) {
            double avgSubSalary = averageSubordinateSalary(manager);

            if (avgSubSalary == 0) {
                continue;
            }

            double minAllowed = avgSubSalary * MIN_MULTIPLIER;
            double maxAllowed = avgSubSalary * MAX_MULTIPLIER;

            if (manager.getSalary() < minAllowed) {
                System.out.println("Manager: " + fullName(manager) + " earns less than they should by " + Math.round(minAllowed - manager.getSalary()));
            }

            if (manager.getSalary() > maxAllowed) {
                System.out.println("Manager: " + fullName(manager) + " earns more than they should by " + Math.round(manager.getSalary() - maxAllowed));
            }
        }
    }

    private Set<Employee> getManagers() {
        Set<Integer> managerIds = new HashSet<>();
        for (Employee e : employees.values()) {
            if (e.getManagerId() != null) {
                managerIds.add(e.getManagerId());
            }
        }

        Set<Employee> managers = new HashSet<>();
        for (Integer id : managerIds) {
            Employee manager = employees.get(id);
            if (manager != null) {
                managers.add(manager);
            }
        }

        return managers;
    }

    private double averageSubordinateSalary(Employee manager) {
        return employees.values().stream()
                .filter(e -> Objects.equals(e.getManagerId(), manager.getId()))
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0);
    }
    private void printReportingLineIssues() {
        for (Employee employee : employees.values()) {
            int depth = reportingDepth(employee);

            if (depth > MAX_REPORTING_DEPTH) {
                System.out.println("Employee: " + fullName(employee) + " has a reporting line too long by " + (depth - MAX_REPORTING_DEPTH));
            }
        }
    }

    private int reportingDepth(Employee employee) {
        int depth = 0;
        Integer managerId = employee.getManagerId();
        while (managerId != null) {
            Employee manager = employees.get(managerId);
            if (manager == null) {
                break;
            }
            depth++;
            managerId = manager.getManagerId();
        }

        return depth;
    }

    private String fullName(Employee e) {
        return e.getFirstName() + " " + e.getLastName();
    }
}