package metrics;

public class Metrics {
    public long startTimeNs;
    public long elapsedNs;
    public long dfsVisits = 0;
    public long dfsEdgeChecks = 0;
    public long kahnPushes = 0;
    public long kahnPops = 0;
    public long relaxations = 0;

    public void start() { startTimeNs = System.nanoTime(); }
    public void stop() { elapsedNs = System.nanoTime() - startTimeNs; }
}
