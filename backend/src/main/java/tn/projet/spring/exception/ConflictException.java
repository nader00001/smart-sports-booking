package tn.projet.spring.exception;

/** The request is valid but conflicts with existing data (slot already booked, email already used...). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
