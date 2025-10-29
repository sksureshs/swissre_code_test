package swissre.codetest.repository;

import swissre.codetest.model.Employee;
import swissre.codetest.util.CsvReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CsvEmployeeRepositoryTest {

    @Mock
    private CsvReader mockCsvReader;

    private CsvEmployeeRepository csvEmployeeRepository;

    @BeforeEach
    void setUp() {
        // Pass the mock CsvReader directly to the constructor
        csvEmployeeRepository = new CsvEmployeeRepository("dummy_path.csv", mockCsvReader);
    }

    @Test
    void findAllEmployees_returnsEmployeesFromCsvReader() throws IOException {
        Employee emp1 = new Employee("1", "John", "Doe", 50000, null);
        Employee emp2 = new Employee("2", "Jane", "Smith", 60000, "1");
        List<Employee> expectedEmployees = Arrays.asList(emp1, emp2);

        when(mockCsvReader.readEmployees(anyString())).thenReturn(expectedEmployees);

        List<Employee> actualEmployees = csvEmployeeRepository.findAllEmployees();

        assertNotNull(actualEmployees);
        assertEquals(expectedEmployees.size(), actualEmployees.size());
        assertEquals(expectedEmployees, actualEmployees);
    }

    @Test
    void findAllEmployees_ioException_throwsIOException() throws IOException {
        when(mockCsvReader.readEmployees(anyString())).thenThrow(new IOException("Test IO Exception"));

        try {
            csvEmployeeRepository.findAllEmployees();
        } catch (IOException e) {
            assertEquals("Test IO Exception", e.getMessage());
        }
    }
}
