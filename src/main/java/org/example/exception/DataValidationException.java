package org.example.exception;

import java.util.List;

/** Veri doğrulama kurallarından biri ihlal edildiğinde fırlatılır. */
public class DataValidationException extends AppException {

    private final List<String> violations;

    public DataValidationException(String context, List<String> violations) {
        super(context + " doğrulaması başarısız: " + String.join("; ", violations));
        this.violations = List.copyOf(violations);
    }

    public List<String> violations() {
        return violations;
    }
}
