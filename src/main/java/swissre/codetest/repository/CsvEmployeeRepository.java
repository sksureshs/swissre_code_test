package swissre.codetest.repository;

import swissre.codetest.model.Employee;
import swissre.codetest.util.CsvReader;

import java.io.IOException;
import java.util.List;

public class CsvEmployeeRepository implements EmployeeRepository {

    private final String filePath;
    private final CsvReader csvReader;

    // New constructor for dependency injection
    public CsvEmployeeRepository(String filePath, CsvReader csvReader) {
        this.filePath = filePath;
        this.csvReader = csvReader;
    }

    // Existing constructor, now calls the new one with a default CsvReader
    public CsvEmployeeRepository(String filePath) {
        this(filePath, new CsvReader());
    }

    @Override
    public List<Employee> findAllEmployees() throws IOException {
        return csvReader.readEmployees(filePath);
    }
}
