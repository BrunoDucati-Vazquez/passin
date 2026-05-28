package rocketseat.com.passin.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import rocketseat.com.passin.domains.attendee.Attendee;
import rocketseat.com.passin.domains.checkin.Checkin;
import rocketseat.com.passin.domains.event.Event;
import rocketseat.com.passin.repositories.AttendeeRepository;
import rocketseat.com.passin.repositories.CheckinRepository;
import rocketseat.com.passin.repositories.EventRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class AttendeeControllerTest {

    @Autowired WebApplicationContext context;
    @Autowired EventRepository eventRepository;
    @Autowired AttendeeRepository attendeeRepository;
    @Autowired CheckinRepository checkinRepository;

    MockMvc mockMvc;

    private static final String EVENT_ID    = "evt-att-" + UUID.randomUUID().toString().substring(0, 8);
    private static final String ATTENDEE_ID = "att-test-" + UUID.randomUUID().toString().substring(0, 8);

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        checkinRepository.deleteAll();
        attendeeRepository.deleteAll();
        eventRepository.deleteAll();

        Event event = new Event();
        event.setId(EVENT_ID);
        event.setTitle("Test Event");
        event.setDetails("Details");
        event.setSlug("test-event-xyz99999");
        event.setMaximumAttendees(10);
        eventRepository.save(event);

        Attendee attendee = new Attendee();
        attendee.setId(ATTENDEE_ID);
        attendee.setName("Jane Doe");
        attendee.setEmail("jane.doe@example.com");
        attendee.setEvent(event);
        attendee.setCreatedAt(LocalDateTime.now());
        attendeeRepository.save(attendee);
    }

    // -------------------------------------------------------------------------
    // GET /attendees/{attendeeId}/badge
    // -------------------------------------------------------------------------

    @Test
    void getAttendeeBadge_existingAttendee_shouldReturn200WithBadge() throws Exception {
        mockMvc.perform(get("/attendees/{attendeeId}/badge", ATTENDEE_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.badge.name").value("Jane Doe"))
            .andExpect(jsonPath("$.badge.email").value("jane.doe@example.com"))
            .andExpect(jsonPath("$.badge.eventId").value(EVENT_ID))
            .andExpect(jsonPath("$.badge.checkInUrl", notNullValue()));
    }

    @Test
    void getAttendeeBadge_unknownAttendee_shouldReturn404() throws Exception {
        mockMvc.perform(get("/attendees/{attendeeId}/badge", "non-existent-attendee"))
            .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------------------------
    // POST /attendees/{attendeeId}/checkin
    // -------------------------------------------------------------------------

    @Test
    void checkIn_firstTime_shouldReturn201WithCheckInId() throws Exception {
        mockMvc.perform(post("/attendees/{attendeeId}/checkin", ATTENDEE_ID))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.checkInId", notNullValue()))
            .andExpect(header().string("Location", containsString("/badge")));
    }

    @Test
    void checkIn_unknownAttendee_shouldReturn404() throws Exception {
        mockMvc.perform(post("/attendees/{attendeeId}/checkin", "non-existent-attendee"))
            .andExpect(status().isNotFound());
    }

    @Test
    void checkIn_alreadyCheckedIn_shouldReturn409WithMessage() throws Exception {
        Attendee attendee = attendeeRepository.findById(ATTENDEE_ID).orElseThrow();
        Checkin checkin = new Checkin();
        checkin.setAttendee(attendee);
        checkin.setCreatedAt(LocalDateTime.now());
        checkinRepository.save(checkin);

        mockMvc.perform(post("/attendees/{attendeeId}/checkin", ATTENDEE_ID))
            .andExpect(status().isConflict())
            .andExpect(content().string(containsString(ATTENDEE_ID)));
    }
}
