package rocketseat.com.passin.domains.attendee.exceptions;

public class AttendeeAlreadyRegistered extends RuntimeException {
    public AttendeeAlreadyRegistered(String email, String eventId) {
        super("Attendee with email " + email + " is already registered for event with ID: " + eventId);
    }
}
