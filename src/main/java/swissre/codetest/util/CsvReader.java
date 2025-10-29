package swissre.codetest.util;

import swissre.codetest.model.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class CsvReader {

    private static final Logger LOGGER = LoggerFactory.getLogger(CsvReader.class);
    private static final List<String> EXPECTED_HEADERS = Arrays.asList("id", "firstName", "lastName", "salary", "managerId");

    public List<Employee> readEmployees(String filePath) throws IOException {
        List<Employee> employees = new ArrayList<>();
        int totalRows = 0;
        int skippedRows = 0;
        int successfulEmployees = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String headerLine = br.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("CSV file is empty or header is missing.");
            }

            List<String> actualHeaders = Arrays.stream(headerLine.split(",", -1))
                    .map(String::trim)
                    .collect(Collectors.toList());

            if (!(actualHeaders.containsAll(EXPECTED_HEADERS) && actualHeaders.size() == EXPECTED_HEADERS.size())) {
                throw new IllegalArgumentException("CSV header does not match expected format. Expected: " + EXPECTED_HEADERS + ", Actual: " + actualHeaders);
            }

            Map<String, Integer> headerMap = new java.util.HashMap<>();
            for (int i = 0; i < actualHeaders.size(); i++) {
                headerMap.put(actualHeaders.get(i), i);
            }

            int lineNumber = 1; // Start from 1 for header, actual data starts at 2
            String line;
            while ((line = br.readLine()) != null) {
                totalRows++;
                lineNumber++;
                Optional<Employee> employee = parseEmployeeLine(line, lineNumber, headerMap);
                if (employee.isPresent()) {
                    employees.add(employee.get());
                    successfulEmployees++;
                } else {
                    skippedRows++;
                }
            }
        } finally {
            LOGGER.info("CSV Processing Statistics: Total Rows Processed: {}, Skipped Rows: {}, Successful Employees: {}", totalRows, skippedRows, successfulEmployees);
        }
        return employees;
    }

    private Optional<Employee> parseEmployeeLine(String line, int lineNumber, Map<String, Integer> headerMap) {
        String[] data = line.split(",", -1);

        if (data.length != EXPECTED_HEADERS.size()) {
            LOGGER.warn("Skipping row {}: Incorrect number of columns (expected {}, got {}): {}", lineNumber, EXPECTED_HEADERS.size(), data.length, line);
            return Optional.empty();
        }

        try {
            String id = data[headerMap.get("id")].trim();
            if (id.isEmpty()) {
                LOGGER.warn("Skipping row {}: Employee ID cannot be empty: {}", lineNumber, line);
                return Optional.empty();
            }

            String firstName = data[headerMap.get("firstName")].trim();
            if (firstName.isEmpty()) {
                LOGGER.warn("Skipping row {}: First Name cannot be empty for employee ID {}: {}", lineNumber, id, line);
                return Optional.empty();
            }

            String lastName = data[headerMap.get("lastName")].trim();
            if (lastName.isEmpty()) {
                LOGGER.warn("Skipping row {}: Last Name cannot be empty for employee ID {}: {}", lineNumber, id, line);
                return Optional.empty();
            }

            double salary;
            try {
                salary = Double.parseDouble(data[headerMap.get("salary")].trim());
            } catch (NumberFormatException e) {
                LOGGER.warn("Skipping row {}: Invalid salary format for employee ID {}: {}", lineNumber, id, line);
                return Optional.empty();
            }
            if (salary < 0) {
                LOGGER.warn("Skipping row {}: Salary cannot be negative for employee ID {}: {}", lineNumber, id, line);
                return Optional.empty();
            }

            String managerIdString = data[headerMap.get("managerId")].trim();
            String managerId = ("null".equalsIgnoreCase(managerIdString) || managerIdString.isEmpty()) ? null : managerIdString;

            return Optional.of(new Employee(id, firstName, lastName, salary, managerId));
        } catch (Exception e) {
            LOGGER.warn("Skipping row {}: Unexpected parsing error: {} - {}", lineNumber, e.getMessage(), line);
            return Optional.empty();
        }
    }
}