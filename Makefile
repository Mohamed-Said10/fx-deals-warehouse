.PHONY: help build run stop clean test logs restart shell db-shell import-sample

# Variables
COMPOSE=docker-compose
MVN=./mvnw
APP_NAME=fx-deals-warehouse

# Default target
help: ## Show this help message
	@echo "FX Deals Data Warehouse - Available Commands:"
	@echo ""
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-20s\033[0m %s\n", $$1, $$2}'

build: ## Build the application and Docker images
	@echo "Building application..."
	$(COMPOSE) build --no-cache

run: ## Build and start the application
	@echo "Starting FX Deals Data Warehouse..."
	$(COMPOSE) up --build -d
	@echo ""
	@echo "✅ Application is starting..."
	@echo "📊 Application URL: http://localhost:8080"
	@echo "🗄️  PostgreSQL: localhost:5432"
	@echo ""
	@echo "Waiting for services to be healthy..."
	@sleep 10
	@$(COMPOSE) ps
	@echo ""
	@echo "Run 'make logs' to view application logs"
	@echo "Run 'make import-sample' to import sample data"

stop: ## Stop the application
	@echo "Stopping application..."
	$(COMPOSE) down

clean: ## Stop application and remove volumes
	@echo "Cleaning up..."
	$(COMPOSE) down -v
	@rm -rf target/
	@echo "✅ Cleanup complete"

restart: stop run ## Restart the application

logs: ## View application logs
	$(COMPOSE) logs -f fx-deals-app

logs-all: ## View all service logs
	$(COMPOSE) logs -f

logs-db: ## View PostgreSQL logs
	$(COMPOSE) logs -f postgres

ps: ## Show running containers
	$(COMPOSE) ps

shell: ## Open a shell in the application container
	$(COMPOSE) exec fx-deals-app sh

db-shell: ## Open PostgreSQL shell
	$(COMPOSE) exec postgres psql -U postgres -d fxdeals

test: ## Run unit tests locally
	@echo "Running tests..."
	mvn test

test-with-coverage: ## Run tests with coverage report
	@echo "Running tests with coverage..."
	mvn clean test jacoco:report
	@echo "Coverage report generated at: target/site/jacoco/index.html"

package: ## Package the application
	@echo "Packaging application..."
	mvn clean package -DskipTests

install: ## Install Maven wrapper (if needed)
	@echo "Installing Maven wrapper..."
	mvn -N io.takari:maven:wrapper

import-sample: ## Import sample deals data
	@echo "Importing sample deals..."
	@sleep 2
	@curl -X POST http://localhost:8080/api/deals/import \
		-H "Content-Type: application/json" \
		-d @sample-data/sample-deals.json | jq '.'
	@echo ""
	@echo "✅ Sample data imported"

view-deals: ## View all deals in the database
	@echo "Fetching all deals..."
	@curl -s http://localhost:8080/api/deals | jq '.'

health: ## Check application health
	@curl -s http://localhost:8080/actuator/health | jq '.'

status: ps ## Show application status

dev-run: ## Run application locally (requires PostgreSQL)
	@echo "Running application in development mode..."
	mvn spring-boot:run

dev-db: ## Start only PostgreSQL for local development
	$(COMPOSE) up -d postgres
	@echo "PostgreSQL is running on localhost:5432"
	@echo "Connection: jdbc:postgresql://localhost:5432/fxdeals"
	@echo "Username: postgres"
	@echo "Password: postgres"

format: ## Format code (requires spotless plugin)
	mvn spotless:apply

validate: ## Validate project configuration
	mvn validate

verify: ## Run verification checks
	mvn verify

docker-prune: ## Clean up Docker resources
	@echo "Cleaning up Docker resources..."
	docker system prune -f
	@echo "✅ Docker cleanup complete"

quick-test: ## Quick test with sample import
	@echo "Starting quick test..."
	@make run
	@echo "Waiting for application to be ready..."
	@sleep 15
	@echo ""
	@echo "Testing health endpoint..."
	@make health
	@echo ""
	@echo "Importing sample data..."
	@make import-sample
	@echo ""
	@echo "Viewing imported deals..."
	@make view-deals
	@echo ""
	@echo "✅ Quick test complete"

full-test: clean test run import-sample view-deals ## Run full test cycle

ci: test package ## Run CI pipeline (test and package)

# Documentation
docs: ## Generate documentation
	@echo "Generating documentation..."
	@echo "README.md is the main documentation"
	@echo "API Documentation available at: http://localhost:8080/actuator"

# Default target when just running 'make'
.DEFAULT_GOAL := help
