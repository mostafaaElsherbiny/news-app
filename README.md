# Vert.x CRUD Application

A RESTful API built with **Vert.x 4.5.10**, **Java 21 LTS**, and **PostgreSQL** for managing items with title and description.

## Features

- ✅ Java 21 LTS
- ✅ Vert.x 4.5.10 (latest)
- ✅ PostgreSQL database with reactive SQL client
- ✅ RESTful CRUD API
- ✅ JSON request/response
- ✅ CORS enabled
- ✅ Auto-table creation on startup
- ✅ Request validation with Bean Validation
- ✅ Modular architecture (handler, service, repository layers)
- ✅ Error handling and response utilities

## Prerequisites

- Java 21 or later
- Maven 3.8+
- PostgreSQL 12+ (running locally)

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── example/
│   │           ├── MainVerticle.java               # Main application verticle
│   │           ├── config/
│   │           │   └── DatabaseService.java        # Database configuration & connection
│   │           ├── dto/
│   │           │   ├── CreateItemRequest.java      # Create item request DTO
│   │           │   └── UpdateItemRequest.java      # Update item request DTO
│   │           ├── handler/
│   │           │   └── ItemHandler.java            # HTTP request handlers
│   │           ├── model/
│   │           │   └── Item.java                   # Item domain model
│   │           ├── repository/
│   │           │   ├── ItemRepository.java         # Repository interface
│   │           │   └── ItemRepositoryImpl.java     # PostgreSQL repository implementation
│   │           ├── router/
│   │           │   └── ApiRouter.java              # Router configuration with CORS
│   │           ├── service/
│   │           │   └── ApplicationService.java     # Business logic service layer
│   │           ├── util/
│   │           │   └── ResponseUtil.java           # HTTP response utilities
│   │           └── validation/
│   │               ├── BeanValidator.java          # Bean validation utility
│   │               ├── ItemValidator.java          # Item-specific validation
│   │               └── ValidationResult.java       # Validation result model
│   └── resources/
│       └── db/
│           └── schema.sql                          # Database schema
├── config.json                                      # Application configuration
└── pom.xml
```

## Database Setup

The application uses your existing PostgreSQL installation.

1. Ensure PostgreSQL is running on your Mac
2. Configure database connection in [config.json](config.json):
```json
{
  "db.host": "localhost",
  "db.port": 5432,
  "db.database": "your_database",
  "db.user": "your_username",
  "db.password": "your_password"
}
```
3. The application will automatically create the `items` table on startup

## Building the Application

```bash
make build
```

This creates a fat JAR: `target/vertx-crud-app-1.0.0-fat.jar`

### Available Make Commands

```bash
make help      # Show all available commands
make build     # Compile and package the application
make run       # Build and run the application
make dev       # Build and run in development mode
make clean     # Clean build artifacts
make rebuild   # Clean and rebuild
make test      # Run tests
make stop      # Stop the running application
make restart   # Restart the application
make status    # Check if application is running
make api-test  # Quick API endpoint test
```

## Running the Application

### Quick start:
```bash
make run
```

### Development mode (with verbose logging):
```bash
make dev
```

### Or run the JAR directly:
```bash
java -jar target/vertx-crud-app-1.0.0-fat.jar
```

The server will start on **http://localhost:8080**

## Technologies Used

- **Java 21 LTS** - Latest Long Term Support version
- **Vert.x 4.5.10** - Reactive toolkit for the JVM
- **Vert.x Web** - HTTP routing and request handling
- **Vert.x PostgreSQL Client** - Reactive PostgreSQL driver
- **PostgreSQL** - Relational database
- **Maven** - Build tool

## Environment Variables

You can also use environment variables instead of config.json:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_DATABASE=your_database
export DB_USER=your_username
export DB_PASSWORD=your_password
export HTTP_PORT=8080

java -jar target/vertx-crud-app-1.0.0-fat.jar
```

## Development

### Running in development mode:
```bash
make dev
```

### Testing the API:
```bash
make api-test
```

### Checking application status:
```bash
make status
```
### Application fails to start:
1. Check logs for detailed error messages
2. Ensure Java 21 is installed: `java -version`
3. Verify PostgreSQL is accessible

## License

MIT
