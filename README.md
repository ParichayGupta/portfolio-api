# portfolio-api

Spring Boot 4.2 + Java 21 backend for **Parichay Gupta's** portfolio contact relay.

## Features

- `POST /api/contact`: validates payload (`name`, `email`, `message`), persists to MongoDB (`contact_submissions`), and emails `CONTACT_TO` with `message` as the body and `Reply-To` set to the sender.
- `EmailSender` interface with two switchable implementations:
  - `SmtpEmailSender` (`APP_MAIL_PROVIDER=smtp`, default): Gmail SMTP via Spring Mail.
  - `HttpEmailSender` (`APP_MAIL_PROVIDER=http`): HTTP email API (Resend-compatible) for free hosting tiers that block outbound SMTP ports (25/465/587).
- Honeypot (`website` field), per-IP sliding-window rate limiter (`429 Too Many Requests`), and strict CORS (`APP_CORS_ALLOWED_ORIGINS`).
- Secrets loaded strictly from environment variables (`.env.example` included).

## Local Setup

1. Copy `.env.example` to `.env` and fill in MongoDB & mail credentials.
2. Start local MongoDB (or point `MONGODB_URI` to MongoDB Atlas M0 free tier).
3. Run tests and start the API:

```bash
./mvnw test
./mvnw spring-boot:run
```

## Gmail SMTP vs HTTP Email API

- **Gmail SMTP (`APP_MAIL_PROVIDER=smtp`)**: Enable 2FA on Google Account -> generate a 16-character App Password -> set `MAIL_USERNAME` and `MAIL_PASSWORD`.
- **HTTP Email API (`APP_MAIL_PROVIDER=http`)**: Create a free API key (e.g., Resend) -> set `MAIL_API_KEY`, `MAIL_HTTP_ENDPOINT=https://api.resend.com/emails`, and `MAIL_FROM`. Recommended on hosts that block SMTP.

## Free Deployment Guide (MongoDB Atlas + Render / Koyeb)

1. **Database**: Create a free **MongoDB Atlas** M0 cluster, allow access from `0.0.0.0/0` (or provider IPs), and copy the `mongodb+srv://...` URI into `MONGODB_URI`.
2. **Backend (Render / Koyeb)**:
   - Connect your `portfolio-api` Git repo using the included `Dockerfile`.
   - Set environment variables: `MONGODB_URI`, `CONTACT_TO`, `APP_CORS_ALLOWED_ORIGINS=https://your-portfolio-domain.com`, `APP_MAIL_PROVIDER=http` (recommended on free tiers), `MAIL_API_KEY`, `MAIL_FROM`.
   - Health check path: `/actuator/health`.
3. **Frontend (`portfolio-web`)**: Set `VITE_API_URL` to your deployed `portfolio-api` HTTPS URL.
