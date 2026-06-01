A PSU bank client reported the following error intermittently at peak load. Answer the three questions below the trace in ANALYSIS.md or as comments in Task2Analysis.java.

ERROR 2024-04-10 09:14:33 [http-nio-8080-exec-23]
  c.s.dlp.service.StatementProcessorService - Processing failed
 
java.util.ConcurrentModificationException
  at java.util.ArrayList$Itr.checkForComodification(ArrayList.java:911)
  at java.util.ArrayList$Itr.next(ArrayList.java:861)
  at c.s.dlp.service.StatementProcessorService
       .filterTransactions(StatementProcessorService.java:142)
  at c.s.dlp.service.StatementProcessorService
       .processStatement(StatementProcessorService.java:98)
  at c.s.dlp.controller.StatementController
       .upload(StatementController.java:67)

Answer the following three questions:
1.	What is the exact cause of ConcurrentModificationException in Java?

 Ans:  ConcurrentModificationException occurs when a collection is structurally modified while it is being iterated using a fail-fast iterator.

For example, an ArrayList iterator maintains an internal expectedModCount. Whenever the list is structurally modified (add/remove/clear), the list's modCount changes.

During iteration:

Iterator<Transaction> itr = transactions.iterator();

while (itr.hasNext()) {
    Transaction tx = itr.next(); // checkForComodification() happens here
}

The iterator checks:

if (modCount != expectedModCount)
    throw new ConcurrentModificationException();

If the collection was modified outside the iterator after iteration started, the exception is thrown.


2.	What code pattern at line 142 most likely triggered this error?
Ans:
     Most likely something similar to:
transactions.forEach(tx -> {
    if (shouldRemove(tx)) {
        transactions.remove(tx);
    }
});

The key problem is:

Iterating a collection and modifying the same collection through the collection API instead of through the iterator.

3.	Provide the minimal code change (one or two lines) that resolves this safely.

Ans:transactions.remove(tx);

to:

itr.remove();

Use of same iterator remove rather than other methods.
