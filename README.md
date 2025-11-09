# HotelGenie Backend 🏨✨

**HotelGenie** is a modern, AI-powered hotel booking platform designed to provide a seamless and intelligent user experience. This project demonstrates a full-stack application built with a focus on performance, scalability, and code quality.

[![Scroll of Destiny](https://img.shields.io/badge/Scroll_of-Destiny-purple?style=flat)](https://github.com/anandadhikari)

## Features

*   **Authentication & Authorization**: Secure API access using JWT, Spring Security, and Redis for token whitelisting. Supports client and admin roles.
*   **Account Management**: Authenticated users (clients/admins) can view, update, and delete their own account details, including payment information.
*   **User Management (Admin)**: Admins can manage all client accounts (create, view, update, delete).
*   **Room Management**: Manage different room types, availability, pricing, and amenities. Public endpoint for searching available rooms.
*   **Booking Management**: Create, update, cancel, and view bookings for both clients (their own bookings) and admins (all bookings).
*   **Occupancy Management (Admin)**: Admins can manage detailed occupancy records for bookings.
*   **AI-Powered Recommendations**: Integration with AI models (OpenAI, Ollama) for personalized room recommendations based on user preferences and availability.
*   **Payment Processing**: Secure payment handling via Stripe for booking transactions, including webhook processing for payment status updates.
*   **API Documentation**: Self-documenting APIs using Springdoc OpenAPI (Swagger UI).
*   **Resilience**: Circuit Breaker pattern implemented with Resilience4j for external service calls.

## Technologies Used

*   **Java 17+**: The core programming language.
*   **Spring Boot 3.2.0**: Framework for building robust, production-ready applications.
    *   **Spring Boot Starter Data JPA**: For database interaction and ORM.
    *   **Spring Boot Starter Security**: For authentication and authorization (JWT).
    *   **Spring Boot Starter Web**: For building RESTful APIs.
    *   **Spring Boot Starter Validation**: For request payload validation.
    *   **Spring Boot Starter Data Redis**: For caching and JWT token whitelisting.
*   **Maven**: Dependency management and build automation.
*   **PostgreSQL**: Relational database for production environments.
*   **Lombok 1.18.30**: To reduce boilerplate code.
*   **JJWT 0.11.5**: JSON Web Token implementation.
*   **Springdoc OpenAPI UI 2.2.0**: For API documentation (Swagger UI).
*   **Spring AI 0.8.0**: For AI model integration (OpenAI, Ollama).
*   **Stripe Java SDK 21.2.0**: For payment processing.
*   **Resilience4j 2.1.0**: For fault tolerance and resilience patterns.
*   **MapStruct 1.5.5.Final**: For simplified object mapping.
*   **JUnit 5 & Mockito**: For unit and integration testing.
*   **H2 Database**: In-memory database for development and testing.

## Getting Started

These instructions will get you a copy of the project up and running on your local machine for development and testing purposes.

### Prerequisites

Before you begin, ensure you have the following installed:

*   **Java Development Kit (JDK) 17 or higher**
*   **Maven 3.6.0 or higher**
*   **Git**
*   **Docker** (recommended for database and Redis setup)

### Installation

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/your-username/hotel-genie.git
    cd hotel-genie
    ```

2.  **Set up Environment Variables:**
    Create a `.env` file in the root of the project based on `.env.example` and fill in your configurations (database, JWT secret, Stripe keys, AI API keys).

3.  **Build the project:**
    ```bash
    mvn clean install
    ```

### Running the Application

#### Using Docker Compose (Recommended for Development)

This will start PostgreSQL, Redis, and the Spring Boot application.

```bash
docker-compose up --build
```

#### Running Directly with Maven

Ensure you have a PostgreSQL database and Redis instance running and configured via your `.env` file or `application.properties`.

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080` by default.

## API Endpoints

The API documentation (Swagger UI) can be accessed at `http://localhost:8080/swagger-ui.html` or `http://localhost:8080/swagger-ui/`.

---

### 1. Authentication API (`/api/auth`)

*   `POST /api/auth/client/register`: Register a new client.
*   `POST /api/auth/admin/register`: Register a new admin.
*   `POST /api/auth/login`: Authenticate a user (client or admin) and return JWT token and role.
*   `POST /api/auth/validate-token`: Validate the provided JWT token.
*   `POST /api/auth/logout`: Invalidate the current user's authentication token.
*   `PATCH /api/auth/{email}/password`: Update a client's password.

### 2. Account Management API (`/api/account`)

*   `GET /api/account`: Get authenticated user's account details. (Roles: CLIENT, ADMIN)
*   `PUT /api/account`: Update authenticated user's account details. (Roles: CLIENT, ADMIN)
*   `PUT /api/account/payment`: Update authenticated user's payment details. (Roles: CLIENT, ADMIN)
*   `DELETE /api/account`: Delete authenticated user's account. (Roles: CLIENT, ADMIN)

### 3. User Management API (`/api/users`) - Admin Only

*   `GET /api/users`: Get all clients. (Role: ADMIN)
*   `GET /api/users/{email}`: Get client by email. (Role: ADMIN)
*   `POST /api/users`: Create a new client. (Role: ADMIN)
*   `PUT /api/users/{email}/{phone}`: Update client phone number. (Role: ADMIN)
*   `PUT /api/users/{email}`: Update a client. (Role: ADMIN)
*   `DELETE /api/users/{email}`: Delete a client. (Role: ADMIN)

### 4. Room Management API (`/api/rooms`)

*   `GET /api/rooms/available-rooms`: Get available rooms based on criteria. (Public Access)
*   `GET /api/rooms`: Get all rooms. (Role: ADMIN)
*   `GET /api/rooms/{roomnr}`: Get room by room number. (Role: ADMIN)
*   `POST /api/rooms`: Create a new room. (Role: ADMIN)
*   `PUT /api/rooms/{roomnr}`: Update a room. (Role: ADMIN)
*   `DELETE /api/rooms/{roomnr}`: Delete a room. (Role: ADMIN)

### 5. Booking Management API (`/api/bookings`)

*   `GET /api/bookings/all`: Get all bookings. (Role: ADMIN)
*   `GET /api/bookings/{startDate}/{roomNr}`: Get booking by start date and room number. (Role: ADMIN)
*   `GET /api/bookings`: Get bookings for the authenticated client. (Role: CLIENT)
*   `POST /api/bookings`: Create a new booking. (Role: CLIENT)
*   `POST /api/bookings/admin`: Create a new booking. (Role: ADMIN)
*   `PUT /api/bookings/admin`: Update a booking. (Role: ADMIN)
*   `DELETE /api/bookings/admin/{startDate}/{roomNr}`: Delete a booking. (Role: ADMIN)
*   `DELETE /api/bookings/{startDate}/{roomNr}`: Delete a booking. (Role: CLIENT)

### 6. Occupancy Management API (`/api/occupies`) - Admin Only

*   `GET /api/occupies`: Get all occupancy records. (Role: ADMIN)
*   `GET /api/occupies/{clientEmail}/{startDate}/{roomNr}`: Get an occupancy record by ID. (Role: ADMIN)
*   `POST /api/occupies`: Create a new occupancy record. (Role: ADMIN)
*   `DELETE /api/occupies/{clientEmail}/{startDate}/{roomNr}`: Delete an occupancy record. (Role: ADMIN)

### 7. Payment Processing API (`/api/stripe`)

*   `GET /api/stripe/get-session`: Get Stripe checkout session details. (Public Access)

### 8. AI Recommendation API (`/api/recommendations`)

*   `GET /api/recommendations`: Recommend a room based on availability and preferences. (Public Access)

### 9. Stripe Webhook (`/api/webhook`)

*   `POST /api/webhook/stripe`: Handle Stripe webhook events for payment status updates. (Public Access - Stripe callback)

---

## Configuration

The application uses environment variables for sensitive information and external service configurations. Create a `.env` file in the root of your project or set these variables in your deployment environment.

### Full `.env` Sample

```ini
# Database Configuration
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/hotelgenie_db
SPRING_DATASOURCE_USERNAME=your_db_user
SPRING_DATASOURCE_PASSWORD=your_db_password

# Redis Configuration
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379

# JWT Secret (for Authentication)
JWT_SECRET=your_super_secret_jwt_key_that_is_at_least_32_characters_long
SECURITY_JWT_SECRET_KEY=your_super_secret_jwt_key_that_is_at_least_32_characters_long
SECURITY_JWT_EXPIRATION_TIME=86400000 # 24 hours in milliseconds

# AI Integration Configuration
APP_AI_PROVIDER=openai # or ollama
APP_AI_FALLBACK_ENABLED=true # Enable/disable fallback to other AI providers if default fails

# OpenAI
SPRING_AI_OPENAI_API_KEY=sk-your_openai_api_key
SPRING_AI_OPENAI_CHAT_MODEL=gpt-4o # or gpt-3.5-turbo, etc.
APP_AI_OPENAI_ENABLED=true # Enable/disable OpenAI provider

# Google Gemini (Not explicitly configured in pom.xml, but often an alternative)
# GEMINI_API_KEY=your_gemini_api_key
# GEMINI_MODEL=gemini-pro # or gemini-1.5-flash, etc.

# Ollama
SPRING_AI_OLLAMA_BASE_URL=http://localhost:11434/api # Default Ollama API URL
SPRING_AI_OLLAMA_CHAT_MODEL=llama2 # or mistral, phi3, etc.
APP_AI_OLLAMA_ENABLED=false # Enable/disable Ollama provider

# Stripe Payment Gateway Configuration
STRIPE_SECRET_KEY=sk_test_your_stripe_secret_key
STRIPE_PUBLISHABLE_KEY=pk_test_your_stripe_publishable_key
STRIPE_WEBHOOK_SECRET=whsec_your_stripe_webhook_secret # Optional, for webhook verification
```

### Database Configuration

By default, the application uses an in-memory H2 database for development. You can configure a different database (e.g., PostgreSQL, MySQL) by modifying the `src/main/resources/application.properties` or `application.yml` file, or by setting the `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` environment variables.

**Example for PostgreSQL (via environment variables):**

```properties
# These properties will be overridden by environment variables if set
# spring.datasource.url=jdbc:h2:mem:testdb
# spring.datasource.username=sa
# spring.datasource.password=
```

### AI Integration

Hotel Genie can integrate with various AI models to provide intelligent features. Configure the desired AI service using the environment variables listed in the `.env` sample above.

*   **OpenAI**: Set `SPRING_AI_OPENAI_API_KEY` and `SPRING_AI_OPENAI_CHAT_MODEL`.
*   **Ollama**: Set `SPRING_AI_OLLAMA_BASE_URL` (if different from default) and `SPRING_AI_OLLAMA_CHAT_MODEL`. Ensure your Ollama server is running and accessible.

The `APP_AI_PROVIDER` variable determines the default AI service to use, and `APP_AI_FALLBACK_ENABLED` allows the system to try other available providers if the default fails.

### Payment Gateway (Stripe)

Stripe is used for secure payment processing within the application. To enable Stripe payments, configure the following environment variables:

*   `STRIPE_SECRET_KEY`: Your secret API key from your Stripe Dashboard.
*   `STRIPE_PUBLISHABLE_KEY`: Your publishable API key (used by the frontend, but good to have here for reference or server-side rendering).
*   `STRIPE_WEBHOOK_SECRET`: (Optional but recommended) Used to verify the authenticity of webhook events sent from Stripe to your application.

You can obtain these keys from your [Stripe Dashboard](https://dashboard.stripe.com/apikeys).

## 📄 Cursed Developer Contract

Sealed with the Forbidden Open Source Technique.
[The Scroll of Destiny](https://github.com/anandadhikari)
contains what the elders forbade.
