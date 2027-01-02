# 🏋️ FitAI – AI Fitness Planner

**FitAI** is a web application designed to provide users with an **all-in-one fitness assistant powered by artificial intelligence**.

The application allows users to create personal fitness profiles, generate AI-powered workout plans, explore exercises, identify gym equipment using AI, and track their workout history.

FitAI is developed using **Java and Spring Boot**.
 
---

## 🚀 List of Features

### 1. User Authentication and Fitness Profile
User registration and login with the ability to manage **personal information and fitness preferences**, including experience level, activity level, and weekly training frequency.

### 2. AI Workout Planner
Generates **personalized workout plans** based on the user's fitness profile and preferences.

Each workout plan contains scheduled workouts with recommended exercises, sets, and repetitions.

### 3. Exercise Explorer
Browse exercises and view relevant information, including:
- Exercise names and descriptions
- Targeted muscle groups
- Required gym equipment

### 4. AI Gym Equipment Scanner
Allows users to upload a **photo of gym equipment** and receive AI-generated information about:
- Equipment identification and purpose
- Targeted muscle groups
- Basic usage instructions
- Related exercises from the Exercise Explorer

### 5. Workout Tracking and History
Allows users to record completed workouts and review their training history, including workout dates, duration, and personal notes.

### 6. Responsive User Interface
Optimized for **desktop computers, tablets, and mobile browsers**.
 
---

## 🛠️ Technology Stack

- **Programming Language:** Java
- **Backend Framework:** Spring Boot
- **Web Development:** Java Web Programming, Thymeleaf, HTML, JavaScript
- **API Communication:** REST API
- **Security:** Spring Security (session-based authentication, BCrypt password hashing, role-based access)
- **Core Concepts:** Object-Oriented Programming, Java I/O, Collections, Interfaces and Exception Handling
- **Database:** PostgreSQL 17, Flyway database migration
- **Deployment:** Docker, Docker Compose

---

## ▶️ Running the Application

Open **http://localhost:8080/** after starting.

### With Docker
Requires Docker Desktop to be running.

```
docker compose up -d --build (for starting everything)
docker compose up -d db (for starting only the database)
```

Stop with `Ctrl+C`, then `docker compose down`.

### Without Docker
Requires JDK 21 and a running PostgreSQL database. The easiest way is to start only the database with Docker:

```
docker compose up -d db
```

By default the application connects to `localhost:5433` (database, username and password: `fitai`). To use a different database, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`.

Then start the application:

```
./mvnw spring-boot:run
```
(Windows PowerShell: `.\mvnw spring-boot:run`)
 