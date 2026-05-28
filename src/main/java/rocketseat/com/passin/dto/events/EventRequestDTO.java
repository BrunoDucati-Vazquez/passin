package rocketseat.com.passin.dto.events;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Payload to create a new event")
public record EventRequestDTO(
    @Schema(description = "Event title", example = "Java Conference 2025")
    String title,

    @Schema(description = "Additional details about the event", example = "A full-day event covering the latest Java features")
    String details,

    @Schema(description = "Maximum number of attendees allowed", example = "100")
    Integer maximumAttendees
) {}
