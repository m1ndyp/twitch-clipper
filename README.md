# Twitch Clipper

Finds the most exciting moments of a Twitch stream recording (VOD) from its chat and cuts them into clips.

> Work in progress. A personal project I use to learn Spring Boot and full-stack development.

## How it works

1. **Download.** The user pastes a VOD link. The backend looks up the video through the Twitch Helix API and downloads its chat with TwitchDownloaderCLI and its audio with yt-dlp.
2. **Detect spikes.** Chat messages are grouped into time buckets. A bucket is a candidate when its message count rises well above the recent average (z-score), and the sensitivity controls the threshold.
3. **Rate spikes.** Every candidate gets a score from several signals:
   - message rate (the z-score),
   - number of unique chatters,
   - repeated messages (spam of the same emote or word),
   - ratio of CAPS messages.
4. **Clip.** The user picks moments in the UI. The backend cuts them with yt-dlp, saves them and streams them back for preview or download.

Analysis runs asynchronously as a job, so the UI polls the job status while it works.

## Tech stack

| Part | Technology |
|---|---|
| Backend | Java 21, Spring Boot (Web, Data JPA), Lombok |
| Database | PostgreSQL |
| Frontend | React 19, Vite, Material UI, Axios |
| Tools | TwitchDownloaderCLI, yt-dlp, Twitch Helix API |
| AI service (planned) | Python, FastAPI: audio analysis and a small model to rank moments (currently returns mock data) |

## REST API

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/twitch/video` | VOD info from Twitch |
| `POST` | `/api/jobs/analyse` | start the analysis of a VOD |
| `GET` | `/api/jobs/{id}` | job status and detected moments |
| `POST` | `/api/jobs/{id}/generate-clips` | cut the selected moments |
| `GET` | `/api/clips/{id}/stream` | play a clip |
| `GET` | `/api/clips/{id}/download` | download a clip |

## Running locally

Requirements: Java 21, Node.js, PostgreSQL, `yt-dlp` and `TwitchDownloaderCLI` on the PATH, and a Twitch application from the [Twitch developer console](https://dev.twitch.tv/console).

1. Create a PostgreSQL database `twitchclipper`.
2. Set the secrets, either as environment variables `DB_PASSWORD` and `TWITCH_CLIENT_SECRET`, or by copying `backend/backend/src/main/resources/application-local.properties.example` to `application-local.properties` (git-ignored) and filling it in.
3. Start the backend:
   ```
   cd backend/backend
   ./mvnw spring-boot:run
   ```
4. Start the frontend:
   ```
   cd frontend
   npm install
   npm run dev
   ```

## Structure

```
backend/backend/   Spring Boot app: controllers, services, JPA entities, spike detection (spike/)
frontend/          React + Vite UI
ai_service/        FastAPI service (planned AI analysis)
```

## Next steps

- Audio analysis (loudness peaks) as another signal.
- A small trained model to rank the detected moments.
- Tests for the spike detection.
