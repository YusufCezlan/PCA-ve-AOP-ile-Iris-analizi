package org.example.exception;

/**
 * Uygulamadaki tüm alan (domain) hatalarının temel sınıfı.
 * {@code handled} bayrağı, hatanın AOP hata yönetimi katmanında bir kez
 * loglandığını işaretler; böylece iç içe çağrılarda aynı hata tekrar tekrar loglanmaz.
 */
public class AppException extends RuntimeException {

    private boolean handled;

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }

    public boolean isHandled() {
        return handled;
    }

    public void markHandled() {
        this.handled = true;
    }
}
