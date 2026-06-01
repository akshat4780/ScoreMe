T5	Fix: Exception Handling in DocumentValidator
Marks: 25  |  Fix 4 distinct issues; annotate each with // FIX:
  MAINTENANCE      PERFORMANCE    

The support team reports that logs are flooded with stack traces even for expected validation failures, making real errors impossible to find. The catch block is also silently swallowing exceptions in some flows.

public ValidationResult validate(Document doc) {
    try {
        if (doc == null) {
            throw new RuntimeException("Document is null");
        }
        String content = doc.extractContent();
        if (content.isEmpty()) {
            throw new RuntimeException("Empty content");
        }
        return runValidationRules(content);
 
    } catch (Exception e) {
        e.printStackTrace();                    // issue 1
        return null;                            // issue 2
    }
}
 
public void validateBatch(List<Document> docs) {
    for (Document doc : docs) {
        try {
            ValidationResult r = validate(doc);
            if (r.isValid()) {                  // issue 3
                saveResult(r);
            }
        } catch (Exception e) {
            // silent — swallowed completely    // issue 4
        }
    }
}

Use SLF4J logger. Distinguish expected validation failures from unexpected runtime errors. Do not change runValidationRules() or saveResult().


Ans:private static final Logger log =
        LoggerFactory.getLogger(YourClassName.class);
		
		public ValidationResult validate(Document doc) {

       try {
        if (doc == null) {
            throw new RuntimeException("Document is null");
        }
        String content = doc.extractContent();
        if (content.isEmpty()) {
            throw new RuntimeException("Empty content");
        }
        return runValidationRules(content);
 
    } catch (Exception e) {


        // FIX: expected business validation failure → INFO/WARN, no stack trace flood
        log.warn("Validation failed for document: {}", ve.getMessage());

        return throw new RuntimeException(ve.getMessage());

    } 
}

public void validateBatch(List<Document> docs) {

    for (Document doc : docs) {

        try {

            ValidationResult r = validate(doc);

            // FIX: protect against null defensively (extra safety)
            if (r != null && r.isValid()) {
                saveResult(r);
            }

        } catch (Exception e) {

            // FIX: do NOT swallow silently
            log.error("Unexpected batch processing error for document", e);
        }
    }
}
