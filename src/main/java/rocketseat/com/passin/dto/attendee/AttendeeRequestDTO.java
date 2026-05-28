package rocketseat.com.passin.dto.attendee;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Payload to register an attendee for an event")
public record AttendeeRequestDTO(
    @Schema(description = "Full name of the attendee", example = "Jane Doe")
    String name,

    @Schema(description = "E-mail address of the attendee (must be unique per event)", example = "jane.doe@example.com")
    String email
) {}
