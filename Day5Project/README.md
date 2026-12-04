# CampusLedger — Student Management System using JDBC

A menu-driven Java 21 + MySQL application for managing student records. The project is deliberately organised as a small console application rather than a web app, so the JDBC concepts remain visible during practical evaluation.

## What makes this implementation distinct

- A themed **CampusLedger / Control Desk** console layout rather than a generic numbered CRUD demo.
- Search supports both exact student ID and partial-name matching.
- Update is field-selective: name, email, age, course, or marks can be changed independently.
- The table renderer obtains column labels through `ResultSetMetaData` and calculates readable widths from returned data.
- A separate metadata report displays SQL column types and nullability dynamically.
- Database credentials are read from environment variables, not embedded in the source.

## Requirements

- JDK 21
- MySQL Server 8.x (or compatible)
- Maven 3.9+
- MySQL Workbench (recommended for running the SQL setup script)

## 1. Create the database

Open MySQL Workbench and execute `database/studentdb.sql`.

The script creates `studentdb`, creates the `students` table using the requested schema, and inserts three sample records. If you do not want sample data, remove the sample `INSERT` block before running it.

## 2. Configure the connection

`DBConnection.java` uses these environment variables:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | empty string |

### Windows PowerShell example

Set the password for the current terminal session (replace the example with your actual MySQL password):

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

If your MySQL server uses a different port or schema:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC"
```

Do not commit your real password or share it in screenshots.

## 3. Run the application

Open PowerShell in the folder containing `pom.xml` and run:

```powershell
mvn clean compile
mvn exec:java
```

Maven downloads MySQL Connector/J automatically. This avoids the earlier `No suitable driver found` problem caused by running a plain `javac` command without the connector JAR on the classpath.

## Menu guide

1. **Add new student** — validates name, email, age, course and marks; prints the generated ID.
2. **View all students** — displays a formatted table.
3. **Search student** — search by ID or partial name.
4. **Update student details** — select one field to update.
5. **Delete student** — asks for confirmation before deleting.
6. **Display table metadata** — prints column names, SQL types and nullability.
7. **Exit** — closes the console session.

## Technical checklist

- `PreparedStatement`: used for all SELECT, INSERT, UPDATE and DELETE operations.
- `ResultSet`: used for query results and generated keys.
- `ResultSetMetaData`: used to render table headers and display column information.
- `try-with-resources`: used for JDBC connections, prepared statements and result sets.
- `SQLException`: caught and displayed with message and SQL state.
- Input checks: non-empty text, basic email pattern, age 1–120, marks 0–100.

## Suggested evaluation sequence

1. View all students.
2. Add a new student and note the generated ID.
3. Search by that ID.
4. Search by part of a student's name.
5. Update that student's course or marks.
6. View all students to verify the update.
7. Display metadata.
8. Delete the test student after confirming.
9. View all students again.

## Sample console preview

```text
  +--------------------------------------------------+
  |               CAMPUS LEDGER  /  JDBC             |
  |          Student Records • MySQL Edition        |
  +--------------------------------------------------+

  ================= CONTROL DESK =================
   1. Add new student
   2. View all students
   3. Search student (ID / name)
   4. Update student details
   5. Delete student
   6. Display table metadata
   7. Exit
  ================================================
  Choose an option: 2

  [ STUDENT REGISTER ]
  ---------------------------------------------------------------
  ID    | NAME                 | EMAIL                    | AGE ...
  ...
  Records displayed: 3
```

The preview is illustrative; actual IDs, widths and returned rows depend on your database.
