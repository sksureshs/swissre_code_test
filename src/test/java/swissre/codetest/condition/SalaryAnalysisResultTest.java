package swissre.codetest.condition;

import org.junit.jupiter.api.Test;
import swissre.codetest.result.SalaryAnalysisResult;
import swissre.codetest.result.AnalysisDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SalaryAnalysisResultTest {

    @Test
    public void testSalaryAnalysisResult() {
        SalaryAnalysisResult result = new SalaryAnalysisResult(new AnalysisDetails("1", "John Doe", "Low Salary", true, "Manager John Doe (1) earns less than they should.. Expected: 50000.00, Actual: 40000.00, Difference: 10000.00"), 50000, 40000, 10000);

        assertEquals(50000, result.getExpectedSalary());
        assertEquals(40000, result.getActualSalary());
        assertEquals(10000, result.getSalaryDifference());
        assertEquals("1", result.getEmployeeId());
        assertEquals("John Doe", result.getEmployeeName());
        assertEquals("Low Salary", result.getConditionName());
        assertEquals(true, result.isViolated());
        assertEquals("Manager John Doe (1) earns less than they should.. Expected: 50000.00, Actual: 40000.00, Difference: 10000.00", result.getMessage());
    }
}
