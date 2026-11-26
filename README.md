# Student API - Docker Capstone Project

## 1. Project Overview

This project is a Spring Boot REST API for managing student records using PostgreSQL.

The application is containerized using Docker and Docker Compose, following production-readiness practices such as multi-stage builds, health checks, resource limits, security hardening, automated testing, vulnerability scanning, and database backup and restore.

## 2. Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL 16
- Maven
- Docker
- Docker Compose
- H2 Database for automated tests
- Trivy for vulnerability scanning

## 3. Project Architecture

The application contains two main services:

- **App:** Spring Boot REST API running on port 8080.
- **Database:** PostgreSQL running on port 5432.

Both services communicate through a custom Docker bridge network.

PostgreSQL data is stored in a named Docker volume to preserve data when containers are recreated.

## 4. Prerequisites

- Docker Desktop
- Docker Compose
- Git

## 5. Environment Configuration

Create a `.env` file in the project root:

```env
DB_HOST=db
DB_NAME=studentdb
DB_USERNAME=student
DB_PASSWORD=your-secure-password
```

Do not commit `.env` or production credentials to GitHub.

## 6. Build and Run

Build and start the application:

```powershell
docker compose up -d --build
```

Check running containers:

```powershell
docker compose ps
```

Stop the application:

```powershell
docker compose down
```

Note: Avoid `docker compose down -v` unless you intentionally want to delete the persistent database volume.

## 7. REST API Endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/students` | Retrieve all students |
| GET | `/api/students/{id}` | Retrieve student by ID |
| POST | `/api/students` | Create a student |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete a student |

Example POST request:

```json
{
  "name": "John",
  "email": "john@example.com"
}
```

## 8. Health Checks

Application health endpoint:

```text
http://localhost:8080/actuator/health
```

Check service health:

```powershell
docker compose ps
```

Both application and database services have Docker health checks configured.

## 9. Automated Testing

Run automated tests locally:

```powershell
.\mvnw.cmd clean test
```

Tests use an H2 in-memory database through the test profile, avoiding the need for PostgreSQL during testing.

Docker image builds also execute Maven tests.

## 10. Security Hardening

The project implements:

- Multi-stage Docker builds.
- Non-root application user (`appuser`).
- Read-only application container filesystem.
- Temporary filesystem mounted at `/tmp`.
- Dropped Linux capabilities.
- `no-new-privileges` security option.
- Environment-based database configuration.
- Trivy vulnerability scanning.

## 11. Resource Limits

Both application and database services have configured limits:

- Memory: 512 MB per service.
- CPU: 1 CPU per service.

Monitor resource usage:

```powershell
docker stats
```

## 12. Vulnerability Scanning

Scan the application image using Trivy:

```powershell
docker run --rm -v /var/run/docker.sock:/var/run/docker.sock aquasec/trivy:latest image --timeout 15m studentapi-app
```

The completed scan reported zero vulnerabilities in both the Alpine operating system packages and the Java application JAR.

## 13. Database Backup

Create a backup inside the PostgreSQL container:

```powershell
docker compose exec db sh -c "pg_dump -U student -d studentdb > /tmp/studentapi-backup.sql"
```

Copy the backup to the host:

```powershell
docker compose cp db:/tmp/studentapi-backup.sql .\studentapi-backup.sql
```

## 14. Database Restore

Create a separate restore database:

```powershell
docker compose exec db createdb -U student studentdb_restore
```

Copy the backup into the container:

```powershell
docker compose cp .\studentapi-backup.sql db:/tmp/studentapi-backup.sql
```

Restore:

```powershell
docker compose exec db psql -U student -d studentdb_restore -f /tmp/studentapi-backup.sql
```

Verify:

```powershell
docker compose exec db psql -U student -d studentdb_restore -c "SELECT * FROM students;"
```

## 15. Monitoring and Logs

Application logs:

```powershell
docker compose logs app
```

Database logs:

```powershell
docker compose logs db
```

Resource monitoring:

```powershell
docker stats
```

Application health:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

## 16. Docker Cleanup

Stop containers:

```powershell
docker compose down
```

Persistent database data is retained in the named volume.

To remove the volume, use `docker compose down -v` only when you intentionally want to delete the database data.

## 17. Conclusion

This project demonstrates how to containerize a Spring Boot application with PostgreSQL using Docker Compose.

It covers optimized image builds, container networking, persistent storage, automated testing, security hardening, health monitoring, vulnerability scanning, resource management, and database backup and recovery.