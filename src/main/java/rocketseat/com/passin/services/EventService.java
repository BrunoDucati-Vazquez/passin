package rocketseat.com.passin.services;

import java.text.Normalizer;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rocketseat.com.passin.domains.attendee.Attendee;
import rocketseat.com.passin.domains.event.Event;
import rocketseat.com.passin.domains.event.exceptions.EventFullException;
import rocketseat.com.passin.domains.event.exceptions.EventNotFound;
import rocketseat.com.passin.dto.attendee.AttendeeIdDTO;
import rocketseat.com.passin.dto.attendee.AttendeeRequestDTO;
import rocketseat.com.passin.dto.events.EventIdDTO;
import rocketseat.com.passin.dto.events.EventRequestDTO;
import rocketseat.com.passin.dto.events.EventResponseDTO;
import rocketseat.com.passin.repositories.EventRepository;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final AttendeesService attendeesService;

    public EventResponseDTO getEventDetail(String eventId) {
        Event event = this.eventRepository.findById(eventId).orElseThrow(
                      () -> new EventNotFound(eventId));

        List<Attendee> attendees = this.attendeesService.getAllAttendeesFromEvents(eventId);
        Integer attendeesAmount = attendees.size();
        return new EventResponseDTO(event, attendeesAmount);
    }

    public EventIdDTO createEvent(EventRequestDTO eventDTO) {
        Event newEvent = new Event();
        newEvent.setTitle(eventDTO.title());
        newEvent.setDetails(eventDTO.details());
        newEvent.setMaximumAttendees(eventDTO.maximumAttendees());
        newEvent.setSlug(this.createSlug(eventDTO.title()));
        this.eventRepository.save(newEvent);

        return new EventIdDTO(newEvent.getId());
    }

    private String createSlug(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        String slug = normalized
            .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
            .toLowerCase()
            .replaceAll("[^\\w\\s]", "")
            .replaceAll("\\s+", "-");
        return slug + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    public AttendeeIdDTO registerAttendeeOnEvent(String eventId, AttendeeRequestDTO attendeeDTO) {
        this.attendeesService.verifyAttendeeSubscription(eventId, attendeeDTO.email());

        Event event = this.getEventById(eventId);
        List<Attendee> attendees = this.attendeesService.getAllAttendeesFromEvents(eventId);

        if (attendees.size() >= event.getMaximumAttendees()) {
            throw new EventFullException(eventId);
        }

        Attendee newAttendee = new Attendee();
        newAttendee.setName(attendeeDTO.name());
        newAttendee.setEmail(attendeeDTO.email());
        newAttendee.setCreatedAt(java.time.LocalDateTime.now());
        newAttendee.setEvent(event);
        this.attendeesService.registerAttendee(newAttendee);

        return new AttendeeIdDTO(newAttendee.getId());
    }

    public Event getEventById(String eventId) {
        return this.eventRepository.findById(eventId).orElseThrow(
                      () -> new EventNotFound(eventId));
    }
}
