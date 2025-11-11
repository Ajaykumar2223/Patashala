# Patashala - E-Learning Management System Prototype

A minimal Spring Boot prototype demonstrating core e-learning flows: user authentication, course management, material uploads, and quiz functionality.

## Technology Stack

- **Java 17**
- **Spring Boot 3.5.7**
- **Spring Web** (MVC)
- **Spring JDBC** (JdbcTemplate - no JPA)
- **Thymeleaf** (server-side templates)
- **MySQL** (database)
- **Spring Security Crypto** (BCrypt password hashing)
- **Spring Session JDBC** (session management)

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 5.7+ or 8.0+
- (Optional) IDE like IntelliJ IDEA or Eclipse

## Setup Instructions

### 1. Create MySQL Database

Run the SQL script to create the database:

```bash
mysql -u root -p < sql/create_mysql_dev.sql
```

Or manually:

```sql
CREATE DATABASE IF NOT EXISTS `patashala` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Configure Database Connection

Edit `src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/patashala?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or from your IDE:
- Run `PatashalaApplication.java` as a Java application

The application will start on **http://localhost:8081**

### 4. Access the Application

- Home: http://localhost:8081/
- Login: http://localhost:8081/login
- Register: http://localhost:8081/register
- Courses: http://localhost:8081/courses

## Default Sample Data

The `schema.sql` file includes sample data:
- **Admin user**: username `admin`, password `password` (bcrypt hashed)
- **Sample course**: "Intro to Prototype"
- **Sample quiz**: "Sample Quiz: Basic Concepts" with 3 questions

## Features

### User Authentication
- User registration with BCrypt password hashing
- Login/logout with session management
- Simple role-based system (STUDENT/ADMIN)

### Course Management
- Create, view, list, and delete courses
- Course details page showing materials and quizzes

### Material Management
- Upload course materials (files stored in `uploads/` directory)
- Download materials
- File metadata stored in database

### Quiz System
- Create quizzes with multiple questions
- Take quizzes (answer questions)
- View quiz results with score and answer review
- Quiz attempts stored in database

## API Endpoints (for reference)

### Web UI Endpoints
- `GET /` - Home page
- `GET /login` - Login form
- `POST /login` - Login submission
- `GET /register` - Registration form
- `POST /register` - Registration submission
- `GET /logout` - Logout

- `GET /courses` - List all courses
- `GET /courses/create` - Create course form
- `POST /courses/create` - Create course
- `GET /courses/view/{id}` - View course details
- `POST /courses/delete/{id}` - Delete course

- `GET /materials/upload?courseId={id}` - Upload material form
- `POST /materials/upload` - Upload material (multipart)
- `GET /materials/download/{id}` - Download material
- `POST /materials/delete/{id}` - Delete material

- `GET /quizzes/create?courseId={id}` - Create quiz form
- `POST /quizzes/create` - Create quiz
- `GET /quizzes/take/{id}` - Take quiz
- `POST /quizzes/submit/{id}` - Submit quiz answers
- `GET /quizzes/result/{attemptId}` - View quiz result

## Sample cURL Commands

### Register a User
```bash
curl -X POST http://localhost:8081/register \
  -d "username=student1&password=test123&fullName=Test Student"
```

### Create a Course (requires session cookie)
```bash
# First login to get session, then:
curl -X POST http://localhost:8081/courses/create \
  -b cookies.txt \
  -d "title=Java Basics&description=Introduction to Java programming"
```

### Upload Material (multipart)
```bash
curl -X POST http://localhost:8081/materials/upload \
  -b cookies.txt \
  -F "file=@document.pdf" \
  -F "courseId=1"
```

### Take a Quiz (submit answers)
```bash
curl -X POST http://localhost:8081/quizzes/submit/1 \
  -b cookies.txt \
  -d "answers=Demo&answers=MySQL&answers=Spring Boot"
```

## Database Schema

The application uses the following main tables:
- `users` - User accounts
- `courses` - Course information
- `course_materials` - File metadata
- `quizzes` - Quiz definitions
- `quiz_questions` - Quiz questions
- `quiz_attempts` - Student quiz attempts

See `src/main/resources/schema.sql` for full schema definition.

## File Storage

Uploaded files are stored in the `uploads/` directory (created automatically at startup). File metadata (filename, path, course_id, uploaded_by) is stored in the `course_materials` table.

## Testing

Run tests with:

```bash
mvn test
```

The test suite includes:
- `CourseControllerTest` - Integration test for course endpoints
- `CourseRepositoryTest` - Repository layer test

## Development Notes

- **Thymeleaf cache is disabled** for development (`spring.thymeleaf.cache=false`)
- **SQL logging is enabled** (`logging.level.org.springframework.jdbc.core=DEBUG`)
- **Schema auto-initialization** is enabled (`spring.sql.init.mode=always`)

## Using H2 Database (Alternative)

For quick testing without MySQL, uncomment the H2 configuration in `application.properties`:

```properties
# spring.datasource.url=jdbc:h2:mem:patashala;DB_CLOSE_DELAY=-1;MODE=MYSQL
# spring.datasource.driver-class-name=org.h2.Driver
```

Note: You'll need to add H2 dependency to `pom.xml` if not already present.

## Project Structure

```
src/main/java/com/example/Patashala/
├── config/
│   └── SecurityConfig.java          # BCrypt password encoder
├── controller/
│   ├── AuthController.java          # Authentication endpoints
│   ├── CourseController.java        # Course CRUD
│   ├── HomeController.java          # Home page
│   ├── MaterialController.java      # File upload/download
│   └── QuizController.java          # Quiz creation and attempts
├── model/
│   ├── User.java
│   ├── Course.java
│   ├── Material.java
│   ├── Quiz.java
│   ├── Question.java
│   └── Attempt.java
├── repository/
│   ├── UserRepository.java
│   ├── CourseRepository.java
│   ├── MaterialRepository.java
│   ├── QuizRepository.java
│   ├── QuestionRepository.java
│   └── AttemptRepository.java
└── service/
    └── AuthService.java             # Authentication logic
```

## Limitations (Prototype)

This is a **starter-level prototype** and does NOT include:
- Production-grade security (OAuth, JWT)
- Complex permission systems
- File storage services (S3, etc.)
- Advanced quiz features (timed quizzes, multiple attempts)
- Email notifications
- User profile management
- Course enrollment system
- Payment integration

## License

Demo project for Spring Boot - educational purposes.

