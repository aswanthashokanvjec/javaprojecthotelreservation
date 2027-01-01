# Hotel Reservation and Management System

A Java Swing desktop application for managing hotel reservations, room availability and staff records. It uses JDBC for database access.

## Explore the code

- [Hotel application](HotelApp.java) — booking and room management
- [Login](LoginSystem.java) — user sign-in
- [Admin dashboard](AdminDashboard.java) and [staff management](StaffManagementSystem.java) — administrative workflows

This coursework project demonstrates object-oriented design in Java. Use a local test database and keep credentials outside source control.

## Local setup

Use JDK 17, MySQL and MySQL Connector/J. Configure `HOTEL_DB_URL` (JDBC URL), `HOTEL_DB_USER` and `HOTEL_DB_PASSWORD` in the process environment. Use a separate test database and a dedicated account. Compile with `javac *.java` and launch `LoginSystem` with Connector/J on the classpath. Create a guest account at first launch.

## Upgrading an existing database

- Rotate any previously shared database credentials. Disable seeded accounts and reset legacy passwords through a trusted administrator. Old password records cannot be used for sign-in. New accounts use salted PBKDF2-HMAC-SHA256 hashes.
- Back up the database. For an existing reservations table without an owner column, run `ALTER TABLE reservations ADD COLUMN owner_id INT NULL;` once. Link existing records to verified users by numeric user ID. Unassigned records stay hidden. Fresh tables include the column.
- Use synthetic guest data. This desktop exercise connects directly to MySQL. Production deployments need a trusted backend enforcing access control.
