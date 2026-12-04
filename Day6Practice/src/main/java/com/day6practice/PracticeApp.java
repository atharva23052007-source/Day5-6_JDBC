package com.day6practice;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class PracticeApp {
    private static final Scanner IN=new Scanner(System.in);
    public static void main(String[] args) {
        try (Connection c=DBConnection.getConnection()) {
            StudentDAO dao=new StudentDAO(c);
            boolean run=true;
            while(run) {
                System.out.println("\n===== DAY 6 JDBC PRACTICE =====");
                System.out.println("1 Add Student (DAO)  2 View Students (DAO)");
                System.out.println("3 Batch Insert  4 PreparedStatement Update");
                System.out.println("5 Updatable ResultSet  6 ResultSetMetaData");
                System.out.println("7 SQLWarning / SQLException  8 Transaction + Savepoint");
                System.out.println("9 JDBC Data Types  10 Exit");
                int choice=number("Choice: ");
                try {
                    switch(choice) {
                        case 1 -> dao.add(new Student(text("Name: "),text("Email: "),number("Age: "),
                                text("Course: "),decimal("Marks: ")));
                        case 2 -> dao.findAll().forEach(s -> System.out.println(
                                s.getName()+" | "+s.getEmail()+" | "+s.getCourse()+" | "+s.getMarks()));
                        case 3 -> JdbcExamples.batch(c);
                        case 4 -> JdbcExamples.queryAndUpdate(c);
                        case 5 -> JdbcExamples.updatableResultSet(c);
                        case 6 -> JdbcExamples.metadata(c);
                        case 7 -> JdbcExamples.exceptionAndWarning(c);
                        case 8 -> JdbcExamples.transaction(c,number("From ID: "),number("To ID: "),
                                new BigDecimal(text("Amount: ")));
                        case 9 -> JdbcExamples.dataTypes(c);
                        case 10 -> run=false;
                        default -> System.out.println("Choose 1 to 10.");
                    }
                } catch(SQLException e) { showError(e); }
            }
        } catch(SQLException e) { showError(e); System.out.println("Check MySQL and DBConnection credentials."); }
        System.out.println("Practice ended.");
    }
    private static String text(String p) { System.out.print(p); return IN.nextLine().trim(); }
    private static int number(String p) {
        while(true) try { return Integer.parseInt(text(p)); }
        catch(NumberFormatException e) { System.out.println("Enter a whole number."); }
    }
    private static double decimal(String p) {
        while(true) try { return Double.parseDouble(text(p)); }
        catch(NumberFormatException e) { System.out.println("Enter a valid number."); }
    }
    private static void showError(SQLException e) {
        System.out.println("SQL Error "+e.getErrorCode()+" | "+e.getSQLState()+" | "+e.getMessage());
    }
}
