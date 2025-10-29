package swissre.codetest.result;

public class SalaryAnalysisResult extends BaseAnalysisResult {
    private final double expectedSalary;
    private final double actualSalary;
    private final double salaryDifference;

    public SalaryAnalysisResult(AnalysisDetails details, double expectedSalary, double actualSalary, double salaryDifference) {
        super(details);
        this.expectedSalary = expectedSalary;
        this.actualSalary = actualSalary;
        this.salaryDifference = salaryDifference;
    }

    public double getExpectedSalary() {
        return expectedSalary;
    }

    public double getActualSalary() {
        return actualSalary;
    }

    public double getSalaryDifference() {
        return salaryDifference;
    }

    @Override
    public String toString() {
        return "SalaryAnalysisResult{" +
               "employeeId='" + getEmployeeId() + "'" +
               ", employeeName='" + getEmployeeName() + "'" +
               ", conditionName='" + getConditionName() + "'" +
               ", violated=" + isViolated() +
               ", message='" + getMessage() + "'" +
               ", expectedSalary=" + expectedSalary +
               ", actualSalary=" + actualSalary +
               ", salaryDifference=" + salaryDifference +
               '}';
    }
}
