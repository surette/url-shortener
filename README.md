# URL Shortener with Click Analytics

A full-stack URL shortener application with click tracking and analytics dashboard. Built with Java Spring Boot backend
and React (TypeScript) frontend.

## Architecture Overview

### Technology Stack

**Backend:**

- **Java 25** with **Spring Boot** for performance, scalability, reliability, and error handling
- **Spring Data JPA** with **Hibernate** for database operations
- **PostgreSQL 18** database for performance, scalability, and relability
- **Flyway** for database migrations
- **Gradle** for dependency management
- **Lombok** for reducing boilerplate code
- **Testcontainers** for testing with database calls

**Frontend:**

- **React 19** for reusable components
- **TypeScript** for type safety
- **Vite** for fast development and building
- **Recharts** for data visualization

## Project Structure

```
url-shortener/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/urlshortener/
│   │   │   │   ├── config/          # Configuration
│   │   │   │   ├── controller/      # API endpoints
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── repository/      # Data access layer
│   │   │   │   ├── service/         # Business logic
│   │   │   │   └── UrlShortenerApplication.java
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── db/migration/    # Flyway migrations
│   │   └── test/                    # Unit and integration tests
│   ├── build.gradle
│   └── settings.gradle
├── frontend/
│   ├── src/
│   │   ├── components/              # React components
│   │   ├── api.js                   # API client
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
└── README.md
```

## Features

### Core Functionality

- ✅ Create short links with custom slugs or auto-generated slugs
- ✅ Redirect to target URLs via short links
- ✅ Track click events with timestamp and user agent
- ✅ View total click counts per link
- ✅ View daily click statistics with charts
- ✅ Manage links (create, view, delete)

### API Endpoints

**Links:**

- `POST /api/v1/links` - Create a new short link
- `GET /api/v1/links` - Get all links
- `DELETE /api/v1/links/{id}` - Delete a link

**Redirect:**

- `GET /r/{slug}` - Redirect to target URL (records click event)

**Analytics:**

- `GET /api/v1/analytics/clicks/total?linkId={id}` - Get total clicks (optional link filter)
- `GET /api/v1/analytics/clicks/daily?linkId={id}` - Get daily click statistics (optional link filter)

## Setup Instructions

### Prerequisites

- Java 25
- Docker (or another container service, for running Postgres)
- Node.js 20+ and npm

### Database Setup with Docker

1. Start PostgreSQL in a Docker container:

```bash
docker run --name urlshortener \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_DB=urlshortener \
  -p 5432:5432 \
  -d postgres:18-alpine
```

### Backend Setup

1. Navigate to the backend directory:

```bash
cd backend
```

2. Build and run the application:

```bash
./run.sh
```

The backend will start on `http://localhost:8080`

The database will be automatically initialized with migrations and seed data on first run.

### Frontend Setup

1. Navigate to the frontend directory:

```bash
cd frontend
```

2. Run app (will install dependencies if necessary)

```bash
./run.sh
```

The frontend will start on `http://localhost:5173`

## Database Schema

### Links Table

- `id` (SERIAL, PRIMARY KEY) - Auto-incrementing integer
- `slug` (VARCHAR(100), UNIQUE) - The short URL identifier
- `target_url` (VARCHAR(2048)) - The destination URL
- `created_at` (TIMESTAMPTZ) - Creation timestamp

### Click Events Table

- `id` (SERIAL, PRIMARY KEY) - Auto-incrementing integer
- `link_id` (INTEGER, FOREIGN KEY) - Reference to links table
- `clicked_at` (TIMESTAMPTZ) - When the click occurred
- `user_agent` (VARCHAR(512)) - User agent string

Indexes are created on `slug`, `link_id`, and `clicked_at` for optimal query performance.

## Seed Data

The application includes seed data with three pre-configured links:

- `google` → https://www.google.com
- `github` → https://www.github.com
- `stackoverflow` → https://stackoverflow.com

These links have sample click events distributed across the past week to demonstrate the analytics features.

## Tradeoffs, Simplifications, and Future Improvements

1. Postgres is already performant and scalable, but for any serious amount of load we'd want to introduce a caching
   layer (Redis, Memcached, etc) to make slug lookups as quick as possible.

2. The slug generation algorithm is a simple random string generator with a loop to handle collisions, but this could be
   improved if we needed to handle greater load. We could use a hashing algorithm that included the timestamp and user
   agent, or we could pre-generate slugs and keep them in a message queue for when we need them.

3. There is intentionally no concept of user logins or authentication, but in a production app we'd want people to be
   able to create an account and only see links that they've created.

4. Currently for simplicity, the click events are recorded synchronously during the redirect. We do handle any
   exceptions with click events in a try/catch, but we could optimize further by performing these asynchronously, maybe
   by publishing to a queue.

5. Currently we never expire links. Ideally we would have a method for expiring old links—we could add a `duration`
   field to the links table and optionally allow users to choose a duration when they create a new link. If no duration
   is set, we can choose a default, and rely on a cron job to expire old links. Alternatively, since we also have click
   event data, we could expire links based on time since last click rather than time since creation.

## API Response Examples

### Create Link

`POST /api/v1/links`
```json
{
  "slug": "my-link",
  "targetUrl": "https://example.com"
}
```

Response:
```json
{
   "id": 1,
   "slug": "my-link",
   "targetUrl": "https://example.com",
   "createdAt": "2024-01-15T10:30:00",
   "clickCount": 0
}
```

### Get Daily Analytics


`GET /api/v1/analytics/clicks/daily?linkId=1`

Response:
```json
[
   {
      "date": "2024-01-15",
      "count": 42
   },
   {
      "date": "2024-01-16",
      "count": 38
   }
]
```

## LLM Usage

LLMs were used for the initial scaffolding of the Java project, since creating a new Spring project from scratch is
often the most time-consuming part.
The initial prompt was "Create a basic Spring Boot app for a URL shortener with click tracking." This provided the
initial file and API structure, and from there I was able to implement the deeper logic without needing to spend as long
with setup. (By default the LLM used Maven, which I changed to Gradle simply because I think it's more legible/less
verbose.)

For the frontend, I prompted an LLM to "create a basic React app to allow users to create shortened links and view a
chart to track click events." Initially I'd been planning on using Next.js for this, but the LLM used Vite, which I
hadn't heard of previously. After researching, it seemed like a better choice for a simple UI, whereas Next would have
been overkill for a project of this size. From there I made some adjustments for design improvements (reorganizing
buttons, changing the links on the dashboard to be clickable), as well as fixed a bug related to how the chart was
displaying dates, but the basic functionality seemed to work from the start, so the bulk of my time was spent
implementing and optimizing the backend.
