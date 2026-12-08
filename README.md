# Product Inventory App

A full-stack product inventory management application built with **React Native (Expo)**, **Spring Boot**, and **PostgreSQL**.

The project is currently under development.

## Tech Stack

**Frontend**
- React Native
- Expo
- Expo Router

**Backend**
- Java 25
- Spring Boot 4.2.0
- Spring Data JPA
- Bean Validation
- Maven

**Database**
- PostgreSQL

## Features

### Backend
- Product CRUD operations
- Category CRUD operations
- Stock-in and stock-out APIs
- Product filtering and pagination
- DTO-based request and response handling
- Request validation
- Global exception handling
- Transaction management

### Mobile App
- Product listing
- Create products
- View product information
- Update products
- Delete products

*Note: Category management and stock operations are currently backend features; they are not yet implemented in the mobile app.*

## Project Structure

```text
product-inventory-app/
├── demo/                       # Spring Boot backend
├── product-inventory-mobile/   # React Native mobile app
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

- Java 25
- Node.js and npm
- PostgreSQL
- Expo Go (for testing on a physical Android device)

### 1. Clone the repository

```bash
git clone https://github.com/RandXI/product-inventory-app.git
cd product-inventory-app
```

### 2. Set up the backend

Create a PostgreSQL database named `demo_db`.

Set the following environment variables:

```text
DB_USERNAME=your_postgresql_username
DB_PASSWORD=your_postgresql_password
```

Navigate to the backend directory and run:

```bash
cd demo
.\mvnw.cmd spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 3. Set up the mobile app

Open another terminal and navigate to the mobile app directory:

```bash
cd product-inventory-mobile
npm install
```

Create a `.env` file based on `.env.example` and configure the API URL:

```env
EXPO_PUBLIC_API_URL=http://localhost:8080
```

For a physical Android device, replace `localhost` with your computer's local network IP address.

Start Expo:

```bash
npx expo start
```

Open the app using Expo Go.

## Current Status

This project is actively being developed. The backend includes inventory-related APIs, while the mobile application currently focuses on product management.

## License

See the [LICENSE](LICENSE) file.
