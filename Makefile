# Makefile for Vert.x CRUD Application

# Variables
JAR_NAME = vertx-crud-app-1.0.0-fat.jar
TARGET_DIR = target
JAR_PATH = $(TARGET_DIR)/$(JAR_NAME)
MAIN_CLASS = com.example.MainVerticle

# Colors for output
GREEN := \033[0;32m
YELLOW := \033[0;33m
NC := \033[0m # No Color

.PHONY: help build run clean test stop restart package dev

# Default target
help:
	@echo "$(GREEN)Available commands:$(NC)"
	@echo "  make build    - Compile and package the application"
	@echo "  make run      - Build and run the application"
	@echo "  make dev      - Build and run in development mode (with logging)"
	@echo "  make stop     - Stop the running application"
	@echo "  make restart  - Stop and restart the application"
	@echo "  make clean    - Clean build artifacts"
	@echo "  make test     - Run tests"
	@echo "  make package  - Create the fat JAR only"
	@echo "  make rebuild  - Clean and build"

# Build the project
build:
	@echo "$(GREEN)Building the application...$(NC)"
	@mvn clean package -q
	@echo "$(GREEN)Build complete!$(NC)"

# Build without cleaning
package:
	@echo "$(GREEN)Packaging the application...$(NC)"
	@mvn package -q
	@echo "$(GREEN)Package complete!$(NC)"

# Run the application
run: build
	@echo "$(GREEN)Starting the application on port 8080...$(NC)"
	@java -jar $(JAR_PATH) -conf config.json

# Development mode with more verbose output
dev: build
	@echo "$(GREEN)Starting in development mode...$(NC)"
	@java -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.SLF4JLogDelegateFactory \
		-jar $(JAR_PATH) -conf config.json

# Stop the running application
stop:
	@echo "$(YELLOW)Stopping the application...$(NC)"
	@pkill -f "$(JAR_NAME)" || echo "No running instance found"
	@echo "$(GREEN)Application stopped$(NC)"

# Restart the application
restart: stop run

# Clean build artifacts
clean:
	@echo "$(YELLOW)Cleaning build artifacts...$(NC)"
	@mvn clean -q
	@echo "$(GREEN)Clean complete!$(NC)"

# Rebuild from scratch
rebuild: clean build

# Run tests
test:
	@echo "$(GREEN)Running tests...$(NC)"
	@mvn test
	@echo "$(GREEN)Tests complete!$(NC)"

# Quick test - curl requests to test the API
api-test:
	@echo "$(GREEN)Testing API endpoints...$(NC)"
	@echo "\n$(YELLOW)1. GET all items:$(NC)"
	@curl -s http://localhost:8080/api/items | jq '.' || curl -s http://localhost:8080/api/items
	@echo "\n$(YELLOW)2. POST create item:$(NC)"
	@curl -s -X POST http://localhost:8080/api/items \
		-H "Content-Type: application/json" \
		-d '{"title":"Test Item","description":"Test Description"}' | jq '.' || \
	curl -s -X POST http://localhost:8080/api/items \
		-H "Content-Type: application/json" \
		-d '{"title":"Test Item","description":"Test Description"}'

# Show application logs (if running in background)
logs:
	@echo "$(GREEN)Application logs:$(NC)"
	@tail -f logs/application.log 2>/dev/null || echo "No log file found"

# Check if application is running
status:
	@if pgrep -f "$(JAR_NAME)" > /dev/null; then \
		echo "$(GREEN)Application is running$(NC)"; \
		echo "PID: $$(pgrep -f '$(JAR_NAME)')"; \
	else \
		echo "$(YELLOW)Application is not running$(NC)"; \
	fi

# Install dependencies (Maven)
install:
	@echo "$(GREEN)Installing dependencies...$(NC)"
	@mvn install -DskipTests -q
	@echo "$(GREEN)Dependencies installed!$(NC)"
