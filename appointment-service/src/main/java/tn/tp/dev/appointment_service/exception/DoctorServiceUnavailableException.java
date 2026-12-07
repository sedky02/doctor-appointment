package tn.tp.dev.appointment_service.exception;

public class DoctorServiceUnavailableException extends RuntimeException {

    public DoctorServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
