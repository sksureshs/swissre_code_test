package swissre.codetest.service;

import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.condition.EmployeeCondition;
import swissre.codetest.model.Employee;
import swissre.codetest.repository.EmployeeRepository;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class OrganizationService {

    private final Map<String, Employee> employeesById;
    private final Map<String, List<Employee>> subordinatesByManagerId;

    public OrganizationService(EmployeeRepository employeeRepository) {
        List<Employee> employees;
        try {
            employees = employeeRepository.findAllEmployees();
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to load employee data from repository: " + e.getMessage(), e);
        }

        // Initialize employee map for quick lookups
        this.employeesById = employees.stream().collect(Collectors.toMap(Employee::getId, employee -> employee));

        // Build subordinate map for managers
        this.subordinatesByManagerId = employees.stream()
                .filter(employee -> employee.getManagerId().isPresent())
                .collect(Collectors.groupingBy(employee -> employee.getManagerId().get()));

        // Validate and set CEO
        List<Employee> ceos = employees.stream()
                .filter(Employee::isCEO)
                .collect(Collectors.toList());

        if (ceos.isEmpty()) {
            throw new IllegalArgumentException("No CEO found in the employee data. Exactly one CEO is required.");
        } else if (ceos.size() > 1) {
            throw new IllegalArgumentException("Multiple CEOs found in the employee data. Exactly one CEO is required.");
        }

        // Validate for orphaned employees and circular reporting
        validateReportingStructure(employees);
    }

    private void validateReportingStructure(List<Employee> employees) {
        for (Employee employee : employees) {
            if (!employee.isCEO()) {
                // Check for orphaned employees and circular reporting by traversing up the chain
                getManagersCountToCEO(employee); // This method will throw exceptions for orphaned or circular reporting
            }
        }
    }

    public Employee getEmployeeById(String id) {
        return employeesById.get(id);
    }

    public boolean isManager(String employeeId) {
        return subordinatesByManagerId.containsKey(employeeId);
    }

    public Optional<Double> getAverageSubordinateSalary(String managerId) {
        if (subordinatesByManagerId.containsKey(managerId)) {
            List<Employee> subordinates = subordinatesByManagerId.get(managerId);
            return Optional.of(subordinates.stream()
                    .mapToDouble(Employee::getSalary)
                    .average()
                    .orElse(0.0));
        }
        return Optional.empty();
    }

    public int getManagersCountToCEO(Employee employee) {
        int count = 0;
        Employee currentEmployee = employee;
        Set<String> visitedEmployeesInPath = new HashSet<>(); // To detect circular reporting

        while (currentEmployee.getManagerId().isPresent()) {
            String managerId = currentEmployee.getManagerId().get();

            // Detect circular reporting
            if (!visitedEmployeesInPath.add(currentEmployee.getId())) {
                throw new IllegalStateException("Circular reporting detected for employee: " + employee.getFirstName() + " " + employee.getLastName() + " (ID: " + employee.getId() + ")");
            }

            currentEmployee = employeesById.get(managerId);
            if (currentEmployee == null) {
                // Orphaned employee: managerId exists but no corresponding employee found
                throw new IllegalStateException("Orphaned employee detected: Manager with ID " + managerId + " not found for employee " + employee.getFirstName() + " " + employee.getLastName() + " (ID: " + employee.getId() + ")");
            }
            count++;
            if (currentEmployee.isCEO()) {
                break;
            }
        }
        return count;
    }

    public List<BaseAnalysisResult> runAnalysis(List<EmployeeCondition> conditions) {
        List<BaseAnalysisResult> allResults = new ArrayList<>();
        for (Employee employee : employeesById.values()) {
            for (EmployeeCondition condition : conditions) {
                allResults.addAll(condition.analyze(employee, this));
            }
        }
        return allResults;
    }
}