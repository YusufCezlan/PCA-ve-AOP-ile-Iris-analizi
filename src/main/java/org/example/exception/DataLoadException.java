package org.example.exception;

/** Veri seti okunamadığında fırlatılır. */
public class DataLoadException extends AppException {

    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
