package rocketseat.com.passin.dto.attendee;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Details of a registered attendee")
public record AttendeeDetails(
    @Schema(description = "Unique identifier of the attendee", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    String id,

    @Schema(description = "Full name of the attendee", example = "Jane Doe")
    String name,

    @Schema(description = "E-mail address of the attendee", example = "jane.doe@example.com")
    String email,

    @Schema(description = "Date and time of registration")
    LocalDateTime createdAt,

    @Schema(description = "Date and time of check-in, or null if not yet checked in")
    LocalDateTime checkInTime
) {}
