package rocketseat.com.passin.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import rocketseat.com.passin.domains.attendee.exceptions.AttendeeAlreadyRegistered;
import rocketseat.com.passin.domains.attendee.exceptions.AttendeeNotFound;
import rocketseat.com.passin.domains.checkin.Exceptions.CheckInAlreadyExists;
import rocketseat.com.passin.domains.event.exceptions.EventFullException;
import rocketseat.com.passin.domains.event.exceptions.EventNotFound;

@ControllerAdvice
public class ExceptionEntityHandler {

    @ExceptionHandler(EventNotFound.class)
    public ResponseEntity<String> handleEventNotFound(EventNotFound exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(EventFullException.class)
    public ResponseEntity<String> handleEventFull(EventFullException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(AttendeeNotFound.class)
    public ResponseEntity<String> handleAttendeeNotFound(AttendeeNotFound exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(AttendeeAlreadyRegistered.class)
    public ResponseEntity<String> handleAttendeeAlreadyRegistered(AttendeeAlreadyRegistered exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(CheckInAlreadyExists.class)
    public ResponseEntity<String> handleCheckInAlreadyExists(CheckInAlreadyExists exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }
}
