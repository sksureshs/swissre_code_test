package swissre.codetest.condition;

import swissre.codetest.model.Employee;
import swissre.codetest.service.OrganizationService;
import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.result.ReportingLineAnalysisResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LongReportingLineConditionTest {

    @Mock
    private OrganizationService organizationService;

    private LongReportingLineCondition condition;

    @BeforeEach
    void setUp() {
        condition = new LongReportingLineCondition();
    }

    @Test
    void analyze_employeeWithLongReportingLine_returnsViolation() {
        Employee employee = new Employee("1", "John", "Doe", 100000, "2");

        when(organizationService.getManagersCountToCEO(employee)).thenReturn(6); // 5 managers between employee and CEO

        List<BaseAnalysisResult> results = condition.analyze(employee, organizationService);

        assertFalse(results.isEmpty());
        assertEquals(1, results.size());
        assertTrue(results.get(0) instanceof ReportingLineAnalysisResult);
        ReportingLineAnalysisResult result = (ReportingLineAnalysisResult) results.get(0);
        assertEquals("1", result.getEmployeeId());
        assertEquals("John Doe", result.getEmployeeName());
        assertTrue(result.isViolated());
        assertEquals("Long Reporting Line", result.getConditionName());
        assertEquals(5, result.getActualManagersCount());
        assertEquals(4, result.getMaxAllowedManagersCount());
        assertEquals(1, result.getExceedsBy());
    }

    @Test
    void analyze_employeeWithAcceptableReportingLine_returnsEmptyList() {
        Employee employee = new Employee("1", "John", "Doe", 100000, "2");

        when(organizationService.getManagersCountToCEO(employee)).thenReturn(4); // 3 managers between employee and CEO

        List<BaseAnalysisResult> results = condition.analyze(employee, organizationService);

        assertTrue(results.isEmpty());
    }

    @Test
    void analyze_ceo_returnsEmptyList() {
        Employee ceo = new Employee("1", "John", "Doe", 100000, null);

        List<BaseAnalysisResult> results = condition.analyze(ceo, organizationService);

        assertTrue(results.isEmpty());
    }

    @Test
    void getName_returnsCorrectName() {
        assertEquals("Long Reporting Line", condition.getName());
    }
}