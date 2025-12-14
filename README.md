# BDI Fund Platform - Backend

## Project Overview

Backend service สำหรับระบบจัดการกองทุน BDI (Bridge Fund Platform) สร้างด้วย Spring Boot 3.5.3 และ Java 24

## Project Structure

```
fund/
└── src/main/java/th/or/bdi/fund/
    ├── controller/             # REST Controllers (API endpoints)
    │   ├── AdminController.java
    │   ├── ApprovalLetterController.java
    │   ├── FileController.java
    │   ├── GrantApplicationController.java
    │   ├── ProjectController.java
    │   └── ...
    ├── service/                # Business Logic Layer (organized by feature)
    │   ├── admin/              # Admin use cases
    │   ├── approvalletter/    # Approval letter services
    │   ├── file/              # File management services
    │   ├── grantapplication/  # Grant application services
    │   ├── project/           # Project management services
    │   ├── votingagenda/      # Voting agenda services
    │   └── ...
    ├── repository/             # JPA Repositories (Data Access Layer)
    │   ├── GrantApplicationRepository.java
    │   ├── ProjectRepository.java
    │   └── ...
    ├── entity/                 # JPA Entities (Database Models)
    │   ├── GrantApplicationJpa.java
    │   ├── ProjectJpa.java
    │   ├── GrantDisbursementRequestJpa.java
    │   └── ...
    ├── domain/                 # Domain Layer
    │   ├── service/           # Domain Services (business rules)
    │   │   ├── ApplicationCodeGeneratorService.java
    │   │   ├── ProjectDomainService.java
    │   │   └── ...
    │   └── valueobject/       # Value Objects
    ├── config/                 # Spring Configuration
    │   ├── security/          # Security configuration (JWT, roles)
    │   ├── storage/           # Object storage configuration (MinIO/S3)
    │   └── ...
    ├── exception/              # Exception Handling
    │   ├── ControllerAdvice.java
    │   └── base/              # Base exception classes
    ├── scheduler/              # Scheduled Tasks
    │   ├── FileCleanupScheduler.java
    │   ├── NotificationBatchJob.java
    │   └── VotingAgendaScheduler.java
    ├── util/                   # Utility Classes
    │   ├── DateTimeFormatHelper.java
    │   ├── JsonUtils.java
    │   └── ...
    └── FundApplication.java    # Main Application Class
```

## Architecture Layers

### 1. Controller Layer (`controller/`)
- REST API endpoints
- Request/Response handling
- Input validation
- Authentication & Authorization

### 2. Service Layer (`service/`)
- Business logic implementation
- Orchestrates domain services and repositories
- Organized by feature/domain (admin, file, project, etc.)
- Contains DTOs and mappers for each feature

### 3. Repository Layer (`repository/`)
- Data access abstraction
- JPA repositories for database operations
- Custom query methods

### 4. Entity Layer (`entity/`)
- JPA entities representing database tables
- Database schema mapping
- Relationships between entities

### 5. Domain Layer (`domain/`)
- **Domain Services**: Core business logic and rules
- **Value Objects**: Immutable domain concepts
- Independent of infrastructure concerns

### 6. Configuration (`config/`)
- Spring Boot configuration
- Security configuration (JWT authentication, role-based authorization)
- Object storage configuration (MinIO/S3)
- External API configuration

## Key Features

- **Grant Application Management**: ระบบจัดการการสมัครขอรับทุน
- **Project Management**: จัดการโครงการและข้อมูลโครงการ
- **Document Management**: จัดการเอกสารและไฟล์ (รองรับ MinIO และ S3)
- **Approval Workflow**: ระบบอนุมัติและลงนามเอกสาร
- **Voting Agenda**: ระบบจัดการวาระการประชุมและการลงคะแนน
- **Disbursement Management**: ระบบจัดการการจ่ายเงินทุน
- **Notification System**: ระบบแจ้งเตือนและส่งจดหมาย
- **File Cleanup**: ระบบทำความสะอาดไฟล์ที่ไม่ได้ใช้งาน (scheduled task)

## Technology Stack

- **Framework**: Spring Boot 3.5.3
- **Java**: Java 24
- **Database**: MySQL (via Spring Data JPA)
- **Security**: Spring Security with JWT
- **Object Storage**: MinIO / AWS S3
- **Document Generation**: JasperReports
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Build Tool**: Maven

## Configuration

### Environment Variables

- Database: `DB_SERVICE`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS`
- JWT: `JWT_SECRET`
- Object Storage: `OBJECT_STORAGE_TYPE`, `OBJECT_STORAGE_ENDPOINT`, `OBJECT_STORAGE_BUCKET`, `OBJECT_STORAGE_ACCESS_KEY`, `OBJECT_STORAGE_SECRET_KEY`
- External API: `EXTERNAL_API_BASE_URL`, `EXTERNAL_API_CONSUMER_KEY`, `EXTERNAL_API_CONSUMER_SECRET`, `EXTERNAL_API_AGENT_ID`

### Application Properties

Configuration files:
- `application.yml` - Main configuration
- `application.properties` - Application name
- `messages_en.properties` / `messages_th.properties` - Internationalization

## Running the Application

```bash
# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Or using Docker
docker-compose up
```

## API Documentation

Swagger UI available at: `http://localhost:8081/swagger-ui.html`
API Docs available at: `http://localhost:8081/api-docs` 