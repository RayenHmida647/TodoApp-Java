TodoApp - Java Task Management Application


Description

Complete Java Swing application with graphical interface
and MySQL database for personal task management.

Features

-User authentication: Login and registration system

-Task management: Full CRUD operations (Create, Read, Update, Delete)

-Search: Search tasks by title or description

-Filters: Filter by status (Pending, In Progress, Completed)

-Dates: Due date management

-Priorities: Tasks categorized by priority (Low, Medium, High)

Installation

Prerequisites

-Java JDK 8+ (recommended: JDK 11 or 17)
-MySQL 5.7+ (or MariaDB 10.3+)
-NetBeans IDE (optional, for development)

1- Database Setup
Via terminal:

# Connect to MySQL
mysql -u root -p

# Execute the following commands in MySQL
CREATE DATABASE IF NOT EXISTS todo_app;
USE todo_app;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tasks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATE,
    priority ENUM('Low', 'Medium', 'High') DEFAULT 'Medium',
    status ENUM('Pending', 'In Progress', 'Completed') DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT INTO users (username, password, email) 
VALUES ('admin', 'admin123', 'admin@example.com');

2- Application Configuration

// Lines to modify in src/todolist/DatabaseConnection.java
private static final String URL = "jdbc:mysql://localhost:3306/todo_app";
private static final String USERNAME = "root";      // Your MySQL username
private static final String PASSWORD = "";          // Your MySQL password

Compilation and Execution

With NetBeans IDE
1-Open the project in NetBeans

2-Add MySQL driver to Libraries

3-Perform Clean and Build 

4-Run with Run Project 

Command Line

# Compilation
javac -cp "mysql-connector-java-8.0.33.jar" src/todolist/*.java

# Execution
java -cp "src:mysql-connector-java-8.0.33.jar" todolist.TodoApp

# OR with generated JAR
java -jar dist/TodoApp.jar


Project Structure

TodoApp/
├── src/
│   └── todolist/
│       ├── TodoApp.java          # Entry point
│       ├── DatabaseConnection.java # MySQL connection
│       ├── LoginForm.java        # Login interface
│       ├── RegisterForm.java     # Registration interface
│       ├── TaskManager.java      # Main interface + AddEditTaskDialog
│       ├── User.java             # User model
│       └── Task.java             # Task model
├── dist/
│   └── TodoApp.jar              # Executable
├── database_schema.sql          # Database schema script
├── README.md                    # Documentation
└── .gitignore                   # Git ignored files


Usage

Test Account

Username: admin
Password: admin123

Contributing

1-Fork the project

2-Create a branch (git checkout -b feature/AmazingFeature)

3-Commit your changes (git commit -m 'Add some AmazingFeature')

4-Push to the branch (git push origin feature/AmazingFeature)

5-Open a Pull Request

