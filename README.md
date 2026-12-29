# SwiftBite – Food Delivery Platform

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Microservices-6DB33F?logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1.2-6DB33F?logo=spring)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-6-646CFF?logo=vite&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Database-47A248?logo=mongodb&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?logo=docker&logoColor=white)
![Git](https://img.shields.io/badge/Git-Version%20Control-F05032?logo=git&logoColor=white)

**SwiftBite** is a full-stack food delivery platform built using a microservices architecture. It connects customers, restaurants and delivery partners through independently developed backend services and a React-based frontend.

The project demonstrates microservices communication, service discovery, API gateway routing, JWT-based authentication, database integration and containerized application deployment.

---

## Table of Contents

- Overview
- Key Features
- System Architecture
- Technology Stack
- Microservices and Ports
- Project Structure
- Architecture and Request Flow
- Prerequisites
- Local Development Setup
- Docker Deployment
- Environment Configuration
- Security
- Future Enhancements
- Author

## Overview

SwiftBite is designed as a distributed food delivery application in which different business responsibilities are separated into independent Spring Boot services.

Instead of building one large backend application, the system uses dedicated microservices for authentication, user management, restaurants, menus, orders and delivery operations.

The React frontend communicates with the backend through a centralized API Gateway.

**Main objectives:**

- Implement a practical Spring Boot microservices architecture.
- Understand service discovery using Netflix Eureka.
- Implement centralized routing through Spring Cloud Gateway.
- Integrate multiple databases.
- Implement JWT-based authentication and authorization.
- Containerize backend services and frontend using Docker.
- Prepare the application for automated CI/CD and cloud deployment.

## Key Features

- Customer authentication and registration.
- JWT-based authentication.
- User profile and address management.
- Restaurant management and discovery.
- Menu and food category management.
- Food ordering and order management.
- Delivery partner and delivery assignment management.
- Role-based access and protected operations.
- Centralized API routing.
- Service registration and discovery.
- Docker-based application deployment.

## System Architecture

SwiftBite follows a microservices architecture.

```text
                  React Frontend
                    Port 3000
                        |
                        v
                 Nginx Reverse Proxy
                        |
                        v
                 Spring Cloud Gateway
                    Port 8080
                        |
       +----------------+----------------+
       |                |                |
       v                v                v
  Auth Service     User Service    Restaurant Service
    :8081             :8082              :8083
       |                |                |
       v                v                v
   MySQL DB           MySQL DB          MySQL DB

       +----------------+----------------+
                        |
              +---------+---------+
              |                   |
              v                   v
         Menu Service        Order Service
            :8084                :8085
              |                   |
              v                   v
           MongoDB              MySQL

                        |
                        v
                 Delivery Service
                      :8086
                        |
                        v
                     MySQL

             Service Discovery
                Eureka :8761
```

*Eureka provides service registration and discovery for the backend services.*

## Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| Microservices | Spring Cloud |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Security | Spring Security, JWT |
| ORM | Spring Data JPA, Hibernate |
| Frontend | React 19, JavaScript |
| Build Tool | Vite |
| Styling | Tailwind CSS |
| Relational Database | MySQL |
| NoSQL Database | MongoDB |
| Containerization | Docker, Docker Compose |
| Web Server | Nginx |
| Version Control | Git, GitHub |
| Build Management | Maven |

## Microservices and Ports

| Service | Responsibility | Port |
|---|---|---:|
| Discovery Server | Service registration and discovery | 8761 |
| API Gateway | Centralized routing | 8080 |
| Auth Service | Authentication and JWT | 8081 |
| User Service | User profiles and addresses | 8082 |
| Restaurant Service | Restaurant management | 8083 |
| Menu Service | Menu and food categories | 8084 |
| Order Service | Orders and payments | 8085 |
| Delivery Service | Delivery operations | 8086 |
| React Frontend | User interface | 3000 |

## Project Structure

```text
swiftbite/
│
├── backend/
│   ├── discovery-server/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── user-service/
│   ├── restaurant-service/
│   ├── menu-service/
│   ├── order-service/
│   ├── delivery_service/
│   │
│   └── docker-compose.yml
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   ├── App.jsx
│   │   ├── api.js
│   │   └── main.jsx
│   │
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── vite.config.js
│
├── .gitignore
└── README.md
```

## Architecture and Request Flow

1. A customer interacts with the React frontend.
2. Nginx forwards API requests to the Spring Cloud API Gateway.
3. The API Gateway routes requests to the appropriate microservice.
4. Eureka provides service registration and discovery.
5. Spring Security and JWT filters handle protected requests.
6. Each microservice accesses its respective database.
7. The backend returns responses through the API Gateway to the frontend.

## Prerequisites

Install the following software:

- Java 17 or compatible JDK.
- Maven.
- Node.js 22 or compatible version.
- npm.
- Docker Desktop.
- MySQL.
- MongoDB.
- Git.

## Local Development Setup

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd swiftbite
```

### 2. Configure databases

Create the required MySQL databases:

- swiftbite_auth
- swiftbite_user
- swiftbite_restaurant
- swiftbite_order
- swiftbite_delivery

Configure MongoDB for the menu service using the database name:

```text
menu_db
```

Update connection settings using environment variables or local configuration.

### 3. Start backend services

Start the services in the following order:

1. Discovery Server
2. API Gateway
3. Auth Service
4. User Service
5. Restaurant Service
6. Menu Service
7. Order Service
8. Delivery Service

Run each Spring Boot application using Maven:

```bash
mvn spring-boot:run
```

### 4. Start frontend

```bash
cd frontend
npm install
npm run dev
```

The Vite development server will display its local URL in the terminal.

## Docker Deployment

SwiftBite includes Dockerfiles for the backend services and frontend, along with a Docker Compose configuration.

### Build and start the application

```powershell
cd backend

docker compose up -d --build
```

### Check running containers

```powershell
docker compose ps
```

### View logs

```powershell
docker compose logs -f
```

### Stop the application

```powershell
docker compose down
```

**Note:** The current Docker configuration connects to MySQL and MongoDB running on the host machine. Ensure both database services are running and the configured connection settings are correct.

### Access application

| Component | URL |
|---|---|
| Frontend | http://localhost:3000 |
| API Gateway | http://localhost:8080 |
| Eureka Dashboard | http://localhost:8761 |

## Environment Configuration

Configure application secrets through environment variables.

Examples of configuration keys used in the deployment:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
INTERNAL_SERVICE_SECRET=your_internal_service_secret
```

Additional service-specific configuration may be required.

**Important:**
- Never commit real passwords, JWT secrets, tokens or private keys.
- Keep actual environment files outside Git.
- Use `.env.example` to document required configuration.
- Replace example values with your own local configuration.
- Do not share production secrets publicly.

## Security

SwiftBite uses security mechanisms including:

- Spring Security.
- JWT-based authentication.
- Request authentication filters.
- Protected backend endpoints.
- Internal service authentication using a shared secret.
- Environment-based secret configuration.

## Future Enhancements

The following DevOps and infrastructure enhancements are planned:

- [ ] GitHub repository and collaboration workflow.
- [ ] GitHub Actions CI pipeline.
- [ ] Automated Maven build and tests.
- [ ] Frontend build automation.
- [ ] Docker image build and publishing.
- [ ] Continuous Deployment (CD).
- [ ] Cloud deployment.
- [ ] Kubernetes orchestration.
- [ ] Monitoring and centralized logging.

## Author

**SwiftBite – Full Stack Microservices Project**

Built to explore Java, Spring Boot Microservices, React and DevOps engineering.

---

*This project is actively being developed. Features and infrastructure may evolve over time.*