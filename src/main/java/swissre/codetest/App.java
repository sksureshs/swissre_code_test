package swissre.codetest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import swissre.codetest.condition.EmployeeCondition;
import swissre.codetest.condition.ComparisonType;
import swissre.codetest.condition.SalaryBoundCondition;
import swissre.codetest.condition.LongReportingLineCondition;
import swissre.codetest.repository.CsvEmployeeRepository;
import swissre.codetest.repository.EmployeeRepository;
import swissre.codetest.report.AnalysisResultReporter;
import swissre.codetest.service.AnalysisService;
import swissre.codetest.service.OrganizationService;

import java.util.Arrays;
import java.util.List;

public class App {
    private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        String csvFilePath;
        if (args.length == 0) {
            LOGGER.error("Usage: mvn exec:java -Dexec.args=\"<csv-file-path>\"");
            return;
        }

        LOGGER.info("Starting employee organization analysis application...");

        csvFilePath = args[0];

        try {
            EmployeeRepository employeeRepository = new CsvEmployeeRepository(csvFilePath);
            OrganizationService organizationService = new OrganizationService(employeeRepository);

            List<EmployeeCondition> conditions = Arrays.asList(
                    new SalaryBoundCondition(20.0, ComparisonType.LOWER_BOUND, "Low Salary"),
                    new SalaryBoundCondition(50.0, ComparisonType.UPPER_BOUND, "High Salary"),
                    new LongReportingLineCondition()
            );

            AnalysisResultReporter reporter = new AnalysisResultReporter();
            AnalysisService analysisService = new AnalysisService(organizationService, conditions, reporter);

            analysisService.runAndReportAnalysis();

        } catch (IllegalArgumentException e) {
            LOGGER.error("Configuration error: {}", e.getMessage());
        } catch (Exception e) {
            LOGGER.error("An unexpected error occurred during analysis.", e);
        }

        LOGGER.info("Application finished.");
    }
}