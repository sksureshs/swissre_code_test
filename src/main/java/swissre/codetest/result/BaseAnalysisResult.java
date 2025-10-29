package swissre.codetest.result;

public abstract class BaseAnalysisResult {
    private final AnalysisDetails details;

    public BaseAnalysisResult(AnalysisDetails details) {
        this.details = details;
    }

    public String getEmployeeId() {
        return details.getEmployeeId();
    }

    public String getEmployeeName() {
        return details.getEmployeeName();
    }

    public String getConditionName() {
        return details.getConditionName();
    }

    public boolean isViolated() {
        return details.isViolated();
    }

    public String getMessage() {
        return details.getMessage();
    }
}
