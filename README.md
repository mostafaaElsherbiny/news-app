# First CRUD - Vert.x Application

A simple CRUD (Create, Read, Update, Delete) REST API built with Vert.x.

## Prerequisites

- Java 11 or higher
- Maven

## Running the Application

1. Build the project:
```bash
mvn clean package
```

2. Run the application:
```bash
java -jar target/first-crud-1.0.0.jar
```

The server will start on `http://localhost:8080`

## API Endpoints

### Create Item
```bash
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -d '{"name": "Sample Item", "description": "This is a sample item"}'
```

### Get All Items
```bash
curl http://localhost:8080/items
```

### Get Item by ID
```bash
curl http://localhost:8080/items/{id}
```

### Update Item
```bash
curl -X PUT http://localhost:8080/items/{id} \
  -H "Content-Type: application/json" \
  -d '{"name": "Updated Item", "description": "Updated description"}'
```

### Delete Item
```bash
curl -X DELETE http://localhost:8080/items/{id}
```

## Project Structure

- `MainVerticle.java` - Main application class with HTTP server and CRUD endpoints
- `pom.xml` - Maven configuration with Vert.x dependencies
