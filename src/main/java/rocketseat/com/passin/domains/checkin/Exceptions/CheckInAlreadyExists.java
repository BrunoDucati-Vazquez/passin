package rocketseat.com.passin.domains.checkin.Exceptions;

public class CheckInAlreadyExists extends RuntimeException {
    public CheckInAlreadyExists(String attendeeId) {
        super("Check-in already exists for attendee with ID: " + attendeeId);
    }
}
