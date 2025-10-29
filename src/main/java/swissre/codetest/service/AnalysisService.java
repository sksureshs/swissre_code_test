package swissre.codetest.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.condition.EmployeeCondition;
import swissre.codetest.report.AnalysisResultReporter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalysisService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AnalysisService.class);

    private final OrganizationService organizationService;
    private final List<EmployeeCondition> conditions;
    private final AnalysisResultReporter reporter;

    public AnalysisService(OrganizationService organizationService, List<EmployeeCondition> conditions, AnalysisResultReporter reporter) {
        this.organizationService = organizationService;
        this.conditions = conditions;
        this.reporter = reporter;
    }

    public void runAndReportAnalysis() {
        List<BaseAnalysisResult> results = organizationService.runAnalysis(conditions);

        Map<String, List<BaseAnalysisResult>> groupedResults = results.stream()
                .filter(BaseAnalysisResult::isViolated)
                .collect(Collectors.groupingBy(BaseAnalysisResult::getConditionName));

        LOGGER.info("\n--- Analysis Results ---");

        for (EmployeeCondition condition : conditions) {
            String conditionName = condition.getName();
            LOGGER.info("\n\nCondition: {}", conditionName);
            if (groupedResults.containsKey(conditionName)) {
                List<BaseAnalysisResult> conditionResults = groupedResults.get(conditionName);
                conditionResults.forEach(result -> reporter.report(result, LOGGER));
            } else {
                LOGGER.info("No results found for condition: {}.", conditionName);
            }
        }

        if (groupedResults.isEmpty()) {
            LOGGER.info("\nOverall: No issues found based on the defined conditions.");
        }
    }
}
