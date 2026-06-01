T3	Fix: Thread-safety in BankStatementBatchProcessor
Marks: 20  |  Fix the counter; explain the bug in // FIX: comment
  CONCURRENCY    

This processor runs in a multi-threaded environment (thread pool of 10). The processedCount value at end of each run is inconsistent — it often reports fewer records than were actually processed.

public class BankStatementBatchProcessor {
 
    private int processedCount = 0;
 
    public void process(List<StatementRecord> records) {
        ExecutorService executor = Executors.newFixedThreadPool(10);
 
        for (StatementRecord record : records) {
            executor.submit(() -> {
                processRecord(record);
                processedCount++;   // <-- inconsistent in production
            });
        }
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);
    }
 
    public int getProcessedCount() {
        return processedCount;
    }
}

Constraint: Fix only the counter mechanism. Do not change the threading logic, pool size, or processRecord().


Ans:public class BankStatementBatchProcessor {

    private final AtomicInteger processedCount = new AtomicInteger();//FIX: Use AtomicInteger to prevent race condition for example two diffrenrt threads reads the same
     //	processedCount value 3 and update and write to 4 which is expected 5 one less than the required

    public void process(List<StatementRecord> records)
            throws InterruptedException {

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        for (StatementRecord record : records) {
            executor.submit(() -> {
                processRecord(record);
                processedCount.incrementAndGet();
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);
    }

    public int getProcessedCount() {
        return processedCount.get();
    }
}