package swissre.codetest.condition;

import org.junit.jupiter.api.Test;
import swissre.codetest.model.Employee;
import swissre.codetest.service.OrganizationService;
import swissre.codetest.result.BaseAnalysisResult;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SalaryBoundConditionTest {

    @Test
    void testLowSalaryCondition() {
        OrganizationService organizationService = mock(OrganizationService.class);
        Employee manager = new Employee("1", "John", "Doe", 50000, "10");

        when(organizationService.isManager(manager.getId())).thenReturn(true);
        when(organizationService.getAverageSubordinateSalary(manager.getId())).thenReturn(Optional.of(60000.0));

        SalaryBoundCondition condition = new SalaryBoundCondition(20.0, ComparisonType.LOWER_BOUND, "Low Salary");
        List<BaseAnalysisResult> results = condition.analyze(manager, organizationService);

        assertEquals(1, results.size());
        assertTrue(results.get(0).isViolated());
        assertEquals("Low Salary", results.get(0).getConditionName());
        assertEquals("Manager John Doe (1) earns less than they should.. Expected: 72000.00, Actual: 50000.00, Difference: 22000.00", results.get(0).getMessage());
    }

    @Test
    void testHighSalaryCondition() {
        OrganizationService organizationService = mock(OrganizationService.class);
        Employee manager = new Employee("1", "John", "Doe", 80000, "10");

        when(organizationService.isManager(manager.getId())).thenReturn(true);
        when(organizationService.getAverageSubordinateSalary(manager.getId())).thenReturn(Optional.of(50000.0));

        SalaryBoundCondition condition = new SalaryBoundCondition(50.0, ComparisonType.UPPER_BOUND, "High Salary");
        List<BaseAnalysisResult> results = condition.analyze(manager, organizationService);

        assertEquals(1, results.size());
        assertTrue(results.get(0).isViolated());
        assertEquals("High Salary", results.get(0).getConditionName());
        assertEquals("Manager John Doe (1) earns more than they should.. Expected: 75000.00, Actual: 80000.00, Difference: 5000.00", results.get(0).getMessage());
    }

    @Test
    void testNoViolation() {
        OrganizationService organizationService = mock(OrganizationService.class);
        Employee manager = new Employee("1", "John", "Doe", 60000, "10");

        when(organizationService.isManager(manager.getId())).thenReturn(true);
        when(organizationService.getAverageSubordinateSalary(manager.getId())).thenReturn(Optional.of(50000.0));

        SalaryBoundCondition condition = new SalaryBoundCondition(20.0, ComparisonType.LOWER_BOUND, "Low Salary");
        List<BaseAnalysisResult> results = condition.analyze(manager, organizationService);

        assertTrue(results.isEmpty());
    }
}
