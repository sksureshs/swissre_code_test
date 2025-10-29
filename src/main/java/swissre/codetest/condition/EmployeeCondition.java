package swissre.codetest.condition;

import swissre.codetest.model.Employee;
import swissre.codetest.service.OrganizationService;
import swissre.codetest.result.BaseAnalysisResult;

import java.util.List;

public interface EmployeeCondition {
    List<BaseAnalysisResult> analyze(Employee employee, OrganizationService organizationService);
    String getName();
}