package swissre.codetest.report;

import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.result.ReportingLineAnalysisResult;
import swissre.codetest.result.SalaryAnalysisResult;
import swissre.codetest.result.AnalysisDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class AnalysisResultReporterTest {

    @Mock
    private Logger logger;

    @InjectMocks
    private AnalysisResultReporter reporter;

    @Test
    public void testReportWithSalaryAnalysisResult() {
        SalaryAnalysisResult result = new SalaryAnalysisResult(new AnalysisDetails("1", "John Doe", "Low Salary", true, "Manager John Doe (1) earns less than they should.. Expected: 50000.00, Actual: 40000.00, Difference: 10000.00"), 50000, 40000, 10000);
        reporter.report(result, logger);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(logger).info(captor.capture());

        String expectedMessage = " Employee ID: 1, Name: John Doe, Details: Manager John Doe (1) earns less than they should.. Expected: 50000.00, Actual: 40000.00, Difference: 10000.00. Expected: 50000.00, Actual: 40000.00, Difference: 10000.00";
        String actualMessage = captor.getValue();

        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    public void testReportWithReportingLineAnalysisResult() {
        ReportingLineAnalysisResult result = new ReportingLineAnalysisResult(new AnalysisDetails("2", "Jane Smith", "Long Reporting Line", true, "Employee Jane Smith (2) has a reporting line which is too long.. Actual Managers: 5, Max Allowed: 4, Exceeds By: 1"), 5, 4, 1);
        reporter.report(result, logger);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(logger).info(captor.capture());

        String expectedMessage = " Employee ID: 2, Name: Jane Smith, Details: Employee Jane Smith (2) has a reporting line which is too long.. Actual Managers: 5, Max Allowed: 4, Exceeds By: 1. Actual Managers: 5, Max Allowed: 4, Exceeds By: 1";
        String actualMessage = captor.getValue();

        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    public void testReportWithGenericBaseAnalysisResult() {
        BaseAnalysisResult result = new BaseAnalysisResult(new AnalysisDetails("3", "Peter Jones", "Generic Condition", true, "Generic issue")) {};
        reporter.report(result, logger);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(logger).info(captor.capture());

        String expectedMessage = " Employee ID: 3, Name: Peter Jones, Details: Generic issue";
        String actualMessage = captor.getValue();

        assertEquals(expectedMessage, actualMessage);
    }
}