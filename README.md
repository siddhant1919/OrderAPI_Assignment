# Order Management System

A Spring Boot application for managing orders with JWT authentication, RESTful APIs, and Apache Camel-based file processing integration.

## 📋 Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Setup Instructions](#setup-instructions)
- [Running the Application](#running-the-application)
- [API Usage Examples](#api-usage-examples)
- [Camel Routes Explanation](#camel-routes-explanation)
- [Project Structure](#project-structure)
- [Technologies Used](#technologies-used)

## ✨ Features

- **JWT Authentication**: Secure API endpoints with JWT token-based authentication
- **Order Management**: Create, retrieve, and list orders with full validation
- **File Processing**: Apache Camel integration for automated file-to-queue processing
- **Message Queue**: ActiveMQ integration for asynchronous order processing
- **Data Validation**: Input validation with comprehensive error handling
- **RESTful API**: Clean and intuitive REST endpoints

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17+**: [Download Java](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.6+**: [Download Maven](https://maven.apache.org/download.cgi)
- **ActiveMQ**: [Download ActiveMQ](https://activemq.apache.org/activemq-downloads) or use Docker
- **Git**: [Download Git](https://git-scm.com/)

### Optional: Docker Setup for ActiveMQ

If you prefer to run ActiveMQ in Docker:

```bash
docker run -d -p 61616:61616 -p 8161:8161 --name activemq apache/activemq:latest
```

## 🚀 Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/order-management-system.git
cd order-management-system
```

### 2. Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
spring.application.name=order

# ActiveMQ Configuration
spring.activemq.broker-url=tcp://localhost:61616
spring.activemq.user=admin
spring.activemq.password=admin

# Port Configuration
server.port=8080

# JWT Configuration
jwt.secret=your-secret-key-here-min-256-bits-long
jwt.expiration=86400000

# Logging
logging.level.root=INFO
logging.level.com.example.order=DEBUG
```

### 3. Install Dependencies

Maven will automatically download all dependencies from the `pom.xml` file. The main dependencies include:

- **Spring Boot 3.5.13**
- **Spring Security**
- **Spring Data JPA**
- **Apache Camel 3.20.2**
- **JWT (JJWT 0.11.5)**
- **ActiveMQ**
- **Lombok**

## 🏃 Running the Application

### Option 1: Using Maven

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### Option 2: Using Java

```bash
# Build the project
mvn clean package

# Run the JAR file
java -jar target/order-0.0.1-SNAPSHOT.jar
```

### Option 3: Using IDE

1. Open the project in your IDE (IntelliJ IDEA, Eclipse, VS Code)
2. Run `OrderApplication.java` directly from the IDE

The application will start on `http://localhost:8080`

## 🔑 API Usage Examples

### 1. Authentication Endpoint

#### Get JWT Token

**Request:**

```bash
POST /auth/login?username=john_doe
```

**cURL Example:**

```bash
curl -X POST "http://localhost:8080/auth/login?username=john_doe"
```

**Response:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huX2RvZSIsImlhdCI6MTYyMzIyMTAxMywiZXhwIjoxNjIzMzA3NDEzfQ.VKtRcxdXXl3t..."
}
```

### 2. Order Management Endpoints

All order endpoints require JWT authentication. Include the token in the Authorization header:

```bash
Authorization: Bearer <your-jwt-token>
```

#### Create an Order

**Request:**

```bash
POST /api/orders
Content-Type: application/json
Authorization: Bearer <your-jwt-token>

{
  "customerId": "CUST-001",
  "product": "Laptop",
  "amount": 1299.99
}
```

**cURL Example:**

```bash
curl -X POST "http://localhost:8080/api/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "customerId": "CUST-001",
    "product": "Laptop",
    "amount": 1299.99
  }'
```

**Response (201 Created):**

```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "CREATED"
}
```

#### Get Order by ID

**Request:**

```bash
GET /api/orders/550e8400-e29b-41d4-a716-446655440000
Authorization: Bearer <your-jwt-token>
```

**cURL Example:**

```bash
curl -X GET "http://localhost:8080/api/orders/550e8400-e29b-41d4-a716-446655440000" \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Response (200 OK):**

```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST-001",
  "product": "Laptop",
  "amount": 1299.99,
  "createdAt": "2024-05-05 10:30:00"
}
```

#### Get Orders by Customer

**Request:**

```bash
GET /api/orders?customerId=CUST-001
Authorization: Bearer <your-jwt-token>
```

**cURL Example:**

```bash
curl -X GET "http://localhost:8080/api/orders?customerId=CUST-001" \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Response (200 OK):**

```json
[
  {
    "orderId": "550e8400-e29b-41d4-a716-446655440000",
    "customerId": "CUST-001",
    "product": "Laptop",
    "amount": 1299.99,
    "createdAt": "2024-05-05 10:30:00"
  },
  {
    "orderId": "550e8400-e29b-41d4-a716-446655440001",
    "customerId": "CUST-001",
    "product": "Mouse",
    "amount": 29.99,
    "createdAt": "2024-05-05 11:45:00"
  }
]
```

### 3. Complete API Workflow Example

```bash
#!/bin/bash

# Step 1: Get JWT Token
TOKEN=$(curl -s -X POST "http://localhost:8080/auth/login?username=john_doe" | jq -r '.token')
echo "Token: $TOKEN"

# Step 2: Create an Order
curl -X POST "http://localhost:8080/api/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "customerId": "CUST-001",
    "product": "Laptop",
    "amount": 1299.99
  }' | jq .

# Step 3: Get Orders by Customer
curl -X GET "http://localhost:8080/api/orders?customerId=CUST-001" \
  -H "Authorization: Bearer $TOKEN" | jq .
```

## 🔄 Camel Routes Explanation

This application uses Apache Camel to automatically process order files from the file system and route them to a message queue.

### Route Overview

The Camel route named **`file-to-queue`** performs the following workflow:

```
File System → Validation → Message Queue
```

### Detailed Route Breakdown

#### Route Configuration (CamelRoute.java)

```
from("file:input/orders?noop=true")
    ↓
    Process each file in the input/orders directory
    noop=true means files won't be deleted after processing
```

#### Route Steps

1. **File Reading**
   ```
   from("file:input/orders?noop=true")
   ```
   - Reads all JSON files from the `input/orders` directory
   - `noop=true`: Files remain in the directory after processing

2. **File Logging**
   ```
   .log("Processing file: ${header.CamelFileName}")
   ```
   - Logs the filename being processed for debugging

3. **JSON Unmarshaling**
   ```
   .unmarshal().json(JsonLibrary.Jackson, Order.class)
   ```
   - Converts JSON file content into Java `Order` objects
   - Uses Jackson library for JSON processing

4. **Validation Logic**
   ```
   .choice()
       .when(simple("${body.orderId} != null && ${body.customerId} != null && ${body.amount} > 0"))
           → VALID: Send to Queue
       .otherwise()
           → INVALID: Send to Error Folder
   ```
   - **Valid Orders**: `orderId`, `customerId`, and `amount > 0`
     - Sent to `activemq:queue:ORDER.CREATED.QUEUE`
     - Logged: "Sent to queue: {orderId}"
   
   - **Invalid Orders**: Missing fields or invalid values
     - Moved to `file:error/orders` directory
     - Logged: "Invalid order moved to error folder"

### Example File Processing Flow

**Input File:** `input/orders/order-550e8400-e29b-41d4-a716-446655440000.json`

```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST-001",
  "product": "Laptop",
  "amount": 1299.99,
  "createdAt": "2024-05-05 10:30:00"
}
```

**Processing Result:** ✅ Valid
- Message placed in `ORDER.CREATED.QUEUE`
- Log entry: `"Sent to queue: 550e8400-e29b-41d4-a716-446655440000"`

### Queue Consumption

The `QueueConsumer` component listens to `ORDER.CREATED.QUEUE` and processes messages asynchronously:

```bash
# Monitor ActiveMQ Queue
# Visit: http://localhost:8161/admin/
# Select Queues → ORDER.CREATED.QUEUE
```

### Monitoring Camel Routes

View Camel route metrics in logs:

```bash
# Enable Camel debug logging
# In application.properties:
logging.level.org.apache.camel=DEBUG
```

## 📂 Project Structure

```
order-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/example/order/
│   │   │   ├── OrderApplication.java          # Spring Boot entry point
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java        # JWT authentication endpoint
│   │   │   │   └── OrderController.java       # Order REST endpoints
│   │   │   ├── service/
│   │   │   │   ├── OrderService.java          # Business logic for orders
│   │   │   │   ├── CamelRoute.java            # File-to-queue route configuration
│   │   │   │   ├── QueueConsumer.java         # Message queue consumer
│   │   │   │   └── JwtUtil.java               # JWT token generation & validation
│   │   │   ├── model/
│   │   │   │   └── Order.java                 # Order entity
│   │   │   ├── dto/
│   │   │   │   ├── OrderRequest.java          # Request DTO
│   │   │   │   └── OrderResponse.java         # Response DTO
│   │   │   ├── repository/
│   │   │   │   └── OrderRepository.java       # JPA repository
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java # Exception handling
│   │   │   │   └── OrderNotFoundException.java # Custom exception
│   │   │   └── config/
│   │   │       └── SecurityConfig.java        # Security configuration
│   │   └── resources/
│   │       └── application.properties         # Configuration file
│   ├── test/
│   │   └── java/com/example/order/
│   │       └── OrderApplicationTests.java     # Integration tests
│   └── input/
│       └── orders/                            # Order JSON files for Camel processing
├── target/                                     # Compiled files
├── pom.xml                                     # Maven configuration
├── mvnw & mvnw.cmd                            # Maven wrapper scripts
└── README.md                                   # This file
```

## 🛠 Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17+ | Programming language |
| Spring Boot | 3.5.13 | Application framework |
| Spring Security | Latest | Authentication & authorization |
| Spring Data JPA | Latest | Database abstraction |
| JWT (JJWT) | 0.11.5 | Token-based authentication |
| Apache Camel | 3.20.2 | Integration framework |
| ActiveMQ | Latest | Message broker |
| Maven | 3.6+ | Build tool |
| Lombok | Latest | Code generation |

## 📝 Configuration Guide

### Security Configuration (SecurityConfig.java)

The application includes:
- CSRF protection disabled for stateless JWT authentication
- Session management set to STATELESS
- JWT filter for request authentication
- CORS configuration (if needed)

### JWT Configuration

- **Token Generation**: Based on username
- **Token Expiration**: Configurable in `application.properties`
- **Secret Key**: Must be at least 256 bits for HS256 algorithm
- **Token Format**: `Bearer <token>`

## 🐛 Troubleshooting

### Issue: Connection refused to ActiveMQ

**Solution:**
```bash
# Ensure ActiveMQ is running
docker ps | grep activemq

# Or start it
docker run -d -p 61616:61616 -p 8161:8161 --name activemq apache/activemq:latest
```

### Issue: JWT token validation fails

**Solution:**
- Ensure the `jwt.secret` is consistent and at least 256 bits
- Check token hasn't expired in `jwt.expiration`
- Verify token format: `Authorization: Bearer <token>`

### Issue: Files not being processed by Camel

**Solution:**
- Verify `input/orders` directory exists
- Check file format is valid JSON
- Enable debug logging: `logging.level.org.apache.camel=DEBUG`
- Check `error/orders` directory for invalid files

## 📞 Support & Contact

For issues or questions:
- Create an issue on GitHub
- Check existing issues for solutions
- Review the application logs for detailed error messages

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- Apache Camel team for the integration framework
- JJWT for JWT implementation

---

**Last Updated**: May 5, 2026
