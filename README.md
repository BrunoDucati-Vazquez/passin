# Pass-In

Pass.in is a **REST API for managing participants in in-person events**.

The tool allows an organizer to register an event and open a public registration page. Registered participants can issue a badge for check-in on the day of the event. The system scans the participant's badge to allow entry.

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Entity Relationship Diagram](#entity-relationship-diagram)
- [Functional Requirements](#functional-requirements)
- [Business Rules](#business-rules)
- [API Reference](#api-reference)
  - [Events](#events)
  - [Attendees](#attendees)
- [Error Responses](#error-responses)
- [Running Locally](#running-locally)
- [API Documentation (Swagger)](#api-documentation-swagger)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4 |
| Persistence | Spring Data JPA + Hibernate |
| Database | HSQLDB (in-memory, for development) |
| Migrations | Flyway |
| Docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Boilerplate | Lombok |
| Build | Maven |

---

## Entity Relationship Diagram

```mermaid
erDiagram
    EVENT {
        String  id              PK
        String  title
        String  details
        String  slug
        Int     maximumAttendees
    }

    ATTENDEE {
        String   id          PK
        String   name
        String   email
        String   event_id    FK
        DateTime createdAt
    }

    CHECK_IN {
        Int      id           PK
        DateTime createdAt
        String   attendee_id  FK
    }

    EVENT    ||--o{ ATTENDEE  : "has many"
    ATTENDEE ||--o|  CHECK_IN : "has one"
```

---

## Functional Requirements

- [x] The organizer can register a new event
- [x] The organizer can view event data
- [x] The organizer can view the list of participants for an event
- [x] A participant can register for an event
- [x] A participant can view their registration badge
- [x] A participant can check in to the event

## Business Rules

- [x] A participant can only register for the same event once
- [x] A participant can only register for events with available spaces
- [x] A participant can only check in to an event once

---

## API Reference

Base URL: `http://localhost:8080`

---

### Events

#### Create Event

```
POST /events
```

**Request body**

```json
{
  "title": "Java Conference 2025",
  "details": "A full-day event covering the latest Java features",
  "maximumAttendees": 100
}
```

**Response** `201 Created`

```json
{
  "id": "d290f1ee-6c54-4b01-90e6-d701748f0851"
}
```

The `Location` header points to the created event:
```
Location: /events/d290f1ee-6c54-4b01-90e6-d701748f0851
```

---

#### Get Event Details

```
GET /events/{eventId}
```

| Parameter | Type | Description |
|---|---|---|
| `eventId` | `string` | UUID of the event |

**Response** `200 OK`

```json
{
  "event": {
    "id": "d290f1ee-6c54-4b01-90e6-d701748f0851",
    "title": "Java Conference 2025",
    "details": "A full-day event covering the latest Java features",
    "slug": "java-conference-2025-a1b2c3d4",
    "maximumAttendees": 100,
    "attendeesAmount": 42
  }
}
```

> `attendeesAmount` is the current number of registered attendees.

---

#### List Attendees for an Event

```
GET /events/attendees/{eventId}
```

| Parameter | Type | Description |
|---|---|---|
| `eventId` | `string` | UUID of the event |

**Response** `200 OK`

```json
{
  "attendees": [
    {
      "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "name": "Jane Doe",
      "email": "jane.doe@example.com",
      "createdAt": "2025-03-10T14:30:00",
      "checkInTime": "2025-03-15T09:05:00"
    },
    {
      "id": "b2c3d4e5-f6a7-8901-bcde-f12345678901",
      "name": "John Smith",
      "email": "john.smith@example.com",
      "createdAt": "2025-03-11T10:00:00",
      "checkInTime": null
    }
  ]
}
```

> `checkInTime` is `null` for attendees who have not yet checked in.

---

#### Register Attendee for an Event

```
POST /events/{eventId}/attendees
```

| Parameter | Type | Description |
|---|---|---|
| `eventId` | `string` | UUID of the event |

**Request body**

```json
{
  "name": "Jane Doe",
  "email": "jane.doe@example.com"
}
```

**Response** `201 Created`

```json
{
  "attendeeId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

The `Location` header points to the attendee's badge:
```
Location: /attendees/a1b2c3d4-e5f6-7890-abcd-ef1234567890/badge
```

---

### Attendees

#### Get Attendee Badge

```
GET /attendees/{attendeeId}/badge
```

| Parameter | Type | Description |
|---|---|---|
| `attendeeId` | `string` | UUID of the attendee |

**Response** `200 OK`

```json
{
  "badge": {
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "checkInUrl": "http://localhost:8080/attendees/a1b2c3d4-e5f6-7890-abcd-ef1234567890/check-in",
    "eventId": "d290f1ee-6c54-4b01-90e6-d701748f0851"
  }
}
```

> `checkInUrl` is the URL that should be embedded in the badge's QR code. Scanning it performs the check-in.

---

#### Check In Attendee

```
POST /attendees/{attendeeId}/checkin
```

| Parameter | Type | Description |
|---|---|---|
| `attendeeId` | `string` | UUID of the attendee |

No request body required.

**Response** `201 Created`

```json
{
  "checkInId": 7
}
```

The `Location` header points to the attendee's badge:
```
Location: /attendees/a1b2c3d4-e5f6-7890-abcd-ef1234567890/badge
```

---

## Error Responses

All errors return a plain-text message body describing the problem.

| Status | When it happens |
|---|---|
| `404 Not Found` | Event or attendee UUID does not exist |
| `409 Conflict` | Attendee already registered for the event |
| `409 Conflict` | Event has reached its maximum attendee capacity |
| `409 Conflict` | Attendee has already checked in |

**Example**

```
409 Conflict

Attendee with email jane.doe@example.com is already registered for event with ID: d290f1ee-6c54-4b01-90e6-d701748f0851
```

---

## Running Locally

**Prerequisites:** Java 17+ and Maven installed.

```bash
# Clone the repository
git clone https://github.com/your-username/pass-in.git
cd pass-in

# Run the application (Flyway will create the schema automatically)
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

> The project uses an **in-memory HSQLDB** database by default. All data is reset when the application restarts.

---

## API Documentation (Swagger)

With the application running, open your browser at:

```
http://localhost:8080/swagger-ui.html
```

The raw OpenAPI spec is available at:

```
http://localhost:8080/v3/api-docs
```
