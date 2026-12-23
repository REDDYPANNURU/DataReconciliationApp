# Data Reconciliation Application

## Problem and objective
Checking bank statements against company records by hand is slow and error-prone. This app compares two files by transaction ID, reports the differences and stores them in MySQL.

**Status:** not yet compiled or run.

## Features
- Registration and login (BCrypt, CSRF protection), private job history, audit log
- CSV and XLSX upload (first sheet)
- Matched, amount mismatch, date mismatch, missing, duplicate, missing reference and invalid results
- Dashboard cards and charts for the selected job, search, filter, sort, pages
- Excel and PDF reports

## Technologies
Java 27, Spring Boot 4.2.0, Spring Security, JPA/Hibernate, MySQL, Apache POI, OpenCSV, OpenPDF, Chart.js, Maven.

## Architecture
Browser > controller > service > repository > MySQL. The matching logic is in `util/Engine.java` and uses hash maps.

## Database
Start MySQL. The app creates `reconciliation_db` and its tables. `database/schema.sql` is for reference.

## Run on Windows
1. Open the folder with `pom.xml` in IntelliJ and set the SDK to JDK 27.0.1 or newer.
2. Click **Reload** in the Maven panel.
3. In the run configuration of `Application`, add the environment variables `DB_USERNAME=root;DB_PASSWORD=your_password`.
4. Run Maven **test**, then run `Application`.
5. Open http://localhost:8080, register, sign in and upload two files.

Charts need an internet connection.

## Sample output
Upload `samples/bank.csv` and `samples/company.csv`: T101 matched, T102 amount mismatch, T103 missing in file B, T104 missing in file A (25% success).

## Test checklist
- Save a sample as XLSX in Excel and upload it.
- Search for T102, filter by status and click a column heading.
- Download both reports and compare them with the screen.
- Upload a file without the Amount column and check the error.

## Screenshots
Add your images to the `screenshots` folder.

## GitHub
    git add .
    git commit -m "Add Excel upload, dashboard and reports"
    git push

For a first upload, run `git init` before these, then add your remote and use `git push -u origin main`.

## Future enhancements
Drag-and-drop area, file preview, preprocessing statistics, `transactions` table, tolerance settings and match suggestions, mismatch detail, reports and profile pages, activity view, more tests, API documentation.
