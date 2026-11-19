# Expense Claim Tracker

Expense Claim Tracker is a full-stack application for managing employee expense claims. It has a Spring Boot backend, React/TypeScript frontend, PostgreSQL database, and Kafka for handling claim events and audit logging.

The application supports two roles: STAFF and MANAGER. Both staff and managers can submit and view their own claims. Managers can also manage employees and approve or reject submitted claims. The system uses employee access keys for authentication.

## Live Application

The application is currently available at:

https://storage-evaluating-sell-completely.trycloudflare.com/?utm_source=chatgpt.com

The URL is provided through a Cloudflare Quick Tunnel, so it is temporary. The laptop hosting the application and the Cloudflare tunnel need to remain running for the link to work.

## How to Run Locally

You need Docker and Docker Compose installed.

Clone the repository and enter the project:

```bash
git clone <repository-url>
cd expense-claim-tracker
```

Start everything:

```bash
docker compose up -d --build
```

Check that the containers are running:

```bash
docker compose ps
```

The frontend will be available at:

http://localhost

The backend runs on:

http://localhost:8080

PostgreSQL is exposed on port 5434 and Kafka on port 9092.

To stop the application:

```bash
docker compose down
```

## Project Design

The frontend communicates with the Spring Boot backend through REST APIs. Nginx is used to serve the React frontend and forward `/api` requests to the backend.

The main services are:

- React/TypeScript frontend
- Nginx
- Spring Boot backend
- PostgreSQL
- Kafka

The backend handles employee authentication, employee management, claims, approval/rejection rules and database operations.

Kafka is used for claim events and the audit trail. When important claim actions happen, events are sent through Kafka and processed by the consumer.

This was my first time implementing Kafka, so AI assistance was used to understand and implement the Kafka event flow and consumer setup.

## Authentication

The application uses an employee access-key login flow.

When the application opens, the frontend loads the available employee names. The user selects their name and enters their access key.

Authenticated requests send the employee ID and access key to the backend using:

```text
X-Employee-Id
X-Access-Key
```

The public employee endpoint only returns the employee ID and name and does not expose the access key.

## Deployment

The application is deployed using Docker on a Linux laptop.

I used the Linux laptop as the server because I did not have the money or payment card required for a paid cloud server. Instead of leaving the application only available locally, I used the laptop to host the Docker containers and Cloudflare Quick Tunnel to make the application publicly accessible.

The deployment works like this:

```text
Internet
   ↓
Cloudflare Quick Tunnel
   ↓
Linux Laptop
   ↓
Docker
   ↓
Nginx → React Frontend
   ↓
Spring Boot Backend
   ↓
PostgreSQL / Kafka
```

The public tunnel is started with:

```bash
cloudflared tunnel --url http://localhost:80
```

Cloudflare then provides the public HTTPS URL.

## Can the application run without IntelliJ?

Yes.

IntelliJ is only used as the development environment. The application itself runs inside Docker containers.

After running:

```bash
docker compose up -d
```

the backend, frontend, PostgreSQL and Kafka continue running independently of IntelliJ.

However, for the public URL to continue working, the Linux laptop must remain powered on, the Docker containers must remain running, and the Cloudflare tunnel process must remain running.

If IntelliJ is closed, the application can still run.

## AI Assistance

AI was used during this project as a development assistant.

In particular, AI assistance was used for debugging and understanding parts of the project, including the Kafka implementation and the deployment process.

Kafka was new to me, so AI helped me understand how to configure Kafka, publish claim events, consume those events and connect the audit trail to the Kafka consumer.

AI was also used to help with the deployment setup, including Docker networking, Nginx reverse proxy configuration, Linux deployment and Cloudflare Quick Tunnel setup.

The project was still implemented and tested in my development environment, and the final configuration was reviewed while integrating the different components.

## Deployment Limitations

The current deployment is intended for demonstration and assessment purposes.

The public URL is a temporary Cloudflare Quick Tunnel URL rather than a permanent domain. The application is also hosted on my Linux laptop rather than a dedicated production server.

Because of this, the public application will not be available if the laptop is switched off, Docker is stopped, or the Cloudflare tunnel is closed.

A future production deployment could use a dedicated VPS or managed cloud service with a permanent domain and proper production secret management.

## Technologies Used

Backend:
- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Apache Kafka
- Flyway
- Maven

Frontend:
- React
- TypeScript
- Vite
- Nginx

Deployment:
- Docker
- Docker Compose
- Linux
- Cloudflare Quick Tunnel
