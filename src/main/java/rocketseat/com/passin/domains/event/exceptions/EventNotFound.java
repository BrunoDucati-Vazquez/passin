package rocketseat.com.passin.domains.event.exceptions;

public class EventNotFound extends RuntimeException {
    public EventNotFound(String eventId) {
        super("Event not found with ID: " + eventId);
    }
    
}
