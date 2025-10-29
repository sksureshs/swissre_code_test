package swissre.codetest.result;

public class ReportingLineAnalysisResult extends BaseAnalysisResult {
    private final int actualManagersCount;
    private final int maxAllowedManagersCount;
    private final int exceedsBy;

    public ReportingLineAnalysisResult(AnalysisDetails details, int actualManagersCount, int maxAllowedManagersCount, int exceedsBy) {
        super(details);
        this.actualManagersCount = actualManagersCount;
        this.maxAllowedManagersCount = maxAllowedManagersCount;
        this.exceedsBy = exceedsBy;
    }

    public int getActualManagersCount() {
        return actualManagersCount;
    }

    public int getMaxAllowedManagersCount() {
        return maxAllowedManagersCount;
    }

    public int getExceedsBy() {
        return exceedsBy;
    }

    @Override
    public String toString() {
        return "ReportingLineAnalysisResult{" +
               "super=" + super.toString() +
               ", actualManagersCount=" + actualManagersCount +
               ", maxAllowedManagersCount=" + maxAllowedManagersCount +
               ", exceedsBy=" + exceedsBy +
               '}';
    }
}
