# Student Manager

A desktop application for managing student records, built with Java Swing and MySQL. Case study: **Thread and Database in Java**.

## Screenshots

### Main Screen
The student list with the total count, average GPA, and top GPA. The Update and Delete buttons stay disabled until a record is selected.

![Main screen](asset/image1.png)

### Selected Record
Clicking a row fills in the form and enables the Update and Delete buttons.

![Selected record](asset/image2.png)

## Features
- Create, read, update, and delete student records (CRUD)
- Search by NIM (student ID), name, or major
- Input validation, including a GPA range of 0.00 to 4.00
- Duplicate NIM rejection
- Database work runs on a separate thread, so the interface stays responsive
- Every insert, update, and delete is recorded in the `activity_log` table

## Requirements
- JDK 17 or later
- MySQL (for example, from XAMPP)
- MySQL Connector/J
- VS Code with the Extension Pack for Java

## Project Structure
```
StudentManager/
├── .vscode/settings.json
├── asset/
│   ├── image1.png
│   └── image2.png
├── lib/
│   └── mysql-connector-j-<version>.jar
├── sql/
│   └── schema.sql
├── src/
│   ├── App.java
│   ├── Database.java
│   ├── DbTask.java
│   ├── MainFrame.java
│   ├── Student.java
│   ├── StudentDAO.java
│   └── Theme.java
├── db.properties
└── README.md
```

## How to Run
1. Start **Apache** and **MySQL** in XAMPP.
2. Open `http://localhost/phpmyadmin` and import `sql/schema.sql`.
3. Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and copy the `.jar` file into the `lib/` folder.
4. Adjust `db.properties` if needed:
   ```properties
   db.url=jdbc:mysql://localhost:3306/thread_db
   db.user=root
   db.password=
   ```
5. Open the `StudentManager` folder in VS Code and check that the jar appears under **JAVA PROJECTS > Referenced Libraries**.
6. Open `src/App.java` and click **Run** above the `main` method.

To run from the terminal instead (Windows), use these commands in the project root:
```powershell
javac -d bin src/*.java
java -cp "bin;lib/*" App
```

## Concepts Applied

| Concept | Location |
|---|---|
| Database connection | `Database.getConnection()` |
| DAO and CRUD | `StudentDAO` |
| PreparedStatement | All queries in `StudentDAO` |
| ResultSet | `StudentDAO.search()` |
| Transaction (commit and rollback) | `StudentDAO.inTransaction()` |
| Thread and `invokeLater` | `DbTask.run()` |
| Disabled buttons and "Saving..." label | `MainFrame.save()`, `runTask()`, `refreshButtons()` |

## Thread Flow
What happens when the **Save** button is clicked:

```
EDT        : click > validate input > disable buttons > show "Saving..."
db-thread  : INSERT students > INSERT activity_log > COMMIT > SELECT data
EDT        : invokeLater > enable buttons > refresh table
```

- **Separate thread:** running a query on the Event Dispatch Thread (EDT) would freeze the window.
- **invokeLater:** Swing components are only safe to change from the EDT.
- **Transaction:** the record and its log are saved together or rolled back together.
- **PreparedStatement:** input is never treated as part of the SQL command, which prevents SQL injection.
- **Disabled buttons:** they prevent a double click from sending the data twice.

An artificial 900 ms delay (`DEMO_DELAY_MS` in `DbTask.java`) makes the "Saving..." label visible during a demo.
