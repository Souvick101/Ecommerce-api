# Production-Ready E-Commerce REST API

A modern, highly secure, production-ready **E-Commerce REST API** built with **Java 21**, **Spring Boot 3.3**, **Spring Security**, **JWT Authentication**, **Spring Data JPA**, **PostgreSQL**, **Docker**, and **OpenAPI/Swagger**.

---

## Table of Contents
- [Project Overview](#project-overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Clean Layered Architecture](#clean-layered-architecture)
- [Database Schema & Entity Relationships](#database-schema--entity-relationships)
- [API Endpoint Documentation](#api-endpoint-documentation)
- [Environment Variables](#environment-variables)
- [Local Setup & Development](#local-setup--development)
- [PostgreSQL Database Setup](#postgresql-database-setup)
- [Docker & Docker Compose Setup](#docker--docker-compose-setup)
- [AWS Deployment Guide](#aws-deployment-guide)
- [Swagger / OpenAPI Documentation](#swagger--openapi-documentation)
- [Example API Requests](#example-api-requests)
- [Testing Instructions](#testing-instructions)

---

## Project Overview
This project provides a clean, robust, and scalable backend RESTful service for an e-commerce platform. It enforces strict separation of concerns through a layered architecture (`Controller -> Service -> Repository`), robust role-based access control (`ROLE_CUSTOMER`, `ROLE_ADMIN`), server-side stock validation, cart isolation, dynamic product filtering, and stateless JWT authentication.

---

## Features
- **Stateless JWT Authentication**: Secure BCrypt password hashing and secret/expiration configuration via environment variables.
- **Role-Based Authorization**: Fine-grained endpoint security enforcing `ROLE_CUSTOMER` and `ROLE_ADMIN` privileges.
- **Product Catalog Management**: Dynamic search by product name, category filtering, price range filtering, server-side pagination, and custom sorting using Spring Data JPA Specifications.
- **Category Management**: Complete CRUD operations for organizing product catalogs.
- **Isolated Customer Shopping Cart**: Isolated per customer. Allows adding items, updating quantities, removing items, and clearing carts with stock checks.
- **Order Management & Stock Deduction**:
  - `@Transactional` checkout process.
  - Server-side price calculation (never trusts client price input).
  - Synchronized stock deduction & stock sufficiency checks.
  - Automatic clearing of customer shopping cart on checkout.
- **Global Exception Handling**: `@RestControllerAdvice` returning standard JSON error responses.
- **Jakarta Bean Validation**: Comprehensive payload validation (`@NotBlank`, `@Email`, `@Positive`, etc.).
- **Interactive OpenAPI/Swagger UI**: Integrated JWT Bearer authorization testing in Swagger UI.
- **AWS & Container Ready**: Multi-stage Dockerfile, docker-compose configuration, and production RDS guide.

---

## Technology Stack
* **Java**: 21
* **Framework**: Spring Boot 3.3.4
* **Security**: Spring Security (Stateless JWT authentication, BCrypt password hashing)
* **JWT**: `io.jsonwebtoken:jjwt-api:0.12.6`
* **ORM / Database**: Spring Data JPA, Hibernate, PostgreSQL, H2 (test profile)
* **Validation**: Jakarta Bean Validation (`spring-boot-starter-validation`)
* **Documentation**: OpenAPI 3 / Swagger UI (`springdoc-openapi-starter-webmvc-ui:2.6.0`)
* **Build Tool**: Apache Maven
* **Containerization**: Docker, Docker Compose
* **Cloud Platform**: AWS EC2 & RDS Ready

---

## Clean Layered Architecture

```
src/main/java/com/ecommerce/
├── config/             # Security, CORS, Swagger & DataInitializer
├── controller/         # REST API Controllers (No business logic)
├── dto/                # Request & Response Data Transfer Objects
├── entity/             # JPA Entities (User, Category, Product, Cart, CartItem, Order, OrderItem)
├── repository/         # Spring Data JPA Repositories
├── service/            # Business Logic Interfaces & Implementations
├── security/           # JWT Filter, Token Provider, UserDetails & Handlers
├── exception/          # Global Exception Handler & Custom Exceptions
├── mapper/             # Entity-DTO Mappers
└── util/               # Constants & Helpers
```

---

## Database Schema & Entity Relationships

- **User**: Represents customer or admin users.
- **Category**: Product categories (`1:N` relationship with Product).
- **Product**: Catalog item (`N:1` with Category).
- **Cart**: Shopping cart (`1:1` relationship with User).
- **CartItem**: Individual item in user cart (`N:1` with Cart, `N:1` with Product).
- **Order**: Customer order history (`N:1` with User, `1:N` with OrderItem).
- **OrderItem**: Snapshotted item details inside an order (`N:1` with Order, `N:1` with Product).

---

## API Endpoint Documentation

### Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new user (`ROLE_CUSTOMER` or `ROLE_ADMIN`) |
| `POST` | `/api/auth/login` | Public | Authenticate user & return JWT access token |

### Categories (`/api/categories`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/categories` | Public | Get all categories |
| `GET` | `/api/categories/{id}` | Public | Get category by ID |
| `POST` | `/api/categories` | Admin | Create a new category |
| `PUT` | `/api/categories/{id}` | Admin | Update an existing category |
| `DELETE` | `/api/categories/{id}` | Admin | Delete a category |

### Products (`/api/products`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/products` | Public | Get paginated products with name search, category filter, price filter & sort |
| `GET` | `/api/products/{id}` | Public | Get product by ID |
| `POST` | `/api/products` | Admin | Create a new product |
| `PUT` | `/api/products/{id}` | Admin | Update an existing product |
| `DELETE` | `/api/products/{id}` | Admin | Delete a product |

### Shopping Cart (`/api/cart`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/cart` | Customer | View authenticated customer's cart |
| `POST` | `/api/cart/items` | Customer | Add product item to cart |
| `PUT` | `/api/cart/items/{productId}` | Customer | Update item quantity in cart |
| `DELETE` | `/api/cart/items/{productId}`| Customer | Remove product item from cart |
| `DELETE` | `/api/cart` | Customer | Clear entire cart |

### Customer Orders (`/api/orders`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/orders` | Customer | Checkout cart, deduct stock & create order |
| `GET` | `/api/orders` | Customer | View customer's paginated order history |
| `GET` | `/api/orders/{id}` | Customer/Admin| View order details by ID |

### Admin Orders (`/api/admin/orders`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/admin/orders` | Admin | View all system orders with pagination |
| `PUT` | `/api/admin/orders/{id}/status`| Admin | Update order status (`PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`) |

---

## Environment Variables

| Variable | Description | Default (Dev) |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `dev` |
| `SERVER_PORT` | Application server port | `8080` |
| `DATABASE_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/ecommerce_db` |
| `DATABASE_USERNAME` | Database username | `postgres` |
| `DATABASE_PASSWORD` | Database password | `postgres` |
| `JWT_SECRET` | 256-bit secret key for signing JWTs | Configured in properties |
| `JWT_EXPIRATION` | JWT token validity in milliseconds | `86400000` (24 Hours) |
| `CORS_ALLOWED_ORIGINS` | Allowed CORS origins | `*` |

---

## Local Setup & Development

### Prerequisites
- Java 21 JDK installed
- Apache Maven 3.8+
- PostgreSQL database running (or Docker)

### Step 1: Clone Repository
```bash
git clone <repository-url>
cd e_commerce
```

### Step 2: Build & Run
```bash
mvn clean package
mvn spring-boot:run
```

Default seeded credentials created automatically on launch:
- **Admin**: `admin@ecommerce.com` / `Admin@123`
- **Customer**: `customer@ecommerce.com` / `Customer@123`

---

## PostgreSQL Database Setup

1. Log in to PostgreSQL CLI:
```bash
psql -U postgres
```
2. Create database:
```sql
CREATE DATABASE ecommerce_db;
```

---

## Docker & Docker Compose Setup

Run entire application (Spring Boot API + PostgreSQL) via Docker Compose:

```bash
docker-compose up --build -d
```

Check application logs:
```bash
docker logs -f ecommerce-api
```

Stop services:
```bash
docker-compose down
```

---

## AWS Deployment Guide

Refer to the detailed guide in [AWS_DEPLOYMENT.md](file:///Users/souvicksamanta/antigravity/e_commerce/AWS_DEPLOYMENT.md) for step-by-step instructions on deploying to AWS EC2 and AWS RDS PostgreSQL.

---

## Swagger / OpenAPI Documentation

Access interactive API documentation at:
`http://localhost:8080/swagger-ui/index.html`

To authorize requests in Swagger UI:
1. Call `POST /api/auth/login` to obtain an `accessToken`.
2. Click **Authorize** button at the top right of Swagger UI.
3. Paste token into **Bearer Authentication** value input.

---

## Example API Requests

### 1. User Login
```http
POST /api/auth/login HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "email": "customer@ecommerce.com",
  "password": "Customer@123"
}
```

Response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "id": 2,
    "name": "John Doe",
    "email": "customer@ecommerce.com",
    "role": "ROLE_CUSTOMER"
  }
}
```

### 2. Add Item to Cart
```http
POST /api/cart/items HTTP/1.1
Host: localhost:8080
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "productId": 1,
  "quantity": 2
}
```

### 3. Checkout Order
```http
POST /api/orders HTTP/1.1
Host: localhost:8080
Authorization: Bearer <JWT_TOKEN>
```

---

## Testing Instructions

Execute unit and integration tests using Maven:

```bash
mvn test
```
