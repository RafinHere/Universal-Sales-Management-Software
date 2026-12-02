# Universal Sales Management Software

A beginner-friendly desktop inventory and sales management application built with **Java 21**, **Java Swing**, **NetBeans**, **Maven** and **MySQL**.

## Features
- Add, edit and delete products
- View product name, category, price and stock
- Record sales and automatically reduce inventory
- View sales history
- Dashboard summary for product count, units in stock and total revenue
- Automatically creates the database and tables on first launch

## Requirements
- JDK 21 or newer
- MySQL Server 8.0 or newer
- Apache NetBeans with Maven support

## Run in NetBeans
1. Make sure MySQL Server is running.
2. Extract this ZIP file.
3. Open NetBeans and choose **File → Open Project**.
4. Select the `UniversalSalesManagementSoftware` folder.
5. Wait for Maven to download the MySQL JDBC driver.
6. Right-click the project and choose **Clean and Build**.
7. Right-click the project and choose **Run**.

Main class: `com.rafin.salesmanagement.Main`

## Database configuration
Defaults: host `localhost`, port `3306`, database `universal_sales_db`, username `root`, blank password.

For a different MySQL setup, configure these environment variables before starting NetBeans:
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USER`
- `DB_PASSWORD`

The MySQL account must have permission to create a database and tables on first launch. The app creates them automatically. `database/schema.sql` is also provided for manual setup.

## Project structure
```text
UniversalSalesManagementSoftware/
├── database/
│   └── schema.sql
├── src/main/java/com/rafin/salesmanagement/
│   ├── Database.java
│   ├── Main.java
│   └── Product.java
├── .gitignore
├── pom.xml
└── README.md
```

## Notes
- Monetary values are stored using MySQL `DECIMAL(10,2)`.
- A sale and its stock deduction are saved in one database transaction.
- Products with sales history cannot be deleted, preserving the records.
- This is a simple academic project, not a production-ready accounting or POS system.

## Author
Rashedul Islam Rafin
