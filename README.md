# Library Management System

A Spring Boot library management app built with Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, MySQL, and Lombok.

## Tech Stack

- Java 17 source compatibility
- Java 25 runtime supported
- Spring Boot 3.2.3
- Maven
- MySQL 8
- Thymeleaf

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
`-- pom.xml
```

## Prerequisites

- Java 25 installed
- Maven 3.9+
- MySQL 8 running locally

## Database Setup

Create the database in MySQL:

```sql
CREATE DATABASE library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The app is currently configured with:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=ROOT
```

These values are in `src/main/resources/application.properties`.

## Run the App

From the project root:

```powershell
cd c:\Users\ADMIN\Downloads\lms-project\lms
C:\Users\ADMIN\tools\apache-maven-3.9.14\bin\mvn.cmd spring-boot:run
```

If `mvn` is already available in your terminal, this also works:

```powershell
mvn spring-boot:run
```

Open:

```text
http://localhost:8080/login
```

## Default Login

- Admin: `admin` / `admin123`
- User: `user1` / `user123`

These users are created automatically on startup by `DataInitializer`.

## Build a Jar

```powershell
C:\Users\ADMIN\tools\apache-maven-3.9.14\bin\mvn.cmd clean package
java -jar target\lms-1.0.0.jar
```

## Notes

- The project now uses Lombok `1.18.44` so it can run correctly on Java 25.
- If port `8080` is already in use, stop the old process or run on another port:

```powershell
C:\Users\ADMIN\tools\apache-maven-3.9.14\bin\mvn.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

- Hibernate may print a warning about `MySQL8Dialect`; the app still runs.

## Common Issues

- `Access denied for user`: verify MySQL username, password, and grants.
- `Unknown database 'library_db'`: create the database first.
- `Port 8080 was already in use`: stop the existing process on 8080 or change the server port.
- `mvn is not recognized`: use the full Maven path shown above or reopen the terminal after Maven installation.
