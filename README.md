# 🏥 Hospital Management System – CarePoint

A web-based Hospital Management System developed using Java, Spring Boot, Spring Security, JWT, Hibernate, MySQL, and Thymeleaf.

CarePoint helps hospitals manage patients, doctors, appointments, billing, medical records, and prescriptions through a centralized platform with role-based access control.

## 📌 Project Overview

The Hospital Management System provides separate access for three types of users:

- **Admin:** Manages hospital operations and monitors the system.
- **Doctor:** Views assigned patients, appointments, medical records, and prescriptions.
- **Patient:** Books and manages appointments and views personal medical information.

## ✨ Features

### Authentication and Security
- User registration and login.
- JWT-based authentication.
- Spring Security integration.
- Role-based authorization (ADMIN, DOCTOR, PATIENT).
- Password encryption using BCrypt.

### Patient Management
- Add, view, update, and manage patient information.
- Patient-specific access to medical information.

### Doctor Management
- Manage doctor profiles and specializations.
- View assigned patient appointments.

### Appointment Management
- Book and manage appointments.
- Appointment cancellation.
- Appointment status management.
- Scheduled appointment reminder emails.

### Billing Management
- Create and manage patient bills.
- Track payment status.

### Medical Records
- Create and manage patient medical records.
- Role-based access to medical information.

### Prescription Management
- Create, view, update, and delete prescriptions.
- Access restrictions based on user roles and patient relationships.

### Dashboard
- Hospital statistics and summary.
- Patient, doctor, appointment, and prescription counts.
- Revenue and pending billing information.

### Audit Logging
- Track important application activities.
- Record usernames, HTTP methods, request paths, and response statuses.

### Additional Features
- RESTful APIs.
- Swagger API documentation.
- Input validation and exception handling.
- Email notifications using Mailtrap.
- Unit and controller testing.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring Security | Application security |
| JWT | Authentication |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL 8 | Database |
| Thymeleaf | Server-side templates |
| HTML, CSS, JavaScript | Frontend |
| Maven | Build management |
| Swagger / OpenAPI | API documentation |
| JUnit and Mockito | Testing |
| Mailtrap | Email testing |
| Git and GitHub | Version control |

## 🏗️ Project Architecture

The project follows a layered architecture:

```text
com.hospital
│
├── aspect
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
└── service
```

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains business logic.
- **Repository:** Handles database operations.
- **Entity:** Represents database tables.
- **DTO:** Transfers request and response data.
- **Security:** Handles JWT authentication and authorization.
- **Exception:** Handles application errors.
- **Aspect:** Implements audit logging.

## 🗄️ Database Configuration

The application uses MySQL.

Create the database:

```sql
CREATE DATABASE hospital_db;
```

Configure the following environment variables before running the application:

| Environment Variable | Description |
|---|---|
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| JWT_SECRET | Base64-encoded JWT signing secret |
| APP_MAIL_FROM | Sender email address |
| MAIL_HOST | SMTP host |
| MAIL_PORT | SMTP port |
| MAIL_USERNAME | SMTP username |
| MAIL_PASSWORD | SMTP password |

The database URL is configured in `application.properties` as:

```text
jdbc:mysql://localhost:3306/hospital_db
```

Never commit actual credentials or secret values to GitHub.

## 🚀 How to Run the Project

### Prerequisites

- Java 21
- MySQL 8
- Maven
- Eclipse IDE or another Java IDE

### Step 1: Clone the repository

```bash
git clone https://github.com/Niceazam/Hospital-Management-System.git
```

### Step 2: Open the project

Import the project into Eclipse as an existing Maven project.

### Step 3: Configure the environment variables

Set the required database, JWT, and SMTP environment variables listed above.

### Step 4: Run the application

Using Maven:

```bash
mvn spring-boot:run
```

Or run `HospitalManagementSystemApplication.java` as a Java application in Eclipse.

### Step 5: Open the application

Application:

```text
http://localhost:8080
```

Swagger API documentation:

```text
http://localhost:8080/swagger-ui/index.html
```

## 🧪 Testing

Run the test suite using:

```bash
mvn clean test
```

Build the project using:

```bash
mvn clean install
```

The project includes controller and service tests using JUnit and Mockito.

## 📚 API Documentation

Swagger UI provides interactive API documentation and allows users to explore and test REST endpoints.

```text
http://localhost:8080/swagger-ui/index.html
```

## 📸 Application Screenshots

### 1. Admin Dashboard

![CarePoint Admin Dashboard](screenshots/admin-dashboard.png)

### 2. Patient Management

![CarePoint Patient Management](screenshots/patient-management.png)

### 3. Appointment Management

![CarePoint Appointment Management](screenshots/appointment-management.png)

### 4. Prescription Management

![CarePoint Prescription Management](screenshots/prescription-management.png)

## 👨‍💻 Developer

**Md Nice Azam**

Java Backend Developer | Spring Boot | MySQL

- GitHub: https://github.com/Niceazam
- LinkedIn: https://linkedin.com/in/nice-azam-java-developer

## 🎯 Project Purpose

This project was developed to strengthen practical knowledge of Java backend development, Spring Boot, REST APIs, database integration, authentication, authorization, and software testing.

---

**Developed with Java and Spring Boot.**
