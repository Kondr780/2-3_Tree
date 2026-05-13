public class OperationResult {
    private final boolean successful;
    private final long operations;
    private final long timeNs;

    public OperationResult(boolean successful, long operations, long timeNs) {
        this.successful = successful;
        this.operations = operations;
        this.timeNs = timeNs;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public long getOperations() {
        return operations;
    }

    public long getTimeNs() {
        return timeNs;
    }
}
