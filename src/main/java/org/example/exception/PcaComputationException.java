package org.example.exception;

/** PCA hesaplaması sırasında oluşan beklenmeyen çalışma zamanı hataları için sarmalayıcı. */
public class PcaComputationException extends AppException {

    public PcaComputationException(String message, Throwable cause) {
        super(message, cause);
    }
}
