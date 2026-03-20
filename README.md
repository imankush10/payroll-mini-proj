# Payroll Management Mini Project

## Abstract

This project is a simple payroll management system built in Java with PostgreSQL. It allows users to manage employee records and calculate payroll from a console menu. The system supports salaried and hourly employees, stores data in a database, and creates a periodic CSV backup using threads in the background.

## Objective

- Manage employee records using CRUD operations.
- Compute total payroll and identify top earner.
- Store employee data in PostgreSQL.
- Demonstrate clean layered design using UI, service, DAO, and model classes.

## Tech Stack

- Java
- Maven
- PostgreSQL
- JDBC (PostgreSQL driver)

## Key Features

- Add, update, delete, and search employee by ID
- List all employees
- Calculate total payroll
- Show top earner
- Background backup to payroll_backup.csv every 30 seconds

## Project Structure

- UI layer: console menu and user input handling
- Service layer: payroll business logic
- DAO layer: database operations
- Model layer: employee classes and salary data
- Utility layer: DB connection, schema init, and backup task

## Database

Main table: emp

Important fields:

- eid (primary key)
- name
- dept
- type (SALARIED or HOURLY)
- base_salary, bonus, deductions
- hourly_rate, hours_worked

## How to Run

1. Set environment variables:
   - DB_URL
   - DB_USER
   - DB_PASSWORD
2. Run commands:

```bash
mvn clean compile
mvn exec:java
```

## Limitations

- Console-based only (no GUI)
- No authentication
- No automated test suite yet
- Payroll rules are basic

## Future Improvements

- Add unit/integration tests
- Add REST API or web UI
- Add payslip generation
- Add backup restore/versioning
