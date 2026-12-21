# Student Management System

A full-stack **Student Management System** developed using **Java 21, Spring Boot, Spring Security, JWT Authentication, Maven, Angular, and PostgreSQL**.

The application provides role-based access to administrators, teachers, parents, and students. It helps manage student information, classrooms, attendance, academic reports, and leave requests through a centralized dashboard.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Technologies Used](#technologies-used)
3. [Application Architecture](#application-architecture)
4. [Project Structure](#project-structure)
5. [User Roles](#user-roles)
6. [Features](#features)
7. [Backend Setup](#backend-setup)
8. [Frontend Setup](#frontend-setup)
9. [Database Configuration](#database-configuration)
10. [API Endpoints](#api-endpoints)
11. [Authentication and Security](#authentication-and-security)
12. [Running the Application](#running-the-application)

---

## Project Overview

The Student Management System is designed to simplify and organize school management activities.

It provides a shared dashboard with different menus and permissions based on the logged-in user's role.

The backend is developed using Spring Boot REST APIs, and the frontend is developed using Angular. PostgreSQL is used to store application data.

### Main Objectives

- Manage student information.
- Manage teachers and parents.
- Manage classrooms and teacher assignments.
- Track student attendance.
- Maintain academic reports and examination results.
- Submit and manage student leave requests.
- Provide secure login and role-based access.
- Allow parents to monitor their children's academic information.

---

## Technologies Used

### Backend

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM framework |
| Spring Security | Application security |
| JWT | Token-based authentication |
| BCrypt | Password encryption |
| Maven | Dependency and build management |
| Bean Validation | Request validation |
| PostgreSQL Driver | Database connectivity |

### Frontend

| Technology | Purpose |
|---|---|
| Angular | Frontend framework |
| TypeScript | Application programming |
| HTML5 | Page structure |
| CSS3 | Styling and layout |
| Angular Router | Page navigation |
| Angular HttpClient | Backend API communication |
| RxJS | Asynchronous data handling |

### Database and Development Tools

| Tool | Purpose |
|---|---|
| PostgreSQL | Relational database |
| pgAdmin | Database management |
| IntelliJ IDEA | Backend development |
| Visual Studio Code | Frontend development |
| Postman | REST API testing |
| Git | Version control |
| GitHub | Source code repository |

---

## Application Architecture

The application follows a layered backend architecture.

```text
                 USER
                   |
                   v
          ANGULAR FRONTEND
          (Visual Studio Code)
                   |
                   v
              HTTP REQUEST
                   |
                   v
          SPRING BOOT BACKEND
           (IntelliJ IDEA)
                   |
                   v
          SPRING SECURITY
           JWT AUTHENTICATION
                   |
                   v
              CONTROLLER
                   |
                   v
               SERVICE
                   |
                   v
              REPOSITORY
                   |
                   v
              HIBERNATE
                   |
                   v
             POSTGRESQL
```

### Backend Request Flow

1. The user performs an action in the Angular application.
2. Angular sends an HTTP request to the Spring Boot REST API.
3. Spring Security validates the JWT token.
4. The controller receives the request.
5. The service layer handles business logic and authorization.
6. The repository communicates with the database.
7. PostgreSQL stores or retrieves the required data.
8. The backend returns a response to Angular.

---

## Project Structure

The repository contains two main application folders:

```text
Student-Management-System/
│
├── sms-backend/
│   │
│   └── sms-backend/
│       │
│       ├── .mvn/
│       │   └── wrapper/
│       │
│       ├── src/
│       │   │
│       │   ├── main/
│       │   │   │
│       │   │   ├── java/
│       │   │   │   └── com/
│       │   │   │       └── school/
│       │   │   │           └── sms/
│       │   │   │               │
│       │   │   │               ├── SmsBackendApplication.java
│       │   │   │               │
│       │   │   │               ├── config/
│       │   │   │               │   ├── DataSeeder.java
│       │   │   │               │   └── SecurityConfig.java
│       │   │   │               │
│       │   │   │               ├── controller/
│       │   │   │               │   ├── AuthController.java
│       │   │   │               │   ├── AdminController.java
│       │   │   │               │   ├── TeacherController.java
│       │   │   │               │   ├── ParentController.java
│       │   │   │               │   └── StudentController.java
│       │   │   │               │
│       │   │   │               ├── dto/
│       │   │   │               │   ├── auth/
│       │   │   │               │   ├── student/
│       │   │   │               │   ├── teacher/
│       │   │   │               │   ├── parent/
│       │   │   │               │   ├── classroom/
│       │   │   │               │   ├── attendance/
│       │   │   │               │   ├── report/
│       │   │   │               │   └── leave/
│       │   │   │               │
│       │   │   │               ├── entity/
│       │   │   │               │   ├── User.java
│       │   │   │               │   ├── Student.java
│       │   │   │               │   ├── Teacher.java
│       │   │   │               │   ├── Parent.java
│       │   │   │               │   ├── ClassRoom.java
│       │   │   │               │   ├── Attendance.java
│       │   │   │               │   ├── Report.java
│       │   │   │               │   └── LeaveRequest.java
│       │   │   │               │
│       │   │   │               ├── enums/
│       │   │   │               │   ├── Role.java
│       │   │   │               │   ├── AttendanceStatus.java
│       │   │   │               │   └── LeaveStatus.java
│       │   │   │               │
│       │   │   │               ├── exception/
│       │   │   │               │   ├── GlobalExceptionHandler.java
│       │   │   │               │   ├── ResourceNotFoundException.java
│       │   │   │               │   ├── BadRequestException.java
│       │   │   │               │   └── UnauthorizedException.java
│       │   │   │               │
│       │   │   │               ├── repository/
│       │   │   │               │   ├── UserRepository.java
│       │   │   │               │   ├── StudentRepository.java
│       │   │   │               │   ├── TeacherRepository.java
│       │   │   │               │   ├── ParentRepository.java
│       │   │   │               │   ├── ClassRoomRepository.java
│       │   │   │               │   ├── AttendanceRepository.java
│       │   │   │               │   ├── ReportRepository.java
│       │   │   │               │   └── LeaveRequestRepository.java
│       │   │   │               │
│       │   │   │               ├── security/
│       │   │   │               │   ├── JwtUtil.java
│       │   │   │               │   ├── JwtFilter.java
│       │   │   │               │   └── CustomUserDetailsService.java
│       │   │   │               │
│       │   │   │               └── service/
│       │   │   │                   ├── impl/
│       │   │   │                   │   ├── AuthServiceImpl.java
│       │   │   │                   │   ├── AdminServiceImpl.java
│       │   │   │                   │   ├── StudentServiceImpl.java
│       │   │   │                   │   ├── TeacherServiceImpl.java
│       │   │   │                   │   ├── ParentServiceImpl.java
│       │   │   │                   │   ├── AttendanceServiceImpl.java
│       │   │   │                   │   ├── ReportServiceImpl.java
│       │   │   │                   │   ├── LeaveServiceImpl.java
│       │   │   │                   │   └── ClassRoomServiceImpl.java
│       │   │   │                   │
│       │   │   │                   ├── AuthService.java
│       │   │   │                   ├── StudentService.java
│       │   │   │                   ├── TeacherService.java
│       │   │   │                   ├── ParentService.java
│       │   │   │                   ├── AttendanceService.java
│       │   │   │                   ├── ReportService.java
│       │   │   │                   ├── LeaveService.java
│       │   │   │                   └── ClassRoomService.java
│       │   │   │
│       │   │   └── resources/
│       │   │       └── application.properties
│       │   │
│       │   └── test/
│       │
│       ├── .gitignore
│       ├── .gitattributes
│       ├── mvnw
│       ├── mvnw.cmd
│       └── pom.xml
│
├── sms-frontend/
│   │
│   ├── .vscode/
│   ├── public/
│   │
│   ├── src/
│   │   │
│   │   ├── app/
│   │   │   │
│   │   │   ├── core/
│   │   │   │   ├── guards/
│   │   │   │   │   └── auth.guard.ts
│   │   │   │   │
│   │   │   │   ├── interceptors/
│   │   │   │   │   └── auth.interceptor.ts
│   │   │   │   │
│   │   │   │   └── services/
│   │   │   │       ├── auth.service.ts
│   │   │   │       ├── admin.service.ts
│   │   │   │       ├── student.service.ts
│   │   │   │       └── user.service.ts
│   │   │   │
│   │   │   ├── features/
│   │   │   │   ├── auth/
│   │   │   │   │   ├── login/
│   │   │   │   │   └── register/
│   │   │   │   │
│   │   │   │   ├── admin/
│   │   │   │   │   ├── dashboard/
│   │   │   │   │   ├── student/
│   │   │   │   │   ├── teacher/
│   │   │   │   │   ├── parent/
│   │   │   │   │   ├── classroom/
│   │   │   │   │   ├── attendance/
│   │   │   │   │   ├── leave/
│   │   │   │   │   ├── report/
│   │   │   │   │   └── users/
│   │   │   │   │
│   │   │   └── report/
│   │   │
│   │   ├── index.html
│   │   ├── main.ts
│   │   └── styles.css
│   │
│   ├── angular.json
│   ├── package.json
│   ├── package-lock.json
│   ├── tsconfig.json
│   └── tsconfig.app.json
│
├── .gitignore
└── README.md
```

*Note: This is a documented overview of the application's organization. Some folders may contain additional files.*

---

## User Roles

The system supports four user roles:

| Role | Description |
|---|---|
| ADMIN | Manages the overall school system |
| TEACHER | Manages assigned classrooms, students, attendance, reports, and leave approvals |
| PARENT | Views children's profiles and academic reports |
| STUDENT | Views personal information, attendance, reports, and manages leave requests |

---

## Features

### 1. Authentication and Authorization

- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based access control.
- Protected Angular routes.
- Authorization checks in backend APIs.

### 2. Admin Dashboard

- Dashboard overview.
- Student management.
- Teacher management.
- Parent management.
- Classroom management.
- User management.
- Attendance management.
- Leave management.
- Academic report management.

### 3. Teacher Dashboard

- View teacher profile.
- View assigned classrooms.
- View students in assigned classrooms.
- Mark student attendance.
- Update and delete attendance records.
- Create and manage academic reports.
- View student leave requests.
- Approve or reject leave requests.

### 4. Parent Dashboard

- View parent profile.
- View registered children.
- View individual child profiles.
- View children's academic reports.

### 5. Student Dashboard

- View personal profile.
- View classroom details.
- View attendance records.
- View academic reports.
- Apply for leave.
- View leave request status.

### 6. Classroom Management

- Create and manage classrooms.
- Assign teachers to classrooms.
- Assign designated class teachers.
- Manage classroom and academic year information.

### 7. Attendance Management

- Mark attendance as PRESENT or ABSENT.
- View attendance records.
- Update attendance.
- Prevent duplicate attendance for the same student and date.
- Restrict teacher attendance access to assigned classrooms.

### 8. Leave Management

- Submit leave requests.
- View leave history.
- Track PENDING, APPROVED, and REJECTED statuses.
- Approve or reject leave requests.
- Store rejection reasons and approver details.

### 9. Academic Report Management

- Create examination reports.
- Store total and obtained marks.
- Maintain grades and remarks.
- View student academic performance.
- Validate obtained marks against total marks.

---

## Backend Setup

### Prerequisites

Install the following:

- JDK 21
- Maven (or use the included Maven Wrapper)
- PostgreSQL
- IntelliJ IDEA
- Postman (optional, for API testing)

### Step 1: Clone the Repository

```bash
git clone https://github.com/roshaniist/student-management-system.git
```

### Step 2: Open Backend Project

Open the following folder in IntelliJ IDEA:

```text
Student-Management-System/sms-backend/sms-backend
```

### Step 3: Create PostgreSQL Database

Open pgAdmin or PostgreSQL and execute:

```sql
CREATE DATABASE sms_db;
```

### Step 4: Configure Database

Create or update:

```text
src/main/resources/application.properties
```

Add your own local database credentials:

```properties
spring.application.name=sms-backend

server.port=8085

spring.datasource.url=jdbc:postgresql://localhost:5432/sms_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_DATABASE_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

**Important:** Replace `YOUR_DATABASE_PASSWORD` with your local PostgreSQL password. Do not commit database passwords or other secrets to GitHub.

### Step 5: Run Backend

Using IntelliJ IDEA, run:

```text
SmsBackendApplication.java
```

Or use the Maven Wrapper from the backend directory:

Windows:

```bash
.\mvnw.cmd spring-boot:run
```

The backend runs at:

```text
http://localhost:8085
```

---

## Frontend Setup

### Prerequisites

Install:

- Node.js
- npm
- Angular CLI
- Visual Studio Code

### Step 1: Open Frontend Project

Open the following folder in Visual Studio Code:

```text
Student-Management-System/sms-frontend
```

### Step 2: Install Dependencies

Open the VS Code terminal and execute:

```bash
npm install
```

### Step 3: Run Angular Application

```bash
ng serve
```

Or:

```bash
npm start
```

The frontend runs at:

```text
http://localhost:4200
```

---

## Database Configuration

Database: **PostgreSQL**

Database name:

```text
sms_db
```

Main database entities:

- User
- Student
- Teacher
- Parent
- ClassRoom
- Attendance
- Report
- LeaveRequest

Hibernate/JPA manages entity persistence and database operations.

---

## API Endpoints

Base URL:

```text
http://localhost:8085/api
```

### Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register a user |
| POST | `/auth/login` | Authenticate a user |

### Admin APIs

Base path:

```text
/api/admin
```

Used for administrative management of students, teachers, parents, classrooms, users, attendance, reports, and leave requests.

### Teacher APIs

Base path:

```text
/api/teacher
```

| Method | Endpoint | Description |
|---|---|---|
| GET | `/me/profile` | Get teacher profile |
| GET | `/me/classrooms` | Get assigned classrooms |
| GET | `/classrooms/{classRoomId}/students` | Get classroom students |
| POST | `/attendance` | Mark attendance |
| GET | `/attendance` | Get attendance records |
| PUT | `/attendance/{attendanceId}` | Update attendance |
| DELETE | `/attendance/{attendanceId}` | Delete attendance |
| POST | `/reports` | Create academic report |
| GET | `/reports` | Get reports |
| PUT | `/reports/{reportId}` | Update report |
| DELETE | `/reports/{reportId}` | Delete report |
| GET | `/leaves` | Get leave requests |
| GET | `/leaves/pending` | Get pending leave requests |
| PATCH | `/leaves/{id}/approve` | Approve leave |
| PATCH | `/leaves/{id}/reject` | Reject leave |

### Parent APIs

Base path:

```text
/api/parent
```

| Method | Endpoint | Description |
|---|---|---|
| GET | `/me/profile` | Get parent profile |
| GET | `/me/children` | Get children's information |
| GET | `/me/children/{studentId}/profile` | Get child profile |
| GET | `/me/children/{studentId}/reports` | Get child's academic reports |

### Student APIs

Base path:

```text
/api/student
```

| Method | Endpoint | Description |
|---|---|---|
| GET | `/me/profile` | Get student profile |
| GET | `/me/classroom` | Get classroom information |
| GET | `/me/attendance` | Get attendance |
| GET | `/me/reports` | Get academic reports |
| POST | `/leaves` | Apply for leave |
| GET | `/me/leaves` | View leave requests |

*The endpoint list above highlights the main APIs; refer to the corresponding controllers for the complete API definitions.*

---

## Authentication and Security

The application uses Spring Security and JWT authentication.

### JWT Authentication Flow

1. The user submits login credentials.
2. The backend validates the credentials.
3. Spring Security authenticates the user.
4. The backend generates a JWT token.
5. Angular stores the authentication information.
6. The HTTP interceptor attaches the JWT token to protected API requests.
7. The backend validates the token before allowing access.

### Security Features

- JWT-based authentication.
- BCrypt password hashing.
- Role-based access control (RBAC).
- Protected API endpoints.
- Authentication guard in Angular.
- Ownership checks for student and parent data.
- Teacher access restricted to assigned classrooms.

---

## Running the Application

Start the PostgreSQL database first.

Then run the backend and frontend separately.

| Application | Tool | URL |
|---|---|---|
| Backend | IntelliJ IDEA | `http://localhost:8085` |
| Frontend | Visual Studio Code | `http://localhost:4200` |
| Database | PostgreSQL | `localhost:5432` |

Once both applications are running, open the frontend URL in your browser and log in using an available account.

---

## Development Tools

**Backend Development:** IntelliJ IDEA

**Frontend Development:** Visual Studio Code

**Database Management:** PostgreSQL and pgAdmin

**API Testing:** Postman

**Version Control:** Git and GitHub

---

## Author

**Roshan Kumar**

GitHub: [@roshaniist](https://github.com/roshaniist)

---

## License

This project is developed for learning and educational purposes.
