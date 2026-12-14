# LuxeRetail – Global Flash Sale Microservices

A Java Spring Boot microservices project developed for **EEI6369 – Cloud Computing**. The project models LuxeRetail Group's e-commerce platform and its need to handle increased traffic during global flash sales.

The application contains five services:

- **Gateway Service** – entry point for client requests and request routing.
- **User Service** – manages customer information.
- **Inventory Service** – manages products and stock availability.
- **Order Service** – creates and manages customer orders.
- **Payment Service** – handles simulated payment processing.

## Technology Stack

- Java and Spring Boot
- Maven
- REST APIs
- Docker and Docker Compose
- AWS ECS with Fargate
- Amazon ECR
- Application Load Balancer
- Amazon RDS for PostgreSQL
- GitHub Actions
- SonarQube Cloud and Trivy
- Amazon CloudWatch

## Architecture

The local application runs as Docker containers. The AWS deployment design uses Amazon ECS with AWS Fargate to run the five services.

```text
Customers
   |
Application Load Balancer
   |
Gateway Service
   |
   +---- User Service
   +---- Inventory Service
   +---- Order Service
   +---- Payment Service
                |
        Amazon RDS PostgreSQL
```

Amazon ECR stores the Docker images. AWS IAM and Secrets Manager support access control and sensitive configuration. Amazon CloudWatch is used for monitoring.

## Run Locally

### Prerequisites

- Git
- Docker Desktop or Docker Engine
- Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/EEI6369-Mini-Project/EEI6369_Mini-Project.git
cd EEI6369_Mini-Project
```

### 2. Configure environment variables

Create a local `.env` file if required by the Compose configuration. Set the internal service tokens required by the application:

```env
INTERNAL_API_TOKEN=your_local_token
ORDER_SERVICE_INTERNAL_TOKEN=your_local_token
```

Do not commit `.env` files or real credentials to the repository.

### 3. Build and start the services

Build the Docker images using the Dockerfiles and image names referenced in `compose.yaml`. Then run:

```bash
docker compose up -d
```

### 4. Check the services

```bash
docker compose ps
docker compose logs -f
```

The Gateway is exposed on:

```text
http://localhost:8080
```

Use the API endpoints implemented by the application for testing.

### 5. Stop the services

```bash
docker compose down
```

## AWS Deployment

The AWS deployment uses:

1. Docker images for the five Spring Boot services.
2. Amazon ECR to store the images.
3. Amazon ECS with AWS Fargate to run the containers.
4. An Application Load Balancer to route requests to the Gateway.
5. Amazon RDS for PostgreSQL for persistent data.
6. AWS IAM and Secrets Manager for permissions and sensitive configuration.
7. Amazon CloudWatch for logs and monitoring.

The database should remain private and allow connections only from authorized application resources.

## DevSecOps Pipeline

GitHub Actions automates the application delivery workflow:

```text
GitHub Push
    |
Maven Build and Tests
    |
SonarQube Cloud Analysis
    |
Docker Image Build
    |
Trivy Vulnerability Scan
    |
Push Images to Amazon ECR
    |
Deploy to Amazon ECS
```

Deployment is subject to the checks and conditions configured in the GitHub Actions workflow.

## Future Improvements

- Load testing to evaluate performance during flash-sale traffic.
- ECS auto-scaling configuration and testing.
- Amazon SQS for asynchronous order processing.
- Defined and tested backup and disaster-recovery objectives.
- Further monitoring and cost optimization.

## Repository

https://github.com/EEI6369-Mini-Project/EEI6369_Mini-Project

**Course:** EEI6369 – Cloud Computing  
**Institution:** The Open University of Sri Lanka

