package rocketseat.com.passin.dto.attendee;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Attendee badge containing identification and check-in link")
public record AttendeeBadgeDTO(
    @Schema(description = "Full name of the attendee", example = "Jane Doe")
    String name,

    @Schema(description = "E-mail address of the attendee", example = "jane.doe@example.com")
    String email,

    @Schema(description = "Pre-built URL the attendee can use to check in", example = "http://localhost:8080/attendees/a1b2c3d4/check-in")
    String checkInUrl,

    @Schema(description = "UUID of the event the attendee is registered for", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    String eventId
) {}
