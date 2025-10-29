package swissre.codetest.condition;

import org.junit.jupiter.api.Test;
import swissre.codetest.result.ReportingLineAnalysisResult;
import swissre.codetest.result.AnalysisDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReportingLineAnalysisResultTest {

    @Test
    public void testReportingLineAnalysisResult() {
        ReportingLineAnalysisResult result = new ReportingLineAnalysisResult(new AnalysisDetails("2", "Jane Smith", "Long Reporting Line", true, "Employee Jane Smith (2) has a reporting line which is too long.. Actual Managers: 5, Max Allowed: 4, Exceeds By: 1"), 5, 4, 1);

        assertEquals(5, result.getActualManagersCount());
        assertEquals(4, result.getMaxAllowedManagersCount());
        assertEquals(1, result.getExceedsBy());
        assertEquals("2", result.getEmployeeId());
        assertEquals("Jane Smith", result.getEmployeeName());
        assertEquals("Long Reporting Line", result.getConditionName());
        assertEquals(true, result.isViolated());
        assertEquals("Employee Jane Smith (2) has a reporting line which is too long.. Actual Managers: 5, Max Allowed: 4, Exceeds By: 1", result.getMessage());
    }
}
