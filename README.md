# Citizen Services & Grievance Redressal System

A complete end-to-end Spring Boot MVC application for e-governance workflows including citizen registration, service request management, grievance tracking, inter-department approval routing, and SLA analytics.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.2.5, Java 17 |
| Security | Spring Security (BCrypt, role-based) |
| ORM | Spring Data JPA / Hibernate |
| Database | H2 (in-memory, default) / MySQL (optional) |
| Templates | Thymeleaf + Thymeleaf Security Extras |
| UI | Bootstrap 5.3 + Bootstrap Icons |
| Build | Maven |

---

## Prerequisites

- JDK 17 or higher
- Maven 3.8+

---

## Quick Start (H2 In-Memory DB)

```bash
# Clone or unzip the project
cd citizen-services

# Build
mvn clean package -DskipTests

# Run
mvn spring-boot:run
```

Then open **http://localhost:8080**

---

## Switch to MySQL

1. Edit `src/main/resources/application.properties`
2. Comment out the H2 block and uncomment the MySQL block:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/citizen_services?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

3. Restart — Hibernate will auto-create all tables (`spring.jpa.hibernate.ddl-auto=update`).

---

## Demo Accounts (seeded automatically on first run)

| Role | Username | Password |
|------|----------|----------|
| Admin | admin@gov.in | admin123 |
| Service Officer | officer@gov.in | officer123 |
| Verification Officer | verifier@gov.in | verifier123 |
| Department Head | head@gov.in | head123 |
| Grievance Officer | grievance@gov.in | grievance123 |
| Citizen | ramesh@example.com | citizen123 |

---

## Modules

### 1. Citizen Registration & Digital Identity
- Register citizens with national ID, DOB, district
- Mock Aadhaar/DigiLocker verification (PENDING → VERIFIED/REJECTED)
- Officers can manage and verify citizen profiles

### 2. Service Request & Document Verification
- Citizens apply for certificates (Birth, Income, Caste, Domicile, etc.)
- Document upload (stored as file path/metadata)
- Officers review and approve/reject applications

### 3. Grievance Logging & Resolution
- Citizens file grievances by department
- Officers assign, update, and close grievances
- Citizen feedback/rating on resolution

### 4. Inter-Department Workflow & Approval Routing
- Multi-stage approval chains per service request
- Department heads can approve, reject, or escalate stages
- Route requests to additional departments dynamically

### 5. Service Delivery Analytics & SLA Monitoring
- Real-time KPI dashboard (citizens, requests, grievances)
- Request and grievance status breakdown charts
- SLA compliance tracking per department with health indicators (Compliant / At Risk / Breached)
- Manual SLA metric entry or automatic generation

---

## Project Structure

```
citizen-services/
├── src/main/java/com/gov/citizenservices/
│   ├── CitizenServicesApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── DataInitializer.java
│   ├── controller/
│   │   ├── HomeController.java
│   │   ├── CitizenController.java
│   │   ├── ServiceRequestController.java
│   │   ├── GrievanceController.java
│   │   ├── WorkflowController.java
│   │   └── AnalyticsController.java
│   ├── model/
│   │   ├── UserAccount.java
│   │   ├── Citizen.java
│   │   ├── ServiceRequest.java
│   │   ├── Grievance.java
│   │   ├── ApprovalStage.java
│   │   └── SlaMetric.java
│   ├── repository/        (JPA repositories)
│   └── service/           (business logic)
└── src/main/resources/
    ├── application.properties
    ├── static/
    │   ├── css/style.css
    │   └── js/app.js
    └── templates/
        ├── auth/login.html, register.html
        ├── citizen/list.html, detail.html, profile.html
        ├── service/list.html, form.html, detail.html
        ├── grievance/list.html, form.html, detail.html
        ├── workflow/list.html, detail.html
        ├── analytics/dashboard.html, sla.html
        └── dashboard.html
```

---

## H2 Console

Access the H2 database console at **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:citizendb`
- Username: `sa` | Password: *(blank)*
