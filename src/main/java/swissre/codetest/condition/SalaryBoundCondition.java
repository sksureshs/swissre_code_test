package swissre.codetest.condition;

import swissre.codetest.model.Employee;
import swissre.codetest.service.OrganizationService;
import swissre.codetest.result.BaseAnalysisResult;
import swissre.codetest.result.SalaryAnalysisResult;
import swissre.codetest.result.AnalysisDetails;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class SalaryBoundCondition implements EmployeeCondition {

    private final double percentage;
    private final ComparisonType comparisonType;
    private final String conditionName;

    public SalaryBoundCondition(double percentage, ComparisonType comparisonType, String conditionName) {
        this.percentage = percentage;
        this.comparisonType = comparisonType;
        this.conditionName = conditionName;
    }

    @Override
    public List<BaseAnalysisResult> analyze(Employee manager, OrganizationService organizationService) {
        if (!organizationService.isManager(manager.getId())) {
            return Collections.emptyList();
        }

        Optional<Double> averageSubordinateSalary = organizationService.getAverageSubordinateSalary(manager.getId());

        if (averageSubordinateSalary.isPresent() && averageSubordinateSalary.get() > 0) {
            double bound = averageSubordinateSalary.get() * (1 + (percentage / 100.0));
            boolean violated = false;
            if (comparisonType == ComparisonType.LOWER_BOUND && manager.getSalary() < bound) {
                violated = true;
            } else if (comparisonType == ComparisonType.UPPER_BOUND && manager.getSalary() > bound) {
                violated = true;
            }

            if (violated) {
                double difference = Math.abs(manager.getSalary() - bound);
                String message = String.format("Manager %s (%s) earns %s than they should.. Expected: %.2f, Actual: %.2f, Difference: %.2f",
                        manager.getFirstName() + " " + manager.getLastName(), manager.getId(),
                        comparisonType == ComparisonType.LOWER_BOUND ? "less" : "more", bound, manager.getSalary(), difference);
                return Collections.singletonList(new SalaryAnalysisResult(new AnalysisDetails(manager.getId(), manager.getFirstName() + " " + manager.getLastName(), conditionName, true, message), bound, manager.getSalary(), difference));
            }
        }
        return Collections.emptyList();
    }

    @Override
    public String getName() {
        return conditionName;
    }
}
