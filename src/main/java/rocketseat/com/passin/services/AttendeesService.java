package rocketseat.com.passin.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rocketseat.com.passin.domains.attendee.Attendee;
import rocketseat.com.passin.domains.attendee.exceptions.AttendeeAlreadyRegistered;
import rocketseat.com.passin.domains.attendee.exceptions.AttendeeNotFound;
import rocketseat.com.passin.domains.checkin.Checkin;
import rocketseat.com.passin.domains.checkin.Exceptions.CheckInAlreadyExists;
import rocketseat.com.passin.dto.attendee.AttendeeBadgeDTO;
import rocketseat.com.passin.dto.attendee.AttendeeBadgeResponseDTO;
import rocketseat.com.passin.dto.attendee.AttendeeDetails;
import rocketseat.com.passin.dto.attendee.AttendeesListResponseDTO;
import rocketseat.com.passin.repositories.AttendeeRepository;
import rocketseat.com.passin.repositories.CheckinRepository;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class AttendeesService {

    private final AttendeeRepository attendeeRepository;
    private final CheckinRepository checkInRepository;

    public List<Attendee> getAllAttendeesFromEvents(String eventId) {
        return this.attendeeRepository.findByEventId(eventId);
    }

    public AttendeesListResponseDTO getEventsAttendees(String eventId) {
        List<Attendee> attendeesList = this.attendeeRepository.findByEventId(eventId);
        List<AttendeeDetails> attendeesDetailsList = attendeesList.stream()
            .map(attendee -> {
                Optional<Checkin> checkIn = this.checkInRepository.findByAttendee(attendee);
                LocalDateTime checkInTime = checkIn.isPresent() ? checkIn.get().getCreatedAt() : null;
                return new AttendeeDetails(attendee.getId(), attendee.getName(), attendee.getEmail(), attendee.getCreatedAt(), checkInTime);
            })
            .toList();
        return new AttendeesListResponseDTO(attendeesDetailsList);
    }

    public void verifyAttendeeSubscription(String eventId, String email) {
        Optional<Attendee> isAttendeeRegistered = this.attendeeRepository.findByEventIdAndEmail(eventId, email);
        if (isAttendeeRegistered.isPresent()) {
            throw new AttendeeAlreadyRegistered(email, eventId);
        }
    }

    public Attendee registerAttendee(Attendee newAttendee) {
        this.attendeeRepository.save(newAttendee);
        return newAttendee;
    }

    public Integer checkInAttendee(String attendeeId) {
        Attendee attendee = this.attendeeRepository.findById(attendeeId)
            .orElseThrow(() -> new AttendeeNotFound(attendeeId));

        Optional<Checkin> existingCheckIn = this.checkInRepository.findByAttendee(attendee);
        if (existingCheckIn.isPresent()) {
            throw new CheckInAlreadyExists(attendeeId);
        }

        Checkin newCheckIn = new Checkin();
        newCheckIn.setAttendee(attendee);
        newCheckIn.setCreatedAt(LocalDateTime.now());
        Checkin saved = this.checkInRepository.save(newCheckIn);
        return saved.getId();
    }

    public AttendeeBadgeResponseDTO getAttendeeBadge(String attendeeId, UriComponentsBuilder uriBuilder) {
        Attendee attendee = this.attendeeRepository.findById(attendeeId)
            .orElseThrow(() -> new AttendeeNotFound(attendeeId));

        var uri = uriBuilder.path("/attendees/{attendeesId}/check-in").buildAndExpand(attendee.getId()).toUri();
        AttendeeBadgeDTO badge = new AttendeeBadgeDTO(attendee.getName(), attendee.getEmail(), uri.toString(), attendee.getEvent().getId());
        return new AttendeeBadgeResponseDTO(badge);
    }
}
