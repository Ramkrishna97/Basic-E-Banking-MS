# Basic E-Banking MS

This project is a basic e-banking microservice implemented using Spring Boot.

## Features
- Customer management (CRUD)
- Credit and Debit services
- H2 in-memory database for testing
- Swagger API documentation

## Getting Started

1. **Clone the repository:**
   `git clone <repository-url>`
2. **Navigate to the project directory:**
   `cd basic-e-banking-ms`
3. **Build and run:**
   `./gradlew bootRun` (or `gradlew.bat bootRun` on Windows)

## Configuration
The application uses `src/main/resources/application.properties` for configuration, including H2 database settings and Swagger enablement.

## Structure
- `src/main/java/com/example/basic_e_banking_ms/`: Main application logic (Controllers, Services, Entities, Repositories).
- `src/main/resources/`: Configuration files (`application.properties`) and static resources.
- `build.gradle`: Gradle build configuration.

## Dependencies
The project uses Spring Boot, H2 Database, and Springdoc for API documentation.

---
*Last updated: December 4, 2026*
