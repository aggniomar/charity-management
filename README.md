# Charity Management Platform

A web platform that connects donors with charitable organizations. Organizations publish fundraising campaigns, donors browse and support them, and administrators validate organizations and moderate content. Built as the JEE module project for the Software Engineering program at EMSI (academic year 2025/2026).

**Team:** Omar Aggni, Oussama Bakhti

## Features

### Donor
- Register and log in
- Browse campaigns and search them by title or category
- Donate to a campaign and follow its progress
- Personal dashboard and donation history ("My Donations")

### Organization
- Register as an organization (account pending admin approval)
- Create campaigns with title, description, category, target amount, deadline and image
- Edit and delete its own campaigns
- Dashboard listing its campaigns and the amounts raised

### Administrator
- Dashboard with platform statistics (users, organizations, pending requests, campaigns)
- Approve or reject organization requests
- Edit and delete users and organizations
- Delete campaigns (related donations are removed with them)

## Tech Stack

- Java 17
- Spring Boot 3.5 (Spring MVC, Spring Security, Spring Data JPA / Hibernate, Validation)
- Thymeleaf + Thymeleaf Spring Security extras
- Bootstrap 5
- PostgreSQL (default profile), H2 in-memory database (`dev` profile)
- Maven (wrapper included)

## Project Structure

```
charity-management/
├── docs/
│   ├── Charity_Management_Platform_Report.pdf   # project report
│   └── screenshots/
├── src/main/java/com/charityapp/charity_management/
│   ├── config/        # security configuration, static resources, admin account seeding
│   ├── controller/    # MVC controllers (home, auth, campaigns, donations, organizations, admin)
│   ├── entity/        # JPA entities: User, Organization, Campaign, Donation, Role
│   ├── repository/    # Spring Data JPA repositories
│   ├── security/      # UserDetailsService implementation
│   └── service/       # business services
├── src/main/resources/
│   ├── templates/     # Thymeleaf views
│   ├── static/        # static assets
│   ├── application.properties       # default configuration (PostgreSQL)
│   └── application-dev.properties   # dev profile (H2 in-memory)
├── pom.xml
└── mvnw / mvnw.cmd
```

## Getting Started

### Prerequisites
- JDK 17
- PostgreSQL 14+ (only for the default profile)

### Quick start (no database setup)

The `dev` profile uses an in-memory H2 database, recreated on every start:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows use `mvnw.cmd` instead of `./mvnw`. Then open http://localhost:8080.

### Run with PostgreSQL

1. Create the database:
   ```sql
   CREATE DATABASE charity_db;
   ```
2. Provide the connection settings through environment variables (defaults shown):

   | Variable         | Default                                        |
   |------------------|------------------------------------------------|
   | `DB_URL`         | `jdbc:postgresql://localhost:5432/charity_db`  |
   | `DB_USERNAME`    | `postgres`                                     |
   | `DB_PASSWORD`    | `postgres`                                     |
   | `ADMIN_EMAIL`    | `admin@test.com`                               |
   | `ADMIN_PASSWORD` | `admin123`                                     |
   | `PORT`           | `8080`                                         |

3. Start the application:
   ```bash
   DB_PASSWORD=your_password ./mvnw spring-boot:run
   ```

The schema is created and updated automatically by Hibernate. Uploaded campaign images are stored in the `uploads/` folder of the working directory.

### Default admin account

An administrator account is created at startup if it does not exist:

- Email: `admin@test.com`
- Password: `admin123`

Change these values with `ADMIN_EMAIL` / `ADMIN_PASSWORD` for any non-demo deployment.

### Tests

```bash
./mvnw test
```

## Documentation

The full project report (analysis, design, UML diagrams and screenshots) is available in [docs/Charity_Management_Platform_Report.pdf](docs/Charity_Management_Platform_Report.pdf).
