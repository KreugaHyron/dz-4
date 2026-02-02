public class RequestStats {
    long totalProcessed = 0;
    long totalProcessingMillis = 0;
    public void record(long processingMillis) {
        totalProcessed++;
        totalProcessingMillis += processingMillis;
    }
    public double averageMillis() {
        return totalProcessed == 0 ? 0.0 : ((double) totalProcessingMillis) / totalProcessed;
    }
    @Override
    public String toString() {
        return "RequestStats{totalProcessed=" + totalProcessed + ", totalProcessingMillis=" + totalProcessingMillis + ", avgMillis=" + String.format("%.2f", averageMillis()) + '}';
    }
}
