# Rewards Service Application

This is a Spring Boot-based application for calculating rewards points for customers based on their transactions. The application allows for both default reward calculation using stored customer and transaction data, as well as the ability to calculate rewards using custom input.

## Features

- **Reward Calculation**:
   - Customers earn rewards based on their spending.
   - 1 point for every dollar spent between $50 and $100.
   - 2 points for every dollar spent above $100.

- **REST APIs**:
   - **GET /api/rewards/calculateRewardWithDefaultData**: Calculates rewards for all customers in the database using default data.
   - **GET /api/rewards/{customerId}**: Retrieves the reward summary for a specific customer by their ID.
   - **POST /api/rewards/calculateReward**: Allows calculating rewards using custom input data (customers and transactions).

- **Exception Handling**:
   - Handles validation errors using `@Valid` and provides detailed error messages.
   - Custom exceptions (`ResourceNotFoundException`, `RewardServiceException`) for specific error cases like missing customers, missing transactions, etc.

## Technologies Used

- **Java 17**: Programming language.
- **Spring Boot 2.5+**: Framework for building the backend service.
- **Spring Data JPA**: For interacting with the database using repositories.
- **H2 Database**: In-memory database for storing customer and transaction data.
- **Lombok**: For reducing boilerplate code (e.g., getter/setter, constructors).
- **JUnit 5**: For unit and integration testing.

## Project Structure

- `src/main/java/com/example/rewards`: Contains all the Java code for the application.
   - `controller`: REST API endpoints (controllers).
   - `dto`: Data Transfer Objects used for request/response bodies.
   - `entity`: JPA entities representing the data models for the application.
   - `exceptions`: Custom exceptions and global exception handler.
   - `repository`: Spring Data JPA repositories for accessing the database.
   - `service`: Business logic for reward calculation and customer/transaction management.

- `src/test/java/com/example/rewards`: Contains unit and integration tests for the application.

## Requirements

- Java 17 or higher.
- Maven for dependency management.

## Setup and Installation

1. **Clone the repository**:

   ```bash
   git clone https://github.com/yourusername/rewards-service.git
   cd rewards-service
