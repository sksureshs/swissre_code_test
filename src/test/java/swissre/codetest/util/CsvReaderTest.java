package swissre.codetest.util;

import swissre.codetest.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvReaderTest {

    @TempDir
    Path tempDir;
    private Path testCsvFile;
    private CsvReader csvReader;

    @BeforeEach
    void setUp() throws IOException {
        testCsvFile = tempDir.resolve("employees.csv");
        csvReader = new CsvReader();
    }

    @Test
    void readEmployees_validCsv_returnsCorrectEmployees() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,John,Doe,60000,null\n" +
                "2,Jane,Smith,75000,1\n" +
                "3,Peter,Jones,80000,2";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertNotNull(employees);
        assertEquals(3, employees.size());

        Employee emp1 = employees.get(0);
        assertEquals("1", emp1.getId());
        assertEquals("John", emp1.getFirstName());
        assertEquals("Doe", emp1.getLastName());
        assertEquals(60000.0, emp1.getSalary());
        assertFalse(emp1.getManagerId().isPresent());

        Employee emp2 = employees.get(1);
        assertEquals("2", emp2.getId());
        assertEquals("Jane", emp2.getFirstName());
        assertEquals("Smith", emp2.getLastName());
        assertEquals(75000.0, emp2.getSalary());
        assertEquals("1", emp2.getManagerId().get());

        Employee emp3 = employees.get(2);
        assertEquals("3", emp3.getId());
        assertEquals("Peter", emp3.getFirstName());
        assertEquals("Jones", emp3.getLastName());
        assertEquals(80000.0, emp3.getSalary());
        assertEquals("2", emp3.getManagerId().get());
    }

    @Test
    void readEmployees_emptyCsv_throwsIllegalArgumentException() throws IOException {
        String csvContent = "";
        Files.writeString(testCsvFile, csvContent);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> csvReader.readEmployees(testCsvFile.toString()));
        assertTrue(thrown.getMessage().contains("CSV file is empty or header is missing."));
    }

    @Test
    void readEmployees_missingFile_throwsIOException() {
        assertThrows(IOException.class, () -> csvReader.readEmployees("nonexistent.csv"));
    }

    @Test
    void readEmployees_missingHeader_throwsIllegalArgumentException() throws IOException {
        String csvContent = "1,John,Doe,60000,null"; // No header row
        Files.writeString(testCsvFile, csvContent);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> csvReader.readEmployees(testCsvFile.toString()));
        assertTrue(thrown.getMessage().contains("CSV header does not match expected format."));
    }

    @Test
    void readEmployees_incorrectHeader_throwsIllegalArgumentException() throws IOException {
        String csvContent = "id,name,surname,salary,managerId\n" +
                "1,John,Doe,60000,null";
        Files.writeString(testCsvFile, csvContent);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> csvReader.readEmployees(testCsvFile.toString()));
        assertTrue(thrown.getMessage().contains("CSV header does not match expected format."));
    }

    @Test
    void readEmployees_reorderedHeader_parsesCorrectly() throws IOException {
        String csvContent = "firstName,id,lastName,managerId,salary\n" +
                "John,1,Doe,null,60000\n" +
                "Jane,2,Smith,1,75000";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertNotNull(employees);
        assertEquals(2, employees.size());

        Employee emp1 = employees.get(0);
        assertEquals("1", emp1.getId());
        assertEquals("John", emp1.getFirstName());
        assertEquals("Doe", emp1.getLastName());
        assertEquals(60000.0, emp1.getSalary());
        assertFalse(emp1.getManagerId().isPresent());

        Employee emp2 = employees.get(1);
        assertEquals("2", emp2.getId());
        assertEquals("Jane", emp2.getFirstName());
        assertEquals("Smith", emp2.getLastName());
        assertEquals(75000.0, emp2.getSalary());
        assertEquals("1", emp2.getManagerId().get());
    }

    @Test
    void readEmployees_invalidSalaryFormat_skipsRow() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,John,Doe,ABC,null";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertTrue(employees.isEmpty());
    }

    @Test
    void readEmployees_negativeSalary_skipsRow() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,John,Doe,-10000,null";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertTrue(employees.isEmpty());
    }

    @Test
    void readEmployees_missingEmployeeId_skipsRow() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                ",John,Doe,60000,null";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertTrue(employees.isEmpty());
    }

    @Test
    void readEmployees_missingFirstName_skipsRow() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,,Doe,60000,null";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertTrue(employees.isEmpty());
    }

    @Test
    void readEmployees_missingLastName_skipsRow() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,John,,60000,null";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertTrue(employees.isEmpty());
    }

    @Test
    void readEmployees_incorrectColumnCount_skipsRow() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,John,Doe,60000"; // Missing ManagerId
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertTrue(employees.isEmpty());
    }

    @Test
    void readEmployees_managerIdNullString_parsesAsNull() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,John,Doe,60000,null";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertFalse(employees.get(0).getManagerId().isPresent());
    }

    @Test
    void readEmployees_managerIdEmptyString_parsesAsNull() throws IOException {
        String csvContent = "id,firstName,lastName,salary,managerId\n" +
                "1,John,Doe,60000,";
        Files.writeString(testCsvFile, csvContent);

        List<Employee> employees = csvReader.readEmployees(testCsvFile.toString());

        assertFalse(employees.get(0).getManagerId().isPresent());
    }
}