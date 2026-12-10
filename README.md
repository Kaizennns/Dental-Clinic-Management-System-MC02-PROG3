Dental Clinic Management System

A JavaFX desktop application for managing a dental clinic's patients, appointments, dental records, treatments and payments, backed by MySQL.

## Features

- **Dashboard**
- **Patients & History:** patient profiles, allergies, medications, medical conditions and past surgeries
- **Dentists** and **Clinic Staff** management
- **Appointments:** scheduling and rescheduling
- **Dental Records & Chart:** records, diagnoses and tooth chart
- **Treatments & Procedures:** cleaning, filling and extraction
- **Payments:** invoices and payments
- **Reports:**
  - Monthly Revenue Summary
  - Dentist Revenue Leaderboard
  - Overdue Invoices Alert

## Tech Stack

- Java (JDK 23 or later)
- JavaFX 25
- MySQL, with MySQL Connector/J 9.1.0 (JDBC)
- Maven

## Project Structure

```
src/dentalclinic/
├── Main.java        # Entry point
├── model/           # Domain classes, enums and interfaces
├── view/            # JavaFX screens and dialogs
├── controller/      # Input handling and business logic
├── repository/      # ClinicRepository
└── database/        # DAOs and database connection
sql/
├── projectClinic_schema.sql    # Table definitions
├── projectClinic_initDB.sql    # Sample data
└── projectClinic_queries.sql   # Queries used by the DAOs
```

## Getting Started

### 1. Prerequisites

- JDK 23 or later
- Maven (or IntelliJ IDEA, which includes it)
- A running MySQL server on `localhost:3306`

### 2. Set up the database

Create the database:

```sql
CREATE DATABASE projectDentalClinic;
USE projectDentalClinic;
```

Then, with `projectDentalClinic` selected, run these scripts in order:

1. `sql/projectClinic_schema.sql`
2. `sql/projectClinic_initDB.sql`

### 3. Configure the connection

In `src/dentalclinic/database/DatabaseConnection.java`, set `username` and `password` to match your local MySQL account.

### 4. Run

```bash
mvn javafx:run
```

In IntelliJ IDEA, open the project, load the Maven dependencies, then run the `javafx:run` goal from the Maven panel.
