package rocketseat.com.passin.domains.event.exceptions;

@Deprecated
class EventFullExpection extends EventFullException {
    EventFullExpection(String eventId) {
        super(eventId);
    }
}
