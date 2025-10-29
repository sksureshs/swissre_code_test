package swissre.codetest.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeTest {

    @Test
    public void testEmployee() {
        Employee employee = new Employee("1", "John", "Doe", 50000, "2");

        assertEquals("1", employee.getId());
        assertEquals("John", employee.getFirstName());
        assertEquals("Doe", employee.getLastName());
        assertEquals(50000, employee.getSalary());
        assertEquals(Optional.of("2"), employee.getManagerId());
        assertFalse(employee.isCEO());
    }

    @Test
    public void testCEO() {
        Employee ceo = new Employee("1", "John", "Doe", 100000, null);

        assertTrue(ceo.isCEO());
        assertEquals(Optional.empty(), ceo.getManagerId());
    }

    @Test
    public void testEquals() {
        Employee employee1 = new Employee("1", "John", "Doe", 50000, "2");
        Employee employee2 = new Employee("1", "John", "Doe", 50000, "2");
        Employee employee3 = new Employee("2", "Jane", "Smith", 60000, "1");

        assertEquals(employee1, employee2);
        assertNotEquals(employee1, employee3);
    }

    @Test
    public void testHashCode() {
        Employee employee1 = new Employee("1", "John", "Doe", 50000, "2");
        Employee employee2 = new Employee("1", "John", "Doe", 50000, "2");

        assertEquals(employee1.hashCode(), employee2.hashCode());
    }
}

