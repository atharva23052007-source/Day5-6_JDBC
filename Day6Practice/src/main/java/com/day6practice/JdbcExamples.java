package com.day6practice;
import java.math.BigDecimal;
import java.sql.*;

public class JdbcExamples {
    // 1. JDBC data types: String, BigDecimal and SQL Date.
    public static void dataTypes(Connection c) throws SQLException {
    String sql = "INSERT INTO products(name,price,created_date) VALUES(?,?,?)";

    try (PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, "Laptop");
        ps.setBigDecimal(2, new BigDecimal("45999.50"));
        ps.setDate(3, Date.valueOf("2026-11-25"));

        int rows = ps.executeUpdate();

        System.out.println(rows + " product inserted successfully.");
        System.out.println("JDBC Data Types demonstrated:");
        System.out.println("String: Laptop");
        System.out.println("BigDecimal: 45999.50");
        System.out.println("SQL Date: 2026-11-25");
    }
}

    // 2. executeQuery() returns ResultSet; executeUpdate() returns row count.
    public static void queryAndUpdate(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id,name,marks FROM students");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                System.out.printf("%d | %s | %.2f%n",rs.getInt("id"),rs.getString("name"),rs.getDouble("marks"));
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE students SET marks=? WHERE id=?")) {
            ps.setDouble(1,95.5); ps.setInt(2,1);
            System.out.println(ps.executeUpdate()+" row(s) updated.");
        }
    }

    // 3. Updatable ResultSet.
    public static void updatableResultSet(Connection c) throws SQLException {
    String sql = "SELECT id,name,marks FROM students";

    try (Statement st = c.createStatement(
            ResultSet.TYPE_SCROLL_INSENSITIVE,
            ResultSet.CONCUR_UPDATABLE);
         ResultSet rs = st.executeQuery(sql)) {

        if (rs.next()) {
            rs.updateDouble("marks", 95.5);
            rs.updateRow();

            System.out.println("Student record updated using Updatable ResultSet.");
        } else {
            System.out.println("No student records found.");
        }
    }
}

    // 4. SQLException information and SQLWarning.
   public static void exceptionAndWarning(Connection c) throws SQLException {
    try (Statement st = c.createStatement()) {

        st.execute("SELECT 1");

        SQLWarning w = st.getWarnings();

        if (w == null) {
            System.out.println("No SQL warnings found.");
        }

        while (w != null) {
            System.out.println("Warning: " + w.getMessage());
            w = w.getNextWarning();
        }

        st.clearWarnings();

        try {
            st.execute("SELECT * FROM invalid_table_demo");
        } catch (SQLException e) {
            System.out.println("\nSQLException handled successfully.");
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
        }
    }
}

    // 5. Transaction control with a savepoint, commit and rollback.
    public static void transaction(Connection c, int from, int to, BigDecimal amount) throws SQLException {
        c.setAutoCommit(false);
        try {
            try (PreparedStatement ps=c.prepareStatement(
                    "UPDATE demo_accounts SET balance=balance-? WHERE id=? AND balance>=?")) {
                ps.setBigDecimal(1,amount); ps.setInt(2,from); ps.setBigDecimal(3,amount);
                if (ps.executeUpdate()!=1) throw new SQLException("Sender missing or insufficient balance.");
            }
            Savepoint point = c.setSavepoint("AfterDebit");
            try (PreparedStatement ps=c.prepareStatement(
                    "UPDATE demo_accounts SET balance=balance+? WHERE id=?")) {
                ps.setBigDecimal(1,amount); ps.setInt(2,to);
                if (ps.executeUpdate()!=1) { c.rollback(point); throw new SQLException("Receiver not found."); }
            }
            c.commit();
            System.out.println("Transaction committed.");
        } catch (SQLException e) {
            c.rollback();
            System.out.println("Transaction rolled back.");
            throw e;
        } finally { c.setAutoCommit(true); }
    }

    // 6. Batch processing with addBatch() and executeBatch().
    public static void batch(Connection c) throws SQLException {
        String sql="INSERT INTO students(name,email,age,course,marks) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps=c.prepareStatement(sql)) {
            add(ps,"Alice","alice@mail.com",20,"Java",88);
            add(ps,"Bob","bob@mail.com",22,"JDBC",91);
            add(ps,"Charlie","charlie@mail.com",21,"DBMS",84);
            System.out.println("Inserted "+ps.executeBatch().length+" records.");
        }
    }
    private static void add(PreparedStatement ps,String n,String e,int a,String course,double marks) throws SQLException {
        ps.setString(1,n); ps.setString(2,e); ps.setInt(3,a);
        ps.setString(4,course); ps.setDouble(5,marks); ps.addBatch();
    }

    public static void metadata(Connection c) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("SELECT * FROM students");
             ResultSet rs=ps.executeQuery()) {
            ResultSetMetaData md=rs.getMetaData();
            for(int i=1;i<=md.getColumnCount();i++)
                System.out.println(md.getColumnName(i)+" : "+md.getColumnTypeName(i));
        }
    }
}
