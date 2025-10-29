package swissre.codetest.condition;

import swissre.codetest.model.Employee;
import swissre.codetest.service.OrganizationService;
import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.result.ReportingLineAnalysisResult;
import swissre.codetest.result.AnalysisDetails;

import java.util.Collections;
import java.util.List;

public class LongReportingLineCondition implements EmployeeCondition {

    private static final String CONDITION_NAME = "Long Reporting Line";
    private static final int MAX_MANAGERS_BETWEEN_CEO = 4;

    @Override
    public List<BaseAnalysisResult> analyze(Employee employee, OrganizationService organizationService) {
        if (employee.isCEO()) {
            return Collections.emptyList();
        }

        int managersCount = organizationService.getManagersCountToCEO(employee);
        // managersCount is the total number of managers in the chain including the CEO.
        // So, managers *between* the employee and CEO is managersCount - 1.
        // We want to flag if (managersCount - 1) > MAX_MANAGERS_BETWEEN_CEO
        // which simplifies to managersCount > MAX_MANAGERS_BETWEEN_CEO + 1
        if (managersCount > MAX_MANAGERS_BETWEEN_CEO + 1) {
            int exceedsBy = managersCount - (MAX_MANAGERS_BETWEEN_CEO + 1);
            // Make message more concise, details will be logged by App.java
            String message = String.format("Employee %s (%s) has a reporting line which is too long.. Actual Managers: %d, Max Allowed: %d, Exceeds By: %d",
                    employee.getFirstName() + " " + employee.getLastName(), employee.getId(), managersCount - 1, MAX_MANAGERS_BETWEEN_CEO, exceedsBy);
            return Collections.singletonList(new ReportingLineAnalysisResult(new AnalysisDetails(employee.getId(), employee.getFirstName() + " " + employee.getLastName(), CONDITION_NAME, true, message), managersCount - 1, MAX_MANAGERS_BETWEEN_CEO, exceedsBy));
        }
        return Collections.emptyList();
    }

    @Override
    public String getName() {
        return CONDITION_NAME;
    }
}