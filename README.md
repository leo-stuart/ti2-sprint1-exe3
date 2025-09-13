# User Management System - Spark Framework

A simple web-based CRUD application for user management using Spark Framework and PostgreSQL.

## Prerequisites

1. **Java 11 or higher**
2. **PostgreSQL** running with database `ti2_database`
3. **Maven** for dependency management

## Database Setup

Make sure you have the PostgreSQL database set up from Exercise 2:

```sql
CREATE DATABASE ti2_database;

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);
```

## How to Run

1. **Compile the project:**
   ```bash
   mvn clean compile
   ```

2. **Run the application:**
   ```bash
   mvn exec:java -Dexec.mainClass="SparkApp"
   ```

3. **Access the application:**
   Open your browser and go to: `http://localhost:4567`

## Features

- **List Users**: View all users in a table format
- **Add User**: Create new users with name, email, and password
- **Edit User**: Update existing user information
- **Delete User**: Remove users from the database

## API Endpoints

- `GET /` - Main page with user list
- `GET /users` - JSON API to get all users
- `GET /users/new` - Form to create new user
- `POST /users` - Create new user
- `GET /users/:id/edit` - Form to edit user
- `POST /users/:id` - Update user
- `POST /users/:id/delete` - Delete user

## Technologies Used

- **Spark Framework** - Web framework
- **PostgreSQL** - Database
- **Gson** - JSON handling
- **Maven** - Build tool
