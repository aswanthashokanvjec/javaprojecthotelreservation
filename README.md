# Hotel Reservation and Management System

A Java Swing desktop application for managing hotel reservations, room availability and staff records. It uses JDBC for database access.

## Explore the code

- [Hotel application](HotelApp.java) — booking and room management
- [Login](LoginSystem.java) — user sign-in
- [Admin dashboard](AdminDashboard.java) and [staff management](StaffManagementSystem.java) — administrative workflows

This coursework project demonstrates object-oriented design in Java. Use a local test database and keep credentials outside source control.

## Local MySQL 8 setup on Windows

Use JDK 17 and the MySQL Connector/J driver. Start the local MySQL service on port 3306. Back up the database before migration. Put the JDBC driver on the classpath, outside this repository. The example assumes a copy named `mysql-connector-j.jar` in the parent directory.

```powershell
javac -encoding UTF-8 *.java
java -cp ".;..\mysql-connector-j.jar" LocalHotel setup
```

Use a trusted local terminal. Never paste passwords into chat or Git. The setup connects to localhost with TLS required.

1. Sign in as the affected MySQL administrator. Check the account displayed. Type `ROTATE` to change its password, or press Enter if already rotated. Save the new password in a password manager. Update other applications that relied on the old password.
2. Type `MIGRATE` only after backing up. This creates the hotel_db schema if necessary, adds owner_id to existing reservations, and disables legacy accounts with reversible password records, clearing those stored values. Reset those accounts separately. Existing reservations remain hidden until a trusted administrator assigns verified numeric user IDs.
3. Set a unique password for the new local hotel_desktop account. An existing account is left untouched. Review its grants if it already exists. Administrative changes can persist even if a later step fails.

## Start the desktop app

```powershell
java -cp ".;..\mysql-connector-j.jar" LocalHotel
```

Enter the hotel_desktop password. This launcher keeps application credentials in memory for this run. Create a new guest account at first sign-in. New passwords use salted PBKDF2-HMAC-SHA256.

Alternatively, launch LoginSystem with HOTEL_DB_URL, HOTEL_DB_USER and HOTEL_DB_PASSWORD supplied by the process environment. Use a dedicated database account.

Use synthetic data. The desktop client connects directly to MySQL. Production deployments need a trusted backend enforcing access control.
