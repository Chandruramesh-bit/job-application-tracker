# Job Application Tracker

A menu-driven Java console application to track job applications, backed by a MySQL database using JDBC.

## Features
- Add, view, update, and delete job applications
- Track each application through Applied, Interview, Offer, and Rejected stages
- Filter by status (SQL `WHERE`) and search by company (in-memory `ArrayList`)
- Reports: applications per status and per company (`GROUP BY`)
- Input validation and error handling with custom exceptions

## Tech Stack
Java, JDBC, MySQL, OOP, Collections

## Project Structure
```
src/com/jobtracker/
├── Main.java            # console menu
├── model/               # Company, JobApplication, Status (enum)
├── dao/                 # CompanyDAO, ApplicationDAO (all SQL lives here)
├── service/             # TrackerService (validation + business logic)
├── db/                  # DBConnection
└── exception/           # DatabaseException, InvalidInputException
```

## Database Design
Two tables linked by a foreign key:
- `companies` (id, name, location)
- `applications` (id, company_id → companies.id, role, status, applied_date, notes)

SQL used: `JOIN`, `LEFT JOIN`, `WHERE`, `GROUP BY`, `ORDER BY`.
All queries use `PreparedStatement` to prevent SQL injection, and connections are closed with try-with-resources.

## How to Run
1. Install Java (JDK 11+) and MySQL.
2. Run `sql/schema.sql` in MySQL to create the database and sample data.
3. Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and add the `.jar` to your project libraries.
4. Open `src/com/jobtracker/db/DBConnection.java` and set your MySQL password.
5. Run `com.jobtracker.Main`.

## Author
Chandru Ramesh
