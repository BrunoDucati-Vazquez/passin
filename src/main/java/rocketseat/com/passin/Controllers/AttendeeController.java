package rocketseat.com.passin.Controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import rocketseat.com.passin.dto.attendee.AttendeeBadgeResponseDTO;
import rocketseat.com.passin.dto.checkin.CheckInResponseDTO;
import rocketseat.com.passin.services.AttendeesService;

@RestController
@RequestMapping("/attendees")
@Tag(name = "Attendees", description = "Retrieve attendee badges and perform check-ins")
public class AttendeeController {

    @Autowired
    private AttendeesService attendeesService;

    @GetMapping("{attendeeId}/badge")
    @Operation(summary = "Get attendee badge", description = "Returns the attendee's badge information including their name, e-mail, event ID, and a pre-built check-in URL.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Badge returned"),
        @ApiResponse(responseCode = "404", description = "Attendee not found")
    })
    public ResponseEntity<AttendeeBadgeResponseDTO> getAttendeeBadge(
            @Parameter(description = "UUID of the attendee", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
            @PathVariable String attendeeId,
            UriComponentsBuilder uriBuilder) {
        AttendeeBadgeResponseDTO response = this.attendeesService.getAttendeeBadge(attendeeId, uriBuilder);
        return ResponseEntity.ok(response);
    }

    @PostMapping("{attendeeId}/checkin")
    @Operation(summary = "Check in attendee", description = "Registers a check-in for the given attendee. Each attendee can only check in once.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Check-in registered — Location header contains the attendee badge URL"),
        @ApiResponse(responseCode = "404", description = "Attendee not found"),
        @ApiResponse(responseCode = "409", description = "Attendee has already checked in")
    })
    public ResponseEntity<CheckInResponseDTO> registerCheckIn(
            @Parameter(description = "UUID of the attendee", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
            @PathVariable String attendeeId,
            UriComponentsBuilder uriBuilder) {
        Integer checkInId = this.attendeesService.checkInAttendee(attendeeId);

        var uri = uriBuilder.path("/attendees/{attendeeId}/badge").buildAndExpand(attendeeId).toUri();
        return ResponseEntity.created(uri).body(new CheckInResponseDTO(checkInId));
    }
}
