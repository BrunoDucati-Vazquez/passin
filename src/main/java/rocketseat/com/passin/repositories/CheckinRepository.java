package rocketseat.com.passin.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rocketseat.com.passin.domains.attendee.Attendee;
import rocketseat.com.passin.domains.checkin.Checkin;



public interface CheckinRepository  extends JpaRepository<Checkin, Integer>  {
    
    Optional<Checkin> findByAttendee(Attendee attendee);
}
