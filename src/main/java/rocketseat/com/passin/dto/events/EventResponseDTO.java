package rocketseat.com.passin.dto.events;

import lombok.Getter;
import lombok.Setter;
import rocketseat.com.passin.domains.event.Event;

@Getter
@Setter
public class EventResponseDTO {
    EventDetailDTO event;

    public EventResponseDTO (Event event, Integer attendeesAmount) {
        this.event = new EventDetailDTO(
            event.getId(),
            event.getTitle(),
            event.getDetails(),
            event.getSlug(),
            event.getMaximumAttendees(),
            attendeesAmount
        );
    }
}
