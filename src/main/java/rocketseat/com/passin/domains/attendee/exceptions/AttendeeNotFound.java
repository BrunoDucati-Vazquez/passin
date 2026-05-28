package rocketseat.com.passin.domains.attendee.exceptions;

public class AttendeeNotFound extends RuntimeException {
    public AttendeeNotFound(String attendeeId) {
        super("Attendee not found with ID: " + attendeeId);
    }
}
