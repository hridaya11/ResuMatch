# ResuMatch - AI Resume Scoring & Job Matcher Backend

## Overview
ResuMatch is a Spring Boot backend application that provides AI-powered resume scoring and job matching capabilities. The system allows users to upload resumes, submit job descriptions, and get AI-generated scores and suggestions for improvement.

## Features
- User management with registration and profile retrieval
- Resume upload and PDF parsing using Apache PDFBox
- Job description submission and management
- AI-powered resume scoring using external APIs (Gemini/OpenAI)
- Resume rewrite suggestions based on job descriptions
- RESTful API endpoints for all operations
- MySQL database integration with JPA

## Tech Stack
- **Framework**: Spring Boot 3.2.0
- **Database**: MySQL with JPA/Hibernate
- **PDF Processing**: Apache PDFBox
- **AI Integration**: Gemini API (configurable)
- **Build Tool**: Maven
- **Java Version**: 17

## Database Schema
The application uses 5 main entities:
- `users` - User profiles and authentication
- `resumes` - Uploaded resume files and parsed content
- `job_descriptions` - Job postings submitted by users
- `resume_scores` - AI-generated scores and suggestions
- `rewrite_suggestions` - AI-generated resume improvements

## API Endpoints

### User Management
- `POST /api/users` - Create new user
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/email/{email}` - Get user by email

### Resume Management
- `POST /api/resumes/upload` - Upload resume PDF
- `GET /api/resumes/{id}` - Get resume details
- `GET /api/resumes/user/{userId}` - Get all resumes for user

### Job Descriptions
- `POST /api/jobdescriptions` - Submit job description
- `GET /api/jobdescriptions/{id}` - Get job description
- `GET /api/jobdescriptions/user/{userId}` - Get all job descriptions for user

### Scoring & Analysis
- `POST /api/score` - Score resume against job description
- `GET /api/score/resume/{resumeId}` - Get all scores for resume
- `GET /api/score/{id}` - Get specific score

### Rewrite Suggestions
- `POST /api/suggest-rewrite` - Get rewrite suggestions
- `GET /api/suggest-rewrite/resume/{resumeId}` - Get all suggestions for resume

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IntelliJ IDEA (recommended)

### Database Setup
1. Create MySQL database:
```sql
CREATE DATABASE resumematcher;
```

2. Update `application.properties` with your database credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/resumematcher
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### AI API Configuration
1. Get API key from your AI provider (Gemini/OpenAI)
2. Update `application.properties`:
```properties
ai.api.key=your_api_key_here
ai.api.url=your_api_endpoint
```

### Running the Application
1. Clone the repository
2. Navigate to project directory
3. Run with Maven:
```bash
mvn spring-boot:run
```

Or build and run JAR:
```bash
mvn clean package
java -jar target/resumatch-backend-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## Configuration Profiles
- `dev` - Development profile with debug logging
- `prod` - Production profile with optimized settings

Set active profile:
```bash
java -jar app.jar --spring.profiles.active=prod
```

## File Upload
- Supported format: PDF only
- Maximum file size: 200MB
- Upload directory: `uploads/` (configurable)

## Error Handling
The application includes comprehensive error handling for:
- Resource not found
- Validation errors
- File processing errors
- AI API failures
- Database constraints

## Security Considerations
- File type validation for uploads
- File size limits
- Input validation on all endpoints
- CORS configuration for frontend integration

## Development
- Uses ModelMapper for DTO conversions
- Lombok for reducing boilerplate code
- Comprehensive logging with SLF4J
- Modular service architecture
- Repository pattern for data access

## Testing
Run tests with:
```bash
mvn test
```

## Deployment
The application can be deployed to any Java-compatible platform:
- Spring Boot embedded server
- Traditional servlet containers
- Cloud platforms (AWS, Azure, GCP)
- Docker containers

## Contributing
1. Fork the repository
2. Create feature branch
3. Make changes with tests
4. Submit pull request

## License
This project is licensed under the MIT License.