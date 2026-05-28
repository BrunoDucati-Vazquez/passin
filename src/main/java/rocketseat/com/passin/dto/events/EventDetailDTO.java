package rocketseat.com.passin.dto.events;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Full details of an event")
public record EventDetailDTO(
    @Schema(description = "Unique identifier of the event", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    String id,

    @Schema(description = "Event title", example = "Java Conference 2025")
    String title,

    @Schema(description = "Additional details about the event", example = "A full-day event covering the latest Java features")
    String details,

    @Schema(description = "URL-friendly slug generated from the title", example = "java-conference-2025-a1b2c3d4")
    String slug,

    @Schema(description = "Maximum number of attendees allowed", example = "100")
    Integer maximumAttendees,

    @Schema(description = "Current number of registered attendees", example = "42")
    Integer attendeesAmount
) {}
