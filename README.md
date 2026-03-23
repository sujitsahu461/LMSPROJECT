# 📚 Library Management System (LMS)

A production-quality **Library Management System** built with **Spring Boot 3**, **Spring MVC**, **Thymeleaf**, **Spring Data JPA**, **MySQL**, **Lombok**, and **Spring Security**.

---

## 🗂 Project Structure

```
lms/
├── src/main/java/com/library/lms/
│   ├── LibraryManagementApplication.java    ← Entry point
│   ├── config/
│   │   └── SecurityConfig.java              ← Spring Security setup
│   ├── controller/
│   │   ├── AuthController.java              ← Login + Dashboard
│   │   ├── BookController.java              ← Book CRUD + pagination
│   │   ├── AuthorController.java            ← Author CRUD
│   │   ├── UserController.java              ← User management (admin)
│   │   └── IssueController.java             ← Issue/Return operations
│   ├── service/
│   │   ├── BookService.java
│   │   ├── AuthorService.java
│   │   ├── UserService.java
│   │   ├── IssueService.java
│   │   ├── CustomUserDetailsService.java    ← Spring Security integration
│   │   └── DataInitializer.java             ← Seeds roles + default users
│   ├── repository/
│   │   ├── BookRepository.java
│   │   ├── AuthorRepository.java
│   │   ├── UserRepository.java
│   │   ├── RoleRepository.java
│   │   └── IssueRecordRepository.java
│   ├── entity/
│   │   ├── Book.java
│   │   ├── Author.java
│   │   ├── User.java
│   │   ├── Role.java
│   │   └── IssueRecord.java
│   ├── dto/
│   │   ├── BookDto.java
│   │   └── UserDto.java
│   └── exception/
│       ├── ResourceNotFoundException.java
│       ├── DuplicateResourceException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   ├── application.properties
│   ├── db-setup.sql
│   ├── static/css/style.css
│   └── templates/
│       ├── auth/login.html
│       ├── dashboard.html
│       ├── books/{list,detail,form}.html
│       ├── authors/{list,form}.html
│       ├── users/{list,form}.html
│       ├── issues/{issue-form,history}.html
│       ├── fragments/layout.html
│       ├── error.html
│       └── error/error.html
└── pom.xml
```

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |

---

## 🚀 Quick Start

### Step 1 — Create the MySQL database

```bash
mysql -u root -p
```

```sql
CREATE DATABASE library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;
```

### Step 2 — Configure database credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root        # ← your MySQL username
spring.datasource.password=root        # ← your MySQL password
```

### Step 3 — Build and run

```bash
# From the project root (where pom.xml is located):
mvn clean install
mvn spring-boot:run
```

Or run the JAR directly:

```bash
mvn clean package -DskipTests
java -jar target/lms-1.0.0.jar
```

### Step 4 — Open in browser

```
http://localhost:8080
```

---

## 🔑 Default Login Accounts

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | `admin`  | `admin123` |
| User  | `user1`  | `user123`  |

> Passwords are stored as BCrypt hashes. Created automatically on first startup by `DataInitializer`.

---

## 🌐 URL Map

| URL | Access | Description |
|-----|--------|-------------|
| `/login` | Public | Login page |
| `/dashboard` | Authenticated | Dashboard |
| `/books` | Authenticated | Book catalog (paginated, searchable) |
| `/books/{id}` | Authenticated | Book detail |
| `/authors` | Authenticated | Authors list |
| `/issues` | Authenticated | Issue history |
| `/issues/issue-form` | Authenticated | Borrow a book |
| `/issues/{id}/return` | Authenticated | Return a book |
| `/admin/books/new` | ADMIN | Add book |
| `/admin/books/{id}/edit` | ADMIN | Edit book |
| `/admin/books/{id}/delete` | ADMIN | Delete book |
| `/admin/authors/new` | ADMIN | Add author |
| `/admin/authors/{id}/edit` | ADMIN | Edit author |
| `/admin/users` | ADMIN | User list |
| `/admin/users/new` | ADMIN | Create user |
| `/admin/issues/{id}/return` | ADMIN | Force-return book |

---

## 🏗 Entity Relationships

```
Author (1) ──────── (*) Book
User   (*) ──────── (*) Role          [user_roles join table]
User   (1) ──────── (*) IssueRecord
Book   (1) ──────── (*) IssueRecord
```

---

## ✨ Key Features

- **Role-based security** — `ROLE_ADMIN` and `ROLE_USER` with URL-level restrictions
- **Book catalog** — paginated grid with keyword search across title + author
- **Issue/Return system** — availability tracking, duplicate issue prevention
- **Admin dashboard** — system stats (total books, users, active issues)
- **User dashboard** — personal borrowing history
- **Data seeding** — default roles and users created on startup
- **Global exception handling** — user-friendly error pages
- **Validation** — Bean Validation (`@NotBlank`, `@Size`, `@Pattern`, etc.) on all forms

---

## 🛠 Development Notes

### Changing the database password

Update `application.properties` — do not commit credentials to source control. For production, use environment variables:

```properties
spring.datasource.password=${DB_PASSWORD}
```

### Disabling auto-DDL (production)

Change in `application.properties`:

```properties
spring.jpa.hibernate.ddl-auto=validate   # or: none
```

Use Flyway or Liquibase for managed migrations in production.

### Running tests

```bash
mvn test
```

---

## 🐛 Troubleshooting

| Problem | Fix |
|---------|-----|
| `Communications link failure` | MySQL not running, or wrong host/port |
| `Access denied for user` | Wrong MySQL username/password in `application.properties` |
| `Unknown database 'library_db'` | Run the `CREATE DATABASE` SQL command first |
| Port 8080 in use | Add `server.port=8081` to `application.properties` |
| Thymeleaf template not found | Verify file is in `src/main/resources/templates/` |
