package rocketseat.com.passin.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Pass-In API",
        version = "1.0",
        description = """
            API for managing events and attendee registrations.

            **How to use:**
            1. Create an event via `POST /events`
            2. Register attendees via `POST /events/{eventId}/attendees`
            3. Retrieve attendee badge via `GET /attendees/{attendeeId}/badge`
            4. Check in an attendee via `POST /attendees/{attendeeId}/checkin`
            5. List all attendees for an event via `GET /events/attendees/{eventId}`

            **Error codes:**
            - `404 Not Found` — the requested event or attendee does not exist
            - `409 Conflict` — duplicate registration, duplicate check-in, or event at capacity
            """
    )
)
public class SwaggerConfig {
}
