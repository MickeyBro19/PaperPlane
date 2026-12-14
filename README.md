# ✉️ PaperPlane

**A lightweight email client built with Java 25 and Spring Boot, featuring separate sender and receiver services with Gmail integration.**

PaperPlane is a two-service email application that allows users to retrieve, view, and send emails through a Gmail account.

The application separates incoming email retrieval from outgoing email delivery using two independently runnable Spring Boot applications communicating through a REST API.

It demonstrates practical backend engineering concepts such as service separation, REST communication, third-party integration, scheduled background processing, input validation, and server-side rendering.

---

## Overview

PaperPlane consists of two independent Spring Boot applications:

| Service | Port | Responsibility |
|---|---:|---|
| PaperPlane Receiver | 8080 | Retrieves Gmail messages and provides the mailbox interface |
| PaperPlane Sender | 8081 | Processes outgoing email requests and sends emails through SMTP |

The receiver retrieves messages using Gmail IMAP and renders the mailbox interface using Thymeleaf.

When a user composes an email, the receiver forwards the request to the sender service through a REST API. The sender validates the request and uses Spring Mail to send the message through Gmail SMTP.

## Features

- **Gmail Inbox Integration:** Retrieves recent emails using IMAP over SSL.
- **Mailbox Folders:** Displays Inbox, Sent, and Trash messages.
- **Email Composition:** Compose and send emails through the mailbox interface.
- **Separate Sender Service:** Handles outgoing email independently from inbox retrieval.
- **REST API Communication:** Exchanges email data between services using JSON.
- **Scheduled Inbox Synchronization:** Checks Gmail for newly received messages every 10 seconds.
- **Automatic Inbox Refresh:** Detects inbox message-count changes and refreshes the interface.
- **Input Validation:** Validates recipient email addresses, subjects, and message content.
- **Server-Side Rendering:** Uses Thymeleaf and Bootstrap 5.

---

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 25 |
| Backend | Spring Boot 4.0.10, Spring MVC |
| Service Communication | REST API, RestTemplate, JSON |
| Email Integration | Spring Mail, Jakarta Mail |
| Email Protocols | Gmail IMAP, SMTP, SSL, STARTTLS |
| Frontend | Thymeleaf, HTML, Bootstrap 5 |
| Validation | Jakarta Bean Validation |
| Build Tool | Maven |
| Utilities | Lombok, Spring Boot DevTools |

---

## Architecture

PaperPlane follows a two-service architecture with separate responsibilities for email retrieval and delivery.

```text
                       Browser
                          |
                          | HTTP
                          v
              +-------------------------+
              |    PaperPlane Receiver  |
              |       Port 8080         |
              |                         |
              |  Thymeleaf Interface    |
              |  ReceiverController     |
              |  ReceiverService        |
              +------------+------------+
                           |
                +----------+----------+
                |                     |
             IMAP/SSL              REST/JSON
                |                     |
                v                     v
          +-------------+    +----------------------+
          |    Gmail    |    |   PaperPlane Sender  |
          |   Mailbox   |    |       Port 8081      |
          +-------------+    |                      |
                             |   SenderController   |
                             |   SenderService      |
                             +-----------+----------+
                                         |
                                      SMTP/TLS
                                         |
                                         v
                                       Gmail
```

### Email Retrieval Flow

1. The receiver establishes a connection to Gmail using IMAP over SSL.
2. It retrieves the latest 10 messages during inbox initialization.
3. A scheduled task checks Gmail every 10 seconds for newly received messages.
4. Newly detected messages are added to the in-memory inbox list.
5. The browser periodically checks the inbox message count and refreshes the page when new messages are detected.

### Email Sending Flow

1. The user composes an email through the receiver interface.
2. The receiver sends the email details as a JSON request to the sender service.
3. The sender validates the incoming request.
4. `SenderService` uses `JavaMailSender` to submit the email through Gmail SMTP.
5. The sender returns an HTTP response to the receiver.
6. The receiver redirects the user to the inbox and displays the operation status.

---

## Project Structure

```text
PaperPlane/
│
├── PaperPlaneReciever/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mickey/PaperPlaneReciever/
│   │   │   │   ├── communicator/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │       ├── templates/
│   │       └── application.yaml
│   │
│   ├── src/test/
│   └── pom.xml
│
├── PaperPlaneSender/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mickey/PaperPlaneSender/
│   │   │   │   ├── controller/
│   │   │   │   ├── entity/
│   │   │   │   └── service/
│   │   │   │
│   │   └── resources/
│   │       ├── templates/
│   │       └── application.yaml
│   │
│   ├── src/test/
│   └── pom.xml
│
└── README.md
```

*Note: `PaperPlaneReciever` retains the spelling currently used in the repository.*

---

## Prerequisites

Before running PaperPlane, make sure you have:

- JDK 25 installed.
- Maven or the included Maven Wrapper.
- A Gmail account.
- A Gmail App Password.

### Gmail Configuration

PaperPlane uses two Gmail protocols:

| Protocol | Purpose |
|---|---|
| IMAP over SSL | Retrieves inbox, sent, and trash messages |
| SMTP with STARTTLS | Sends outgoing emails |

Enable IMAP in your Gmail settings if required. Generate a Google App Password for SMTP authentication where supported.

Both applications require the following environment variables:

| Variable | Description |
|---|---|
| `EMAIL` | Gmail account address |
| `PASSWORD` | Gmail App Password |

Create a `.env` file inside **each application directory**, alongside its `pom.xml`.

```properties
EMAIL=your-email@gmail.com
PASSWORD=your-16-character-app-password
```

The applications load these values using Spring Boot's optional configuration import.

**Security:** Never commit `.env` files or expose Gmail credentials. Both project directories include `.env` in their `.gitignore` files.

---

## Running the Application

Both services must be running for the complete email workflow.

### 1. Start PaperPlane Sender

Open a terminal:

```bash
cd PaperPlaneSender
```

Run the application.

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

The sender service starts at:

`http://localhost:8081`

### 2. Start PaperPlane Receiver

Open another terminal:

```bash
cd PaperPlaneReciever
```

Run the application.

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

The receiver service starts at:

`http://localhost:8080`

### 3. Access PaperPlane

Open your browser:

`http://localhost:8080`

You can now:

- View your inbox.
- Navigate between Inbox, Sent, and Trash.
- Compose and send emails.
- View newly received messages after synchronization.

---

## API Reference

### PaperPlane Sender

**Send Email**

`POST /api/sendmail`

Accepts an email request from the receiver service.

Request body:

```json
{
  "to": "recipient@example.com",
  "subject": "Hello from PaperPlane",
  "message": "This email was sent using PaperPlane."
}
```

Successful response:

```text
200 OK
Email sent successfully
```

The endpoint validates the incoming request before attempting to send the email.

### PaperPlane Receiver

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/inbox/count` | Returns the current number of messages held in the inbox list |

---

## Engineering Concepts Demonstrated

This project provides practical experience with:

1. **Separation of Responsibilities:** Incoming email retrieval and outgoing email delivery are handled by separate applications.
2. **REST-Based Communication:** Applications exchange structured JSON requests over HTTP.
3. **Third-Party Integration:** Gmail is integrated using IMAP and SMTP protocols.
4. **Scheduled Background Processing:** Spring Scheduling periodically checks for new messages.
5. **Dependency Injection:** Spring manages application components and service dependencies.
6. **Input Validation:** Jakarta Bean Validation validates incoming email request data.
7. **Configuration Management:** Credentials are externalized through environment variables.
8. **Post/Redirect/Get:** The receiver redirects after form submission to avoid resubmitting the same POST request.
9. **Server-Side Rendering:** Thymeleaf dynamically renders mailbox content.

---

## Current Limitations

PaperPlane is a learning project and is not intended to replace a production email platform.

- Inbox messages are currently stored in application memory rather than a database.
- Inbox synchronization uses scheduled polling instead of IMAP IDLE or push notifications.
- Gmail is the configured email provider.
- The receiver currently communicates with the sender through `localhost:8081`.
- Authentication and authorization are not implemented.
- Multiple mailbox accounts are not supported.
- Attachments and advanced HTML email composition are not implemented.
- Production-grade delivery tracking and retry mechanisms are not implemented.
- Automated unit and integration test coverage is currently limited.

---

## Future Improvements

- Externalize the sender service URL for flexible deployment.
- Introduce database persistence for mailbox messages.
- Add automated unit and integration tests.
- Implement authentication and user-specific mailbox access.
- Support email attachments and HTML content.
- Improve mailbox synchronization and error handling.
- Containerize both applications using Docker.
- Introduce centralized logging and monitoring.

---

## License

No license has currently been added to this repository. Until a license is included, standard copyright restrictions apply.

---

**PaperPlane** — Built to explore Java backend development, Spring Boot service separation, REST communication, and real-world email protocol integration.
