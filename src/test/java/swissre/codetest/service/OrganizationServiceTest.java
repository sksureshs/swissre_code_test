package swissre.codetest.service;

import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.condition.EmployeeCondition;
import swissre.codetest.condition.ComparisonType;
import swissre.codetest.condition.SalaryBoundCondition;
import swissre.codetest.condition.LongReportingLineCondition;
import swissre.codetest.result.ReportingLineAnalysisResult;
import swissre.codetest.result.SalaryAnalysisResult;
import swissre.codetest.model.Employee;
import swissre.codetest.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    private List<Employee> baseEmployees;

    @BeforeEach
    void setUp() {
        // CEO
        Employee ceo = new Employee("1", "John", "Doe", 200000.0, null);

        // Managers directly under CEO
        Employee managerA = new Employee("2", "Jane", "Smith", 150000.0, "1");
        Employee managerB = new Employee("3", "Peter", "Jones", 140000.0, "1");

        // Subordinates under Manager A
        Employee subA1 = new Employee("4", "Mary", "Brown", 80000.0, "2");
        Employee subA2 = new Employee("5", "David", "Green", 70000.0, "2");

        // Subordinates under Manager B
        Employee subB1 = new Employee("6", "Sarah", "White", 60000.0, "3");
        Employee subB2 = new Employee("7", "Michael", "Black", 50000.0, "3");

        // Manager C (under SubA1) - for long reporting line test
        Employee managerC = new Employee("8", "Emily", "Davis", 100000.0, "4"); // Manager under subA1
        Employee subC1 = new Employee("9", "Chris", "Miller", 40000.0, "8");
        Employee subC2 = new Employee("10", "Anna", "Wilson", 30000.0, "8");

        // Employee with a very long reporting line (CEO -> A -> SubA1 -> C -> SubC1 -> D -> E -> F -> G)
        Employee managerD = new Employee("11", "Mark", "Taylor", 70000.0, "9"); // under subC1
        Employee managerE = new Employee("12", "Laura", "Moore", 60000.0, "11"); // under managerD
        Employee managerF = new Employee("13", "Paul", "Clark", 50000.0, "12"); // under managerE
        Employee employeeG = new Employee("14", "Jessica", "Hall", 40000.0, "13"); // under managerF

        baseEmployees = Arrays.asList(
                ceo, managerA, managerB, subA1, subA2, subB1, subB2, managerC, subC1, subC2,
                managerD, managerE, managerF, employeeG
        );
    }

    private EmployeeRepository createMockRepository(List<Employee> employeesToReturn) {
        return new EmployeeRepository() {
            @Override
            public List<Employee> findAllEmployees() throws IOException {
                return employeesToReturn;
            }
        };
    }

    @Test
    void runAnalysis_identifiesAllViolations() {
        // Add a low salaried manager scenario
        Employee lowSalariedManager = new Employee("15", "Low", "Manager", 40000.0, "1");
        Employee lowSub1 = new Employee("16", "LowSub", "One", 50000.0, "15");
        Employee lowSub2 = new Employee("17", "LowSub", "Two", 60000.0, "15");
        List<Employee> testEmployees = new java.util.ArrayList<>(baseEmployees);
        testEmployees.add(lowSalariedManager);
        testEmployees.add(lowSub1);
        testEmployees.add(lowSub2);

        OrganizationService service = new OrganizationService(createMockRepository(testEmployees));

        List<EmployeeCondition> conditions = Arrays.asList(
                new SalaryBoundCondition(20.0, ComparisonType.LOWER_BOUND, "Low Salary"),
                new SalaryBoundCondition(50.0, ComparisonType.UPPER_BOUND, "High Salary"),
                new LongReportingLineCondition()
        );

        List<BaseAnalysisResult> results = service.runAnalysis(conditions);

        // Filter violated results
        Map<String, List<BaseAnalysisResult>> violatedResults = results.stream()
                .filter(BaseAnalysisResult::isViolated)
                .collect(Collectors.groupingBy(BaseAnalysisResult::getConditionName));

        // Assert Low Salary Condition
        assertTrue(violatedResults.containsKey("Low Salary"));
        List<BaseAnalysisResult> lowSalaryViolations = violatedResults.get("Low Salary");
        assertEquals(4, lowSalaryViolations.size());
        assertTrue(lowSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("4") && r instanceof SalaryAnalysisResult));
        assertTrue(lowSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("9") && r instanceof SalaryAnalysisResult));
        assertTrue(lowSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("11") && r instanceof SalaryAnalysisResult));
        assertTrue(lowSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("15") && r instanceof SalaryAnalysisResult));
        assertEquals(26000.0, lowSalaryViolations.stream().filter(r -> r.getEmployeeId().equals("15")).map(r -> (SalaryAnalysisResult)r).findFirst().get().getSalaryDifference(), 0.01);

        // Assert High Salary Condition
        assertTrue(violatedResults.containsKey("High Salary"));
        List<BaseAnalysisResult> highSalaryViolations = violatedResults.get("High Salary");
        assertEquals(4, highSalaryViolations.size());
        assertTrue(highSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("1") && r instanceof SalaryAnalysisResult));
        assertTrue(highSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("2") && r instanceof SalaryAnalysisResult));
        assertTrue(highSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("3") && r instanceof SalaryAnalysisResult));
        assertTrue(highSalaryViolations.stream().anyMatch(r -> r.getEmployeeId().equals("8") && r instanceof SalaryAnalysisResult));

        // Assert Long Reporting Line Condition
        assertTrue(violatedResults.containsKey("Long Reporting Line"));
        List<BaseAnalysisResult> longReportingLineViolations = violatedResults.get("Long Reporting Line");
        assertEquals(3, longReportingLineViolations.size());
        assertTrue(longReportingLineViolations.stream().anyMatch(r -> r.getEmployeeId().equals("12") && r instanceof ReportingLineAnalysisResult));
        assertTrue(longReportingLineViolations.stream().anyMatch(r -> r.getEmployeeId().equals("13") && r instanceof ReportingLineAnalysisResult));
        assertTrue(longReportingLineViolations.stream().anyMatch(r -> r.getEmployeeId().equals("14") && r instanceof ReportingLineAnalysisResult));
        assertEquals(1, longReportingLineViolations.stream().filter(r -> r.getEmployeeId().equals("12")).map(r -> (ReportingLineAnalysisResult)r).findFirst().get().getExceedsBy());
    }

    @Test
    void organizationService_noCEO_throwsException() {
        List<Employee> employeesWithoutCEO = Arrays.asList(
                new Employee("1", "John", "Doe", 100000.0, "2")
        );
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new OrganizationService(createMockRepository(employeesWithoutCEO)));
        assertTrue(thrown.getMessage().contains("No CEO found"));
    }

    @Test
    void organizationService_multipleCEOs_throwsException() {
        Employee ceo1 = new Employee("1", "John", "Doe", 200000.0, null);
        Employee ceo2 = new Employee("2", "Jane", "Smith", 150000.0, null);
        List<Employee> employeesWithMultipleCEOs = Arrays.asList(ceo1, ceo2);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new OrganizationService(createMockRepository(employeesWithMultipleCEOs)));
        assertTrue(thrown.getMessage().contains("Multiple CEOs found"));
    }

    @Test
    void organizationService_emptyEmployeeList_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new OrganizationService(createMockRepository(Collections.emptyList())));
        assertTrue(thrown.getMessage().contains("No CEO found"));
    }

    @Test
    void organizationService_orphanedEmployee_throwsException() {
        Employee ceo = new Employee("1", "John", "Doe", 200000.0, null);
        Employee orphanedEmployee = new Employee("2", "Jane", "Smith", 100000.0, "999"); // Manager 999 does not exist
        List<Employee> employeesWithOrphan = Arrays.asList(ceo, orphanedEmployee);

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> new OrganizationService(createMockRepository(employeesWithOrphan)));
        assertTrue(thrown.getMessage().contains("Orphaned employee detected"));
    }

    @Test
    void organizationService_circularReporting_throwsException() {
        Employee ceo = new Employee("1", "John", "Doe", 200000.0, null);
        Employee empA = new Employee("2", "Emp", "A", 100000.0, "3"); // A reports to B
        Employee empB = new Employee("3", "Emp", "B", 120000.0, "2"); // B reports to A (circular)
        List<Employee> employeesWithCircularReporting = Arrays.asList(ceo, empA, empB);

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> new OrganizationService(createMockRepository(employeesWithCircularReporting)));
        assertTrue(thrown.getMessage().contains("Circular reporting detected"));
    }

    @Test
    void getManagersCountToCEO_directReportToCEO_returnsOne() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        Employee managerA = baseEmployees.get(1); // ManagerA reports to CEO
        assertEquals(1, service.getManagersCountToCEO(managerA));
    }

    @Test
    void getManagersCountToCEO_correctlyCounts() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        // CEO (1)
        // ManagerA (2) - 1 manager
        // SubA1 (4) - 2 managers
        // ManagerC (8) - 3 managers
        // SubC1 (9) - 4 managers
        // ManagerD (11) - 5 managers
        // ManagerE (12) - 6 managers
        // ManagerF (13) - 7 managers
        // EmployeeG (14) - 8 managers

        assertEquals(0, service.getManagersCountToCEO(baseEmployees.get(0))); // CEO
        assertEquals(1, service.getManagersCountToCEO(baseEmployees.get(1))); // ManagerA
        assertEquals(2, service.getManagersCountToCEO(baseEmployees.get(3))); // SubA1
        assertEquals(3, service.getManagersCountToCEO(baseEmployees.get(7))); // ManagerC
        assertEquals(4, service.getManagersCountToCEO(baseEmployees.get(8))); // SubC1
        assertEquals(5, service.getManagersCountToCEO(baseEmployees.get(10))); // ManagerD
        assertEquals(6, service.getManagersCountToCEO(baseEmployees.get(11))); // ManagerE
        assertEquals(7, service.getManagersCountToCEO(baseEmployees.get(12))); // ManagerF
        assertEquals(8, service.getManagersCountToCEO(baseEmployees.get(13))); // EmployeeG
    }

    @Test
    void isManager_withSubordinates_returnsTrue() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        assertTrue(service.isManager("1")); // CEO is a manager
        assertTrue(service.isManager("2")); // ManagerA is a manager
    }

    @Test
    void isManager_noSubordinates_returnsFalse() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        assertFalse(service.isManager("5")); // Subordinate with no reports
        assertFalse(service.isManager("999")); // Non existent employee
    }

    @Test
    void getEmployeeById_existingId_returnsEmployee() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        Employee employee = service.getEmployeeById("1");
        assertNotNull(employee);
        assertEquals("1", employee.getId());
    }

    @Test
    void getEmployeeById_nonExistingId_returnsNull() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        Employee employee = service.getEmployeeById("999");
        assertNull(employee);
    }

    @Test
    void getAverageSubordinateSalary_managerWithSubordinates_returnsAverage() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        Optional<Double> avgSalary = service.getAverageSubordinateSalary("2"); // ManagerA has subA1 (80k) and subA2 (70k)
        assertTrue(avgSalary.isPresent());
        assertEquals(75000.0, avgSalary.get(), 0.01);
    }

    @Test
    void getAverageSubordinateSalary_managerWithNoSubordinates_returnsEmptyOptional() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        Optional<Double> avgSalary = service.getAverageSubordinateSalary("5"); // SubA2 has no subordinates
        assertFalse(avgSalary.isPresent());
    }

    @Test
    void getAverageSubordinateSalary_nonExistentManager_returnsEmptyOptional() {
        OrganizationService service = new OrganizationService(createMockRepository(baseEmployees));
        Optional<Double> avgSalary = service.getAverageSubordinateSalary("999"); // Non-existent employee ID
        assertFalse(avgSalary.isPresent());
    }

    @Test
    void organizationService_validData_initializesCorrectly() throws IOException {
        List<Employee> validEmployees = Arrays.asList(
                new Employee("1", "CEO", "Boss", 200000.0, null),
                new Employee("2", "Manager", "One", 100000.0, "1")
        );
        assertDoesNotThrow(() -> new OrganizationService(createMockRepository(validEmployees)));
    }

    @Test
    void runAnalysis_noViolations_returnsEmptyList() {
        List<Employee> noViolationEmployees = Arrays.asList(
                new Employee("1", "CEO", "Boss", 200000.0, null),
                new Employee("2", "Manager", "One", 100000.0, "1"),
                new Employee("3", "Staff", "One", 50000.0, "2")
        );
        OrganizationService service = new OrganizationService(createMockRepository(noViolationEmployees));

        List<EmployeeCondition> conditions = Arrays.asList(
                new SalaryBoundCondition(20.0, ComparisonType.LOWER_BOUND, "Low Salary"),
                new LongReportingLineCondition()
        );

        List<BaseAnalysisResult> results = service.runAnalysis(conditions);
        assertTrue(results.isEmpty());
    }

    @Test
    void runAnalysis_singleViolationType_returnsOnlyThatType() {
        List<Employee> singleViolationEmployees = Arrays.asList(
                new Employee("1", "CEO", "Boss", 200000.0, null),
                new Employee("2", "Manager", "One", 10000.0, "1"), // Manager with low salary
                new Employee("3", "Staff", "One", 50000.0, "2")
        );
        OrganizationService service = new OrganizationService(createMockRepository(singleViolationEmployees));

        List<EmployeeCondition> conditions = Arrays.asList(
                new SalaryBoundCondition(20.0, ComparisonType.LOWER_BOUND, "Low Salary"),
                new LongReportingLineCondition()
        );

        List<BaseAnalysisResult> results = service.runAnalysis(conditions);

        assertEquals(1, results.size());
        assertTrue(results.get(0) instanceof SalaryAnalysisResult);
        assertEquals("Low Salary", results.get(0).getConditionName());
    }
}