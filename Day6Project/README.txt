DAY 6 MINI PROJECT - BANK ACCOUNT MANAGEMENT SYSTEM USING JDBC

FEATURES
- Create account with opening balance
- Deposit and withdraw (insufficient balance check)
- Fund transfer with atomic commit / rollback
- View one account and all accounts (ResultSetMetaData)
- Mini statement: latest five transactions
- Batch account creation using addBatch() / executeBatch()
- Bonus: update balance through an updatable ResultSet

FILES
BankApp.java       Console menu and input
Account.java       Account model / POJO
AccountDAO.java    Account database operations
TransactionDAO.java Transaction logging and mini statement
DBConnection.java  MySQL connection
BankingException.java Business-rule exception
sql/schema.sql    Database schema

SETUP
1. Run sql/schema.sql in MySQL Workbench.
2. Set USER and PASSWORD in DBConnection.java.
3. Open this folder in VS Code.
4. Run:
   mvn clean compile
   mvn exec:java

Money values use BigDecimal and SQL DECIMAL. Transfer changes, and both transaction
records, are committed together or rolled back together.
