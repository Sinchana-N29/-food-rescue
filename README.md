# Food Rescue — Food Waste Tracking and Redistribution Management System

A **Java 21 + JavaFX + Spring Boot + MySQL** desktop application that tracks surplus food donations, manages recipient requests, supports admin-controlled allocation, displays live JDBC category-stock reporting, exports CSV reports, and provides normalized relational SQL schemas and analytical queries.

---

## 1. Problem Statement & Objectives

Large quantities of edible food go to waste in restaurants, canteens, bakeries, and events while shelters, orphanages, and communities face food shortages.

**Objectives:**
- Provide a centralized desktop interface to record surplus food donations with expiry validation.
- Allow NGOs, shelters, and individuals to submit food requests.
- Enable administrators to review, accept (auto-allocating stock across matching non-expired batches), or reject requests.
- Automatically mark expired donations and prevent allocation of expired food.
- Persist records in MySQL with both Spring Data JPA and direct JDBC (`PreparedStatement`) support.
- Display live category-wise stock totals queried via parameterized JDBC (`GROUP BY`).
- Export donation/request records to CSV reports using buffered File I/O.

---

## 2. Users & Stakeholders

| Stakeholder | Role |
|---|---|
| **Donors** | Submit surplus food donations with category, quantity, and expiry date. |
| **Requesters (NGOs / Shelters / Individuals)** | Browse available food and submit food requests. |
| **Admin** | Log in with password to accept/reject requests and delete donations or requests. |
| **Volunteers** | Modeled in the normalized SQL schema (`volunteers`, `deliveries`) for delivery tracking. |

---

## 3. Requirements & Constraints

**Functional Requirements:**
- Add, view, filter/search, and delete food donations (admin-only delete).
- Submit, view, accept, and reject food requests (admin-only review).
- Automatically expire past-date donations and deplete inventory when requests are accepted.
- Display live KPI dashboard cards, request-status progress bars, JDBC category stock summary, and a `TableView`.
- Export donation records to UTF-8 CSV files from the dashboard.
- Seed sample data once on startup when the database has fewer records.

**Non-Functional Requirements:**
- Responsive, intuitive JavaFX GUI with inline validation and `Alert` feedback.
- Transactional consistency (`@Transactional`) during multi-batch stock allocation.
- Parameterized SQL queries (`PreparedStatement` / JPA) to prevent SQL injection.
- Maintainable, modular OOP design covered by JUnit 5 + Mockito unit tests.

**Constraints:**
- Requires Java 21, Maven, and a running MySQL database (`food_rescue`).
- Admin password is configured via `ADMIN_PASSWORD` env var or `application-local.properties` (defaults to `admin123` for local demos).

---

## 4. System Architecture, Modules & Diagrams

### Architecture

```mermaid
flowchart TD
    UI["JavaFX UI Layer (7 Screens + NavigationBar)"]
    SVC["Service & Session Layer (DonationService, FoodRequestService, AdminSession, DataSeeder)"]
    EXP["File I/O Layer (ReportExporter / CsvReportExporter)"]
    JPA["Spring Data JPA Repositories"]
    JDBC["Direct JDBC DAO (JdbcDonationDao / PreparedStatement)"]
    DB[("MySQL Database: food_rescue")]

    UI --> SVC
    UI --> EXP
    UI --> JDBC
    SVC --> JPA
    JPA --> DB
    JDBC --> DB
```

### Use-Case Diagram

```mermaid
flowchart LR
    Donor["Donor"]
    Requester["Requester (NGO / Shelter)"]
    Admin["Admin"]

    UC1["Donate Surplus Food"]
    UC2["View & Filter Available Food"]
    UC3["Submit Food Request"]
    UC4["View Dashboard & Analytics"]
    UC5["Export CSV Report"]
    UC6["Admin Login / Logout"]
    UC7["Accept / Reject Request"]
    UC8["Delete Donation"]

    Donor --> UC1
    Donor --> UC2
    Requester --> UC2
    Requester --> UC3
    Admin --> UC4
    Admin --> UC5
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Donor --> UC4
```

### Activity Diagram — Request Acceptance & Allocation

```mermaid
flowchart TD
    Start(["Start: Admin clicks Accept"]) --> Auth{"Admin logged in?"}
    Auth -- No --> Unauth["Throw UnauthorizedAdminException"]
    Auth -- Yes --> Find{"Request exists?"}
    Find -- No --> NotFound["Throw ResourceNotFoundException"]
    Find -- Yes --> Pending{"Status is Pending?"}
    Pending -- No --> DoneMsg["Return 'already been processed'"]
    Pending -- Yes --> Expire["Mark expired donations"]
    Expire --> Match["Find matching non-expired Available batches"]
    Match --> Enough{"Total available >= requested qty?"}
    Enough -- No --> Insuff["Throw InsufficientStockException & show warning"]
    Enough -- Yes --> Loop["Deduct quantity across batches; mark 0-qty as Fully Allocated"]
    Loop --> Accept["Set request status = Accepted & save"]
    Accept --> End(["End: Reload Requests UI"])
```

### Modules

| Module | Key Classes |
|---|---|
| **Domain Model & Enums** | `BaseRecord` (abstract), `Donation`, `FoodRequest`, `DonationStatus`, `RequestStatus`, `FoodCategory` |
| **Exception Hierarchy** | `FoodRescueException`, `UnauthorizedAdminException`, `ResourceNotFoundException`, `InsufficientStockException` |
| **Data Access (JPA & JDBC)** | `DonationRepository`, `FoodRequestRepository`, `JdbcDonationDao` (`PreparedStatement`) |
| **Business Services & Auth** | `DonationService`, `FoodRequestService`, `AdminSession`, `DataSeeder` |
| **File I/O Reporting** | `ReportExporter` (interface), `CsvReportExporter` (`BufferedWriter`) |
| **JavaFX Presentation Layer** | `FoodRescueFX`, `NavigationBar`, `HomeScreen`, `DashboardScreen`, `DonateScreen`, `AvailableFoodScreen`, `RequestFoodScreen`, `FoodRequestsScreen`, `AboutScreen` |
| **SQL Schema & Analytics** | `schema_and_demo_data.sql` (11 normalized tables), `queries.sql` (joins, `GROUP BY`/`HAVING`, subquery, view) |

---

## 5. Database Design & Relationships

The application manages `donations` and `food_requests` directly, and [schema_and_demo_data.sql](schema_and_demo_data.sql) builds 11 normalized tables populated from app data. [queries.sql](queries.sql) provides `INNER`, `LEFT`, and `RIGHT` joins, `GROUP BY`/`HAVING`, a nested subquery, and the `allocation_report` view.

```mermaid
erDiagram
    categories ||--o{ food_items : categorizes
    donors ||--o{ donation_details : gives
    food_items ||--o{ donation_details : describes
    donations ||--|| donation_details : links
    requesters ||--o{ request_details : submits
    food_items ||--o{ request_details : requests
    food_requests ||--|| request_details : links
    food_requests ||--o{ allocations : fulfilled_by
    donations ||--o{ allocations : supplies
    admins ||--o{ request_reviews : reviews
    food_requests ||--|| request_reviews : reviewed_in
    volunteers ||--o{ deliveries : delivers
    food_requests ||--o| deliveries : assigned_to
```

---

## 6. Core Algorithms

1. **Automatic Expiry Update (`DonationService.updateExpiredDonations`)**: Scans all donations marked `Available`; parses each `expiryTime` (`YYYY-MM-DD`) and marks records dated before `LocalDate.now()` as `Expired`.
2. **Multi-Batch Food Allocation (`DonationService.allocateFood`)**: Runs inside `@Transactional`. Refreshes expiries, filters matching `Available` non-expired donations by case-insensitive food name, checks whether total available quantity meets the request, then greedily deducts stock across batches until `remaining == 0`, marking depleted batches as `Fully Allocated`.

---

## 7. Project Rubric Mapping

| Week / Area | Coverage in Repository |
|---|---|
| **Week 1–2: Problem & Requirements** | Sections 1–3 above (problem, objectives, stakeholders, FR/NFR, constraints) |
| **Week 3: Design & Architecture** | Section 4–5 above (architecture, use-case, activity, ER diagrams, module table) |
| **Week 4: Java OOP – I** | Classes/objects, constructor overloading, encapsulation, access modifiers, `static`/`final`, method overloading (`filterDonations(...)`, `exportDonations(...)`) |
| **Week 5: Java OOP – II** | `BaseRecord` abstract class, inheritance (`Donation`, `FoodRequest`, JavaFX screens), overriding (`getSummary()`, `run()`, `toString()`), polymorphism, `ReportExporter` interface |
| **Week 6: JavaFX GUI** | 7 interactive screens, `NavigationBar`, `TableView`, `ComboBox`, `TextField`, `PasswordField`, `FileChooser`, `Alert`, inline validation |
| **Week 7: Database & JDBC** | MySQL integration via JPA + direct `JdbcDonationDao` (`DataSource`, `Connection`, `PreparedStatement`, CRUD & `GROUP BY` report rendered on Dashboard) + normalized SQL scripts |
| **Week 8: Advanced Java & Exceptions** | Collections/Generics (`List`, `Map`, `ObservableList`, `FilteredList`), enums (`DonationStatus`, `RequestStatus`, `FoodCategory`), File I/O (`CsvReportExporter`), 4 custom exceptions + `try`/`catch` |
| **Week 9: Integration & Testing** | 6 JUnit 5 + Mockito test classes (20 passing unit tests) verifying services, auth, JDBC DAO, CSV exporter, and domain model |
| **Week 10: Documentation & Review** | Complete README, cleaned unused template files (`Task*`, `DonationStore`), documented algorithms, SQL, and test results |

---

## 8. Setup & Running

### Prerequisites
- JDK 21
- Maven 3.9+ (or `./mvnw` / `mvnw.cmd`)
- MySQL Server running with database `food_rescue`

### Configuration
Create `src/main/resources/application-local.properties` with your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/food_rescue?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
app.admin.password=YOUR_ADMIN_PASSWORD
```

### Build, Test & Run

```bash
# Run unit tests
mvn test

# Run the JavaFX + Spring Boot application
mvn javafx:run
```

On first launch, `DataSeeder` inserts sample donations (20) and food requests (12) if the database has fewer records.

### Run Normalized SQL Schema & Queries

After starting the app at least once (so Hibernate creates `donations` and `food_requests`):

```sql
SOURCE schema_and_demo_data.sql;
SOURCE queries.sql;
```

### Admin Login
Click **Admin Login** in the top navigation bar. The default password is `admin123` unless overridden via `ADMIN_PASSWORD` or `app.admin.password` in `application-local.properties`.

---

## 9. Unit Test Results

Executed via `mvn test` on JDK 21.0.11 (`maven-surefire-plugin:3.5.6`):

| Test Class | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| `AdminSessionTest` | 2 | 0 | 0 | 0 |
| `CsvReportExporterTest` | 2 | 0 | 0 | 0 |
| `DomainModelTest` | 2 | 0 | 0 | 0 |
| `DonationServiceTest` | 6 | 0 | 0 | 0 |
| `FoodRequestServiceTest` | 5 | 0 | 0 | 0 |
| `JdbcDonationDaoTest` | 3 | 0 | 0 | 0 |
| **Total** | **20** | **0** | **0** | **0** |
