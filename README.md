# Library Management System

A full-stack library management application built with Spring Boot, Thymeleaf, Spring Security, Spring Data JPA, MySQL, and Lombok.

## Features

- Role-based login with admin and user access
- Book management with add, edit, delete, and detail pages
- Author management
- Issue and return workflow for books
- Borrowing history
- Dashboard views
- Form validation and error handling
- Seeded default users on first startup

## Tech Stack

- Java 17 source compatibility
- Java 25 runtime support
- Spring Boot 3.2.3
- Spring MVC
- Spring Security
- Spring Data JPA
- Thymeleaf
- MySQL 8
- Maven
- Lombok 1.18.44

## Project Structure

```text
lms/
|-- src/main/java/com/library/lms/
|   |-- LibraryManagementApplication.java
|   |-- config/
|   |-- controller/
|   |-- dto/
|   |-- entity/
|   |-- exception/
|   |-- repository/
|   `-- service/
|-- src/main/resources/
|   |-- application.properties
|   |-- db-setup.sql
|   |-- static/
|   `-- templates/
|-- .gitignore
|-- pom.xml
`-- README.md
```

## Prerequisites

- Java 25 installed
- Maven 3.9 or later
- MySQL 8 running locally

## Database Setup

Create the database:

```sql
CREATE DATABASE library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Current datasource settings in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=ROOT
```

## Run the Application

From the project folder:

```powershell
cd c:\Users\ADMIN\Downloads\lms-project\lms
C:\Users\ADMIN\tools\apache-maven-3.9.14\bin\mvn.cmd spring-boot:run
```

If Maven is already available in your terminal:

```powershell
mvn spring-boot:run
```

Open the app in your browser:

```text
http://localhost:8080/login
```

## Default Login Accounts

- Admin: `admin` / `admin123`
- User: `user1` / `user123`

These accounts are created automatically by `DataInitializer` on first startup.

## Build the Jar

```powershell
C:\Users\ADMIN\tools\apache-maven-3.9.14\bin\mvn.cmd clean package
java -jar target\lms-1.0.0.jar
```

## Run on Another Port

If port `8080` is already in use:

```powershell
C:\Users\ADMIN\tools\apache-maven-3.9.14\bin\mvn.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

Then open:

```text
http://localhost:8081/login
```

## Common Issues

- `Access denied for user`
  Check MySQL username, password, and privileges.
- `Unknown database 'library_db'`
  Create the database before starting the app.
- `Port 8080 was already in use`
  Stop the old process or run on another port.
- `mvn is not recognized`
  Use the full Maven path shown above or reopen the terminal after installing Maven.

## Notes

- The project runs successfully with Java 25 after updating Lombok to `1.18.44`.
- Hibernate may show a warning about `MySQL8Dialect`; this does not stop the app from running.
