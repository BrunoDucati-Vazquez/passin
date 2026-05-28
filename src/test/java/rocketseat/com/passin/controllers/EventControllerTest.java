package rocketseat.com.passin.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import rocketseat.com.passin.domains.attendee.Attendee;
import rocketseat.com.passin.domains.event.Event;
import rocketseat.com.passin.dto.attendee.AttendeeRequestDTO;
import rocketseat.com.passin.dto.events.EventRequestDTO;
import rocketseat.com.passin.repositories.AttendeeRepository;
import rocketseat.com.passin.repositories.CheckinRepository;
import rocketseat.com.passin.repositories.EventRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class EventControllerTest {

    @Autowired WebApplicationContext context;
    @Autowired ObjectMapper objectMapper;
    @Autowired EventRepository eventRepository;
    @Autowired AttendeeRepository attendeeRepository;
    @Autowired CheckinRepository checkinRepository;

    MockMvc mockMvc;

    private static final String EVENT_ID = "evt-test-" + UUID.randomUUID().toString().substring(0, 8);

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        checkinRepository.deleteAll();
        attendeeRepository.deleteAll();
        eventRepository.deleteAll();

        Event event = new Event();
        event.setId(EVENT_ID);
        event.setTitle("Spring Boot Workshop");
        event.setDetails("A hands-on workshop about Spring Boot");
        event.setSlug("spring-boot-workshop-abc12345");
        event.setMaximumAttendees(5);
        eventRepository.save(event);
    }

    // -------------------------------------------------------------------------
    // POST /events
    // -------------------------------------------------------------------------

    @Test
    void createEvent_shouldReturn201AndEventId() throws Exception {
        EventRequestDTO body = new EventRequestDTO("Clean Code Seminar", "Robert C. Martin's principles", 50);

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(header().string("Location", containsString("/events/")));
    }

    // -------------------------------------------------------------------------
    // GET /events/{eventId}
    // -------------------------------------------------------------------------

    @Test
    void getEvent_existingId_shouldReturn200WithEventDetails() throws Exception {
        mockMvc.perform(get("/events/{eventId}", EVENT_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.event.id").value(EVENT_ID))
            .andExpect(jsonPath("$.event.title").value("Spring Boot Workshop"))
            .andExpect(jsonPath("$.event.slug").value("spring-boot-workshop-abc12345"))
            .andExpect(jsonPath("$.event.maximumAttendees").value(5))
            .andExpect(jsonPath("$.event.attendeesAmount").value(0));
    }

    @Test
    void getEvent_unknownId_shouldReturn404() throws Exception {
        mockMvc.perform(get("/events/{eventId}", "non-existent-id"))
            .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------------------------
    // GET /events/attendees/{eventId}
    // -------------------------------------------------------------------------

    @Test
    void getEventAttendees_shouldReturnRegisteredAttendeesWithNullCheckInTime() throws Exception {
        saveAttendee("att-001", "Alice", "alice@example.com");
        saveAttendee("att-002", "Bob",   "bob@example.com");

        mockMvc.perform(get("/events/attendees/{eventId}", EVENT_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.attendees", hasSize(2)))
            .andExpect(jsonPath("$.attendees[*].name", hasItems("Alice", "Bob")))
            .andExpect(jsonPath("$.attendees[*].checkInTime", everyItem(nullValue())));
    }

    // -------------------------------------------------------------------------
    // POST /events/{eventId}/attendees
    // -------------------------------------------------------------------------

    @Test
    void registerAttendee_newEmail_shouldReturn201WithLocationHeader() throws Exception {
        AttendeeRequestDTO body = new AttendeeRequestDTO("Carol", "carol@example.com");

        mockMvc.perform(post("/events/{eventId}/attendees", EVENT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.attendeeId").isNotEmpty())
            .andExpect(header().string("Location", containsString("/badge")));
    }

    @Test
    void registerAttendee_unknownEvent_shouldReturn404() throws Exception {
        AttendeeRequestDTO body = new AttendeeRequestDTO("Carol", "carol@example.com");

        mockMvc.perform(post("/events/{eventId}/attendees", "non-existent-event")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isNotFound());
    }

    @Test
    void registerAttendee_duplicateEmail_shouldReturn409WithMessage() throws Exception {
        saveAttendee("att-001", "Carol", "carol@example.com");

        AttendeeRequestDTO body = new AttendeeRequestDTO("Carol Again", "carol@example.com");

        mockMvc.perform(post("/events/{eventId}/attendees", EVENT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(content().string(containsString("carol@example.com")));
    }

    @Test
    void registerAttendee_eventFull_shouldReturn409WithEventIdInMessage() throws Exception {
        for (int i = 0; i < 5; i++) {
            saveAttendee("att-fill-" + i, "User " + i, "user" + i + "@example.com");
        }

        AttendeeRequestDTO body = new AttendeeRequestDTO("Overflow", "overflow@example.com");

        mockMvc.perform(post("/events/{eventId}/attendees", EVENT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(content().string(containsString(EVENT_ID)));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void saveAttendee(String id, String name, String email) {
        Event event = eventRepository.findById(EVENT_ID).orElseThrow();
        Attendee attendee = new Attendee();
        attendee.setId(id);
        attendee.setName(name);
        attendee.setEmail(email);
        attendee.setEvent(event);
        attendee.setCreatedAt(LocalDateTime.now());
        attendeeRepository.save(attendee);
    }
}
