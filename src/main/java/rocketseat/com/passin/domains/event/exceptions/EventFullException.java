package rocketseat.com.passin.domains.event.exceptions;

public class EventFullException extends RuntimeException {
    public EventFullException(String eventId) {
        super("Event with ID: " + eventId + " has reached maximum attendees limit.");
    }
}
