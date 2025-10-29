package swissre.codetest.repository;

import swissre.codetest.model.Employee;

import java.io.IOException;
import java.util.List;

public interface EmployeeRepository {
    List<Employee> findAllEmployees() throws IOException;
}
