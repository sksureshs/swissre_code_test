package swissre.codetest.report;

import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.result.ReportingLineAnalysisResult;
import swissre.codetest.result.SalaryAnalysisResult;
import org.slf4j.Logger;

public class AnalysisResultReporter {

    public void report(BaseAnalysisResult result, Logger logger) {
        if (result instanceof SalaryAnalysisResult) {
            SalaryAnalysisResult sar = (SalaryAnalysisResult) result;
            // Construct the entire message as a single string using String.format
            String fullMessage = String.format(" Employee ID: %s, Name: %s, Details: %s. Expected: %.2f, Actual: %.2f, Difference: %.2f",
                    sar.getEmployeeId(), sar.getEmployeeName(), sar.getMessage(),
                    sar.getExpectedSalary(), sar.getActualSalary(), sar.getSalaryDifference());
            logger.info(fullMessage);
        } else if (result instanceof ReportingLineAnalysisResult) {
            ReportingLineAnalysisResult rlar = (ReportingLineAnalysisResult) result;
            // Construct the entire message as a single string using String.format
            String fullMessage = String.format(" Employee ID: %s, Name: %s, Details: %s. Actual Managers: %d, Max Allowed: %d, Exceeds By: %d",
                    rlar.getEmployeeId(), rlar.getEmployeeName(), rlar.getMessage(),
                    rlar.getActualManagersCount(), rlar.getMaxAllowedManagersCount(), rlar.getExceedsBy());
            logger.info(fullMessage);
        } else {
            // For generic BaseAnalysisResult, log the basic details
            String fullMessage = String.format(" Employee ID: %s, Name: %s, Details: %s",
                    result.getEmployeeId(), result.getEmployeeName(), result.getMessage());
            logger.info(fullMessage);
        }
    }
}