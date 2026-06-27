# Grocery Shopping and Door-to-Door Delivery System

A Java Swing desktop application for managing grocery orders, customer accounts, delivery agents, supermarket items, and admin/manager operations. The system is designed to support a simple end-to-end grocery delivery workflow with role-based dashboards.

## Features

- Customer registration and login
- Customer dashboard for placing and tracking orders
- Agent dashboard for handling deliveries
- Manager dashboard for supermarket and order management
- Admin dashboard for overseeing system operations
- SQL Server database integration for persistent data storage

## Project Structure

- [MainApplication.java](MainApplication.java) – entry point of the application
- [DBConnection.java](DBConnection.java) – central database connection class
- [LandingPage.java](LandingPage.java) – initial UI screen
- [CustomerLoginRegisterPage.java](CustomerLoginRegisterPage.java) – customer authentication UI
- [AgentLoginRegisterPage.java](AgentLoginRegisterPage.java) – agent authentication UI
- [ManagerLoginRegisterPage.java](ManagerLoginRegisterPage.java) – manager authentication UI
- [AdminLoginPage.java](AdminLoginPage.java) – admin authentication UI
- [CustomerDashboard.java](CustomerDashboard.java) – customer functionality UI
- [AgentDashboard.java](AgentDashboard.java) – agent functionality UI
- [ManagerDashboard.java](ManagerDashboard.java) – manager functionality UI
- [AdminDashboard.java](AdminDashboard.java) – admin functionality UI
- [DGrocery...Database.sql](DGrocery...Database.sql) – database schema and sample data

## Technologies Used

- Java
- Java Swing (GUI)
- JDBC
- Microsoft SQL Server

## Prerequisites

Before running the application, make sure you have:

- Java JDK installed
- Microsoft SQL Server or SQL Server Express running locally
- A database named DGrocery available
- The SQL Server JDBC driver available in your Java classpath

## Database Setup

1. Open SQL Server Management Studio or your SQL tool.
2. Run the SQL script from [DGrocery...Database.sql](DGrocery...Database.sql).
3. This will create the DGrocery database and the required tables.
4. The script also inserts a sample admin account:
   - Username: admin
   - Password: 0000

## Configuration

Update the connection details in [DBConnection.java](DBConnection.java) and [MainApplication.java](MainApplication.java) if your SQL Server instance uses different credentials or a different server name.

Default values currently used:

- Server: localhost\sqlexpress
- Database: DGrocery
- Username: sa
- Password: qwerty

## How to Run

1. Compile the Java files using your preferred Java compiler or IDE.
2. Run the main class:
   - [MainApplication.java](MainApplication.java)
3. The splash screen and login screens should appear.

Example:

```bash
javac *.java
java Project.MainApplication
```

## Notes

- This project appears to be a student-level desktop application and may need minor updates for modern Java environments.
- If you encounter database connection issues, verify that SQL Server is running and your connection string matches your local setup.

## License

This project is provided for educational and demonstration purposes.
