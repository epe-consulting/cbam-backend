# CBAM Backend API

Spring Boot backend for CBAM Compliance Application.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+

## Setup

1. **Install dependencies:**
   ```bash
   mvn clean install
   ```

2. **Configure database:**
   - Update `src/main/resources/application.properties` with your MySQL credentials
   - Create database: `cbam_db` (or update the connection string)

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

   Or use your IDE to run `CbamBackendApplication.java`

## API Endpoints

The API will be available at: `http://localhost:8080/`

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/cbam/backend/
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── service/        # Business logic
│   │   │   ├── repository/    # Data access layer
│   │   │   ├── model/          # Entity models
│   │   │   ├── dto/            # Data transfer objects
│   │   │   ├── config/         # Configuration classes
│   │   │   └── security/       # Security configuration
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```

## Development

- The application uses Spring Boot DevTools for hot reloading
- API documentation will be available (can add Swagger/OpenAPI later)
- CORS is configured for `http://localhost:5173` (React frontend)

To run Frontend: ./run-frontend.bat - FOR windows
                 ./run-frontend.sh - FOR mac

To run Backend: ./run-backend.bat - FOR windows
                ./run-backend.sh - FOR mac

application.properties is missing in backend/src/main/rescources - Download it from shared GoogleDrive and insert it
