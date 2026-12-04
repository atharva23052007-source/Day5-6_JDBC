DAY 6 PRACTICE - ADVANCED JDBC

Based on PDF sections 1-6:
- JDBC data types and PreparedStatement setters
- executeQuery(), executeUpdate() and ResultSet
- Updatable ResultSet
- SQLException and SQLWarning
- Transactions, commit(), rollback() and Savepoint
- Batch processing
- DAO design pattern

SETUP
1. Run sql/schema.sql in MySQL Workbench.
2. Set MySQL USER and PASSWORD in DBConnection.java.
3. Open this folder in VS Code and run:
   mvn clean compile
   mvn exec:java

Option 8 uses the sample demo_accounts rows created by schema.sql.
