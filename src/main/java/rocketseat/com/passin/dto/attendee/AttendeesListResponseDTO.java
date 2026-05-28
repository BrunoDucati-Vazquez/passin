package rocketseat.com.passin.dto.attendee;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AttendeesListResponseDTO {
    List<AttendeeDetails> attendees;
}
