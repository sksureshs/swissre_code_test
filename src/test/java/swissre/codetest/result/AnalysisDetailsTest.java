package swissre.codetest.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalysisDetailsTest {

    @Test
    public void testAnalysisDetails() {
        AnalysisDetails details = new AnalysisDetails("1", "John Doe", "Low Salary", true, "Manager John Doe (1) earns less than they should.");

        assertEquals("1", details.getEmployeeId());
        assertEquals("John Doe", details.getEmployeeName());
        assertEquals("Low Salary", details.getConditionName());
        assertEquals(true, details.isViolated());
        assertEquals("Manager John Doe (1) earns less than they should.", details.getMessage());
    }
}
