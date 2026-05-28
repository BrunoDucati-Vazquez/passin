package rocketseat.com.passin.Controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import rocketseat.com.passin.dto.attendee.AttendeeIdDTO;
import rocketseat.com.passin.dto.attendee.AttendeeRequestDTO;
import rocketseat.com.passin.dto.attendee.AttendeesListResponseDTO;
import rocketseat.com.passin.dto.events.EventIdDTO;
import rocketseat.com.passin.dto.events.EventRequestDTO;
import rocketseat.com.passin.dto.events.EventResponseDTO;
import rocketseat.com.passin.services.AttendeesService;
import rocketseat.com.passin.services.EventService;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Manage events and attendee registrations")
public class EventController {

    @Autowired
    private EventService eventService;

    @Autowired
    private AttendeesService attendeesService;

    @GetMapping("/{eventId}")
    @Operation(summary = "Get event details", description = "Returns the details of a specific event including the current number of registered attendees.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event found"),
        @ApiResponse(responseCode = "404", description = "Event not found")
    })
    public ResponseEntity<EventResponseDTO> getEvent(
            @Parameter(description = "UUID of the event", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
            @PathVariable String eventId) {
        EventResponseDTO event = this.eventService.getEventDetail(eventId);
        return ResponseEntity.ok(event);
    }

    @GetMapping("/attendees/{eventId}")
    @Operation(summary = "List event attendees", description = "Returns all attendees registered for the given event, including their check-in time if already checked in.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Attendee list returned"),
        @ApiResponse(responseCode = "404", description = "Event not found")
    })
    public ResponseEntity<AttendeesListResponseDTO> getEventAttendees(
            @Parameter(description = "UUID of the event", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
            @PathVariable String eventId) {
        AttendeesListResponseDTO attendees = this.attendeesService.getEventsAttendees(eventId);
        return ResponseEntity.ok(attendees);
    }

    @PostMapping
    @Operation(summary = "Create event", description = "Creates a new event. A unique slug is automatically generated from the title.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Event created — Location header contains the new event URL")
    })
    public ResponseEntity<EventIdDTO> createEvent(@RequestBody EventRequestDTO body, UriComponentsBuilder uriBuilder) {
        EventIdDTO createdEvent = this.eventService.createEvent(body);

        var uri = uriBuilder.path("/events/{id}").buildAndExpand(createdEvent.id()).toUri();
        return ResponseEntity.created(uri).body(createdEvent);
    }

    @PostMapping("/{eventId}/attendees")
    @Operation(summary = "Register attendee for event", description = "Registers an attendee for the given event. Fails if the attendee's e-mail is already registered for the same event, or if the event has reached its maximum capacity.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Attendee registered — Location header contains the attendee badge URL"),
        @ApiResponse(responseCode = "404", description = "Event not found"),
        @ApiResponse(responseCode = "409", description = "Attendee already registered or event is full")
    })
    public ResponseEntity<AttendeeIdDTO> registerAttendee(
            @Parameter(description = "UUID of the event", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
            @PathVariable String eventId,
            @RequestBody AttendeeRequestDTO body) {
        AttendeeIdDTO attendeeId = this.eventService.registerAttendeeOnEvent(eventId, body);

        var uri = UriComponentsBuilder.fromPath("/attendees/{AttendeeId}/badge").buildAndExpand(attendeeId.attendeeId()).toUri();
        return ResponseEntity.created(uri).body(attendeeId);
    }
}
