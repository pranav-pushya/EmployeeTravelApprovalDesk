# Employee Travel Approval Desk (`JAVA-P032`)

A menu-driven **Java and MySQL console application** designed to automate employee business trip requests, enforce category-based budget limits, prevent overlapping travel schedules, and streamline manager approvals.

---

## Key Features

- **Employee Registration & Category Limits:** Register employees under predefined eligibility tiers (`STANDARD`: ₹20,000 | `SENIOR`: ₹35,000 | `EXECUTIVE`: ₹50,000) or custom expense limits.
- **Automated Budget & Date Validation:** Automatically blocks requests exceeding category limits (`BudgetExceededException`) and prevents overlapping travel dates for the same employee (`OverlappingTravelException`).
- **Manager Approval Workflow:** Track and update trip statuses (`SUBMITTED`, `MANAGER_APPROVED`, `REJECTED`, `COMPLETED`) with manager decision remarks.
- **Expense & History Reporting:** View department-wise total approved spend, pending approvals, live object creation counts, and individual employee travel history.
- **Persistent MySQL Storage:** All employee profiles and trip requests are stored permanently in MySQL using JDBC `PreparedStatement`.

---

## Project Architecture

```text
EmployeeTravelApprovalDesk/
├── src/
│   └── com/traveldesk/
│       ├── dao/          # EmployeeDAO, TravelRequestDAO (JDBC SQL operations)
│       ├── exception/    # BudgetExceededException, OverlappingTravelException
│       ├── main/         # MainApp (Console menu & user interaction)
│       ├── model/        # Employee, TravelRequest (Encapsulation & static counters)
│       ├── service/      # TravelService (Validation rules & in-memory caching)
│       └── util/         # DBConnection (MySQL JDBC connection utility)
└── README.md
```

---

## Core Java & OOP Concepts Used

- **Encapsulation:** `private` fields in `Employee` and `TravelRequest` accessed via public getters, initialized using constructors with the `this` keyword.
- **Polymorphism:** Overridden `toString()` methods in model classes for clean console formatting.
- **Static Members:** `static` object counters to track live instances and a static `DBConnection` utility.
- **Collections Framework:** `HashMap` for $O(1)$ employee lookup and `ArrayList` for managing travel requests.
- **Custom Exception Handling:** Dedicated checked exceptions for budget breaches and date clashes.
- **JDBC Connectivity:** Parameterized queries via `PreparedStatement` to prevent SQL injection.

---

## Database Setup (MySQL)

Run the following SQL script in MySQL Workbench or CLI before launching the application:

```sql
CREATE DATABASE IF NOT EXISTS travel_desk_db;
USE travel_desk_db;

CREATE TABLE employees (
    emp_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    category VARCHAR(20) NOT NULL,
    expense_limit DOUBLE NOT NULL
);

CREATE TABLE travel_requests (
    request_id VARCHAR(20) PRIMARY KEY,
    emp_id VARCHAR(20) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    purpose VARCHAR(200),
    estimated_budget DOUBLE NOT NULL,
    status VARCHAR(30) NOT NULL,
    manager_remark VARCHAR(200),
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id)
);
```

---

## How to Compile & Run (Windows PowerShell / CMD)

1. Update your MySQL credentials in `src/com/traveldesk/util/DBConnection.java`.
2. Open PowerShell in the project root directory and generate the source file list:
   ```powershell
   Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Set-Content sources.txt
   ```
3. Compile all Java source files with the MySQL Connector JAR:
   ```powershell
   javac -cp ".;path\to\mysql-connector-j.jar" -d bin "@sources.txt"
   ```
4. Run the application:
   ```powershell
   java -cp "bin;path\to\mysql-connector-j.jar" com.traveldesk.main.MainApp
   ```

---

## Author

- **Pranav Pushya** | B.E. CSE (AI & ML), Chitkara University | Roll No. `2510993126`