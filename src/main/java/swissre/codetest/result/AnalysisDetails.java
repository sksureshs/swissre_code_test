package swissre.codetest.result;

public class AnalysisDetails {
    private final String employeeId;
    private final String employeeName;
    private final String conditionName;
    private final boolean violated;
    private final String message;

    public AnalysisDetails(String employeeId, String employeeName, String conditionName, boolean violated, String message) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.conditionName = conditionName;
        this.violated = violated;
        this.message = message;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getConditionName() {
        return conditionName;
    }

    public boolean isViolated() {
        return violated;
    }

    public String getMessage() {
        return message;
    }
}
