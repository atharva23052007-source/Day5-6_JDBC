package com.campusledger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Scanner;

/**
 * CampusLedger - a menu-driven JDBC student record manager.
 * All SQL operations use PreparedStatement and all JDBC resources
 * are managed with try-with-resources.
 */
public class StudentDB {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ", 1, 7);

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> displayMetadata();
                case 7 -> {
                    running = false;
                    System.out.println("\n  Session closed. Keep learning, keep building.\n");
                }
                default -> System.out.println("  Please choose a listed option.");
            }
            if (running) {
                System.out.println("\n  Press Enter to return to the menu...");
                INPUT.nextLine();
            }
        }
    }

    private static void printBanner() {
        System.out.println();
        System.out.println("  +--------------------------------------------------+");
        System.out.println("  |               CAMPUS LEDGER  /  JDBC             |");
        System.out.println("  |          Student Records • MySQL Edition        |");
        System.out.println("  +--------------------------------------------------+");
    }

    private static void printMenu() {
        System.out.println("\n  ================= CONTROL DESK =================");
        System.out.println("   1. Add new student");
        System.out.println("   2. View all students");
        System.out.println("   3. Search student (ID / name)");
        System.out.println("   4. Update student details");
        System.out.println("   5. Delete student");
        System.out.println("   6. Display table metadata");
        System.out.println("   7. Exit");
        System.out.println("  ================================================");
    }

    private static void addStudent() {
        System.out.println("\n  [ NEW STUDENT ENTRY ]");
        String name = readRequiredText("  Full name: ", 100);
        String email = readEmail("  Email: ");
        int age = readInt("  Age: ", 1, 120);
        String course = readRequiredText("  Course: ", 50);
        double marks = readDouble("  Marks (0-100): ", 0, 100);

        String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql,
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);

            int affected = ps.executeUpdate();
            if (affected == 1) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        System.out.println("  Student saved. Ledger ID: " + keys.getInt(1));
                    } else {
                        System.out.println("  Student saved successfully.");
                    }
                }
            } else {
                System.out.println("  No record was inserted.");
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void viewAllStudents() {
        System.out.println("\n  [ STUDENT REGISTER ]");
        String sql = "SELECT id, name, email, age, course, marks FROM students ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            printResultTable(rs);
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void searchStudent() {
        System.out.println("\n  [ FIND A RECORD ]");
        System.out.println("   1. Search by student ID");
        System.out.println("   2. Search by name (partial match allowed)");
        int mode = readInt("  Search mode: ", 1, 2);

        String sql;
        try (Connection con = DBConnection.getConnection()) {
            if (mode == 1) {
                sql = "SELECT id, name, email, age, course, marks FROM students WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, readInt("  Student ID: ", 1, Integer.MAX_VALUE));
                    try (ResultSet rs = ps.executeQuery()) {
                        printResultTable(rs);
                    }
                }
            } else {
                sql = "SELECT id, name, email, age, course, marks FROM students WHERE name LIKE ? ORDER BY name";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    String term = readRequiredText("  Name contains: ", 100);
                    ps.setString(1, "%" + term + "%");
                    try (ResultSet rs = ps.executeQuery()) {
                        printResultTable(rs);
                    }
                }
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void updateStudent() {
        System.out.println("\n  [ UPDATE RECORD ]");
        int id = readInt("  Student ID to update: ", 1, Integer.MAX_VALUE);
        System.out.println("   1. Name");
        System.out.println("   2. Email");
        System.out.println("   3. Age");
        System.out.println("   4. Course");
        System.out.println("   5. Marks");
        int field = readInt("  Field to change: ", 1, 5);

        String sql;
        Object value;
        switch (field) {
            case 1 -> {
                sql = "UPDATE students SET name = ? WHERE id = ?";
                value = readRequiredText("  New name: ", 100);
            }
            case 2 -> {
                sql = "UPDATE students SET email = ? WHERE id = ?";
                value = readEmail("  New email: ");
            }
            case 3 -> {
                sql = "UPDATE students SET age = ? WHERE id = ?";
                value = readInt("  New age: ", 1, 120);
            }
            case 4 -> {
                sql = "UPDATE students SET course = ? WHERE id = ?";
                value = readRequiredText("  New course: ", 50);
            }
            case 5 -> {
                sql = "UPDATE students SET marks = ? WHERE id = ?";
                value = readDouble("  New marks (0-100): ", 0, 100);
            }
            default -> {
                System.out.println("  Invalid field.");
                return;
            }
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (value instanceof Integer number) {
                ps.setInt(1, number);
            } else if (value instanceof Double number) {
                ps.setDouble(1, number);
            } else {
                ps.setString(1, (String) value);
            }
            ps.setInt(2, id);

            int affected = ps.executeUpdate();
            System.out.println(affected == 1
                    ? "  Record " + id + " updated successfully."
                    : "  No student found with ID " + id + ".");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void deleteStudent() {
        System.out.println("\n  [ REMOVE RECORD ]");
        int id = readInt("  Student ID to delete: ", 1, Integer.MAX_VALUE);
        String confirm = readRequiredText("  Confirm deletion? (yes/no): ", 3);

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Delete cancelled. No changes made.");
            return;
        }

        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            System.out.println(affected == 1
                    ? "  Student record deleted."
                    : "  No student found with ID " + id + ".");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void displayMetadata() {
        System.out.println("\n  [ TABLE BLUEPRINT / RESULTSET METADATA ]");
        String sql = "SELECT id, name, email, age, course, marks FROM students LIMIT 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            System.out.printf("  %-5s %-20s %-24s %-12s%n",
                    "NO.", "COLUMN", "SQL TYPE", "NULLABLE");
            System.out.println("  " + "-".repeat(65));
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                String nullable = meta.isNullable(i) == ResultSetMetaData.columnNoNulls
                        ? "NO" : "YES";
                System.out.printf("  %-5d %-20s %-24s %-12s%n",
                        i, meta.getColumnLabel(i), meta.getColumnTypeName(i), nullable);
            }
            System.out.println("\n  Metadata read dynamically from ResultSetMetaData.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void printResultTable(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columns = meta.getColumnCount();
        int[] widths = new int[columns];

        for (int i = 1; i <= columns; i++) {
            widths[i - 1] = Math.min(Math.max(meta.getColumnLabel(i).length(), 10), 22);
        }

        // Read rows once to calculate useful widths; retain values for printing.
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        while (rs.next()) {
            String[] row = new String[columns];
            for (int i = 1; i <= columns; i++) {
                String value = rs.getString(i);
                row[i - 1] = value == null ? "NULL" : value;
                widths[i - 1] = Math.min(Math.max(widths[i - 1],
                        Math.min(row[i - 1].length(), 22)), 22);
            }
            rows.add(row);
        }

        if (rows.isEmpty()) {
            System.out.println("  No matching student records found.");
            return;
        }

        printRule(widths);
        for (int i = 1; i <= columns; i++) {
            System.out.printf("  %-" + widths[i - 1] + "s |", meta.getColumnLabel(i));
        }
        System.out.println();
        printRule(widths);

        for (String[] row : rows) {
            for (int i = 0; i < columns; i++) {
                String value = row[i].length() > widths[i]
                        ? row[i].substring(0, widths[i] - 1) + "…"
                        : row[i];
                System.out.printf("  %-" + widths[i] + "s |", value);
            }
            System.out.println();
        }
        printRule(widths);
        System.out.println("  Records displayed: " + rows.size());
    }

    private static void printRule(int[] widths) {
        System.out.print("  ");
        for (int width : widths) {
            System.out.print("-".repeat(width + 2) + "+");
        }
        System.out.println();
    }

    private static String readRequiredText(String prompt, int maxLength) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (!value.isEmpty() && value.length() <= maxLength) {
                return value;
            }
            System.out.println("  Enter 1 to " + maxLength + " characters.");
        }
    }

    private static String readEmail(String prompt) {
        while (true) {
            String email = readRequiredText(prompt, 100);
            if (email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                return email;
            }
            System.out.println("  Enter a valid email, e.g. learner@example.com.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt with a friendly validation message.
            }
            System.out.println("  Enter a whole number between " + min + " and " + max + ".");
        }
    }

    private static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                double number = Double.parseDouble(value);
                if (Double.isFinite(number) && number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt with a friendly validation message.
            }
            System.out.println("  Enter a numeric value between " + min + " and " + max + ".");
        }
    }

    private static void showDatabaseError(SQLException e) {
        System.out.println("\n  DATABASE OPERATION FAILED");
        System.out.println("  Message: " + e.getMessage());
        System.out.println("  SQL state: " + e.getSQLState());
        if ("23000".equals(e.getSQLState())) {
            System.out.println("  Hint: A unique value may already exist (for example, email).");
        } else if ("08S01".equals(e.getSQLState()) || "08001".equals(e.getSQLState())) {
            System.out.println("  Hint: Check that MySQL is running and DB_URL is correct.");
        }
    }
}
