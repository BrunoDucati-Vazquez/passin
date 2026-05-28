package rocketseat.com.passin.services;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rocketseat.com.passin.domains.attendee.Attendee;
import rocketseat.com.passin.domains.checkin.Checkin;
import rocketseat.com.passin.domains.checkin.Exceptions.CheckInAlreadyExists;
import rocketseat.com.passin.repositories.CheckinRepository;

@Service
@RequiredArgsConstructor
public class CheckInService {

    private final CheckinRepository checkInRepository;

    public void registerCheckIn(Attendee attendee) {
        this.verifyCheckIfExists(attendee);

        Checkin newCheckIn = new Checkin();
        newCheckIn.setAttendee(attendee);
        newCheckIn.setCreatedAt(LocalDateTime.now());
        this.checkInRepository.save(newCheckIn);
    }

    private void verifyCheckIfExists(Attendee attendee) {
        Optional<Checkin> checkIn = this.checkInRepository.findByAttendee(attendee);
        if (checkIn.isPresent()) {
            throw new CheckInAlreadyExists(attendee.getId());
        }
    }

    public Optional<Checkin> getCheckIn(Attendee attendee) {
        return this.checkInRepository.findByAttendee(attendee);
    }
}
