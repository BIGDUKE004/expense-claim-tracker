# Expense Claim Tracker

Expense Claim Tracker is a full-stack application designed to help organisations manage employee expense claims, reimbursements, and approval processes.

It provides a centralised platform where employees can submit and track claims, while managers can manage employees and review submitted claims.

The application is built with Java Spring Boot, React, TypeScript, PostgreSQL, and Apache Kafka.

The system supports two roles:

- **STAFF:** Can submit and view their own expense claims.
- **MANAGER:** Can submit and view their own claims, manage employees, and approve or reject claims submitted by other employees.

Employee authentication is handled using unique access keys.

## Live Application

The application is currently accessible at:

**https://crispy-guide-96xw6q94gq6cr44-80.app.github.dev/**

The application is deployed through **GitHub Codespaces**, using Docker Compose to run the application services.

The public URL is provided through GitHub Codespaces port forwarding and is temporary. The Codespace must remain active for the application to be accessible.

## How to Run Locally

You need Docker and Docker Compose installed.

Clone the repository:

```bash
git clone https://github.com/BIGDUKE004/expense-claim-tracker.git
cd expense-claim-tracker
```

Build and start the application:

```bash
docker compose up -d --build
```

Check the running containers:

```bash
docker compose ps
```

The application will be available at:

- Frontend: http://localhost
- Backend: http://localhost:8080

PostgreSQL is exposed on port `5434` and Kafka on port `9092`.

To stop the application:

```bash
docker compose down
```

## Project Design

The frontend communicates with the Spring Boot backend through REST APIs.

Nginx serves the React frontend and forwards `/api` requests to the backend.

The application consists of:

- React and TypeScript frontend
- Nginx
- Spring Boot backend
- PostgreSQL database
- Apache Kafka

The backend handles employee authentication, employee management, claim submission, approval and rejection rules, and database operations.

Kafka handles claim-related events and audit logging. Important claim actions generate events that are published to Kafka and processed by the consumer.

## Authentication

The application uses an employee access-key authentication system.

When the application opens, the frontend retrieves publicly available employee information. The user selects their name and enters their access key.

Authenticated requests include the following headers:

```text
X-Employee-Id
X-Access-Key
```

The public employee endpoint does not expose employee access keys.

## Deployment

The application is deployed using **GitHub Codespaces**, a cloud-based Linux development environment.

Docker Compose is used to build and run the application services within the Codespace.

The deployment architecture is:

```text
Internet
   |
GitHub Codespaces Public Port Forwarding
   |
Codespace (Linux Environment)
   |
Docker Compose
   |
Nginx → React Frontend
   |
Spring Boot Backend
   |
PostgreSQL / Kafka
```

To start the application inside the Codespace:

```bash
docker compose up -d --build
```

The frontend is exposed through port `80`.

To make the application publicly accessible:

1. Open the Codespace Ports tab.
2. Locate port `80`.
3. Set its visibility to Public.
4. Open the forwarded address provided by GitHub Codespaces.

## Can the Application Run Without IntelliJ?

Yes.

IntelliJ is only a development environment. The application services run inside Docker containers.

Once started with:

```bash
docker compose up -d
```

the frontend, backend, PostgreSQL, and Kafka run independently of IntelliJ.

Closing IntelliJ does not stop the application.

However, the Codespace must remain active, and the Docker containers must continue running for the public application URL to work.

## AI Assistance

AI was used during this project as a development assistant.

In particular, AI assistance was used for debugging and understanding parts of the project, including the Kafka implementation and deployment process.

Kafka was new to me, so AI helped me understand its configuration, event publishing, event consumption, and integration with the audit trail.

AI was also used to assist with deployment-related tasks, including Docker networking, Nginx reverse proxy configuration, and GitHub Codespaces setup.

The implementation and integration were carried out and tested within my development environment.

## Deployment Limitations

The current deployment is intended for demonstration and assessment purposes.

The application is hosted in GitHub Codespaces rather than on a dedicated production VPS or managed production server.

The public URL is temporary and depends on the Codespace remaining active. Codespaces may stop after periods of inactivity or when usage limits are reached.

For a permanent production deployment, the application could be moved to a dedicated Linux VPS or managed cloud infrastructure with a permanent domain and appropriate production configuration.

## Technologies Used

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Apache Kafka
- Flyway
- Maven

**Frontend**
- React
- TypeScript
- Vite
- Nginx

**Deployment and DevOps**
- Docker
- Docker Compose
- Linux
- GitHub Codespaces
- GitHub Port Forwarding
- GitHub Actions
