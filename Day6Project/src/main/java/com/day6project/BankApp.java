package com.day6project;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.Scanner;

public class BankApp {
    private static final Scanner IN=new Scanner(System.in);
    private static final AccountDAO DAO=new AccountDAO();
    private static final TransactionDAO TXN=new TransactionDAO();

    public static void main(String[] args) {
        boolean run=true;
        while(run) {
            menu();
            int choice=readInt("Choice: ");
            try {
                switch(choice) {
                    case 1 -> create();
                    case 2 -> DAO.deposit(readInt("Account ID: "),readAmount("Deposit amount: "));
                    case 3 -> DAO.withdraw(readInt("Account ID: "),readAmount("Withdraw amount: "));
                    case 4 -> DAO.transfer(readInt("From account: "),readInt("To account: "),readAmount("Amount: "));
                    case 5 -> DAO.showAccount(readInt("Account ID: "));
                    case 6 -> DAO.showAll();
                    case 7 -> TXN.miniStatement(readInt("Account ID: "));
                    case 8 -> batchCreate();
                    case 9 -> {
                        DAO.updateWithResultSet(readInt("Account ID: "),readZeroAmount("New balance: "));
                        System.out.println("Balance updated.");
                    }
                    case 10 -> run=false;
                    default -> System.out.println("Choose 1 to 10.");
                }
            } catch(BankingException e) { System.out.println("Banking error: "+e.getMessage()); }
              catch(SQLException e) { sqlError(e); }
        }
        System.out.println("Thank you for using the Bank Management System.");
    }

    private static void menu() {
        System.out.println("\n===== BANK ACCOUNT MANAGEMENT SYSTEM =====");
        System.out.println("1 Create Account       2 Deposit Money");
        System.out.println("3 Withdraw Money       4 Fund Transfer");
        System.out.println("5 View Account         6 View All Accounts");
        System.out.println("7 Mini Statement       8 Batch Create Accounts");
        System.out.println("9 Update Balance (Updatable ResultSet)");
        System.out.println("10 Exit");
    }

    private static void create() throws SQLException {
        String name=readText("Account holder: ");
        String email=readText("Email (optional): ");
        String type=readType();
        BigDecimal opening=readZeroAmount("Opening balance: ");
        System.out.println("Account created. ID: "+DAO.create(name,email,type,opening));
    }

    private static void batchCreate() throws SQLException {
        int count=readInt("Number of accounts (1-50): ");
        if(count<1||count>50) { System.out.println("Enter 1 to 50."); return; }
        List<Account> list=new ArrayList<>();
        for(int i=0;i<count;i++) {
            System.out.println("Account "+(i+1));
            list.add(new Account(0,readText("Holder: "),readText("Email (optional): "),
                    readZeroAmount("Opening balance: "),readType(),java.sql.Date.valueOf(LocalDate.now())));
        }
        DAO.batchCreate(list);
        System.out.println("Batch account creation completed.");
    }

    private static String readType() {
        while(true) {
            String type=readText("Type (Savings/Current): ");
            if(type.equalsIgnoreCase("savings")) return "Savings";
            if(type.equalsIgnoreCase("current")) return "Current";
            System.out.println("Enter Savings or Current.");
        }
    }
    private static String readText(String p) { System.out.print(p); return IN.nextLine().trim(); }
    private static int readInt(String p) {
        while(true) try { return Integer.parseInt(readText(p)); }
        catch(NumberFormatException e) { System.out.println("Enter a whole number."); }
    }
    private static BigDecimal readAmount(String p) {
        while(true) try {
            BigDecimal n=new BigDecimal(readText(p));
            if(n.signum()>0) return n;
            System.out.println("Amount must be greater than zero.");
        } catch(NumberFormatException e) { System.out.println("Enter a valid amount."); }
    }
    private static BigDecimal readZeroAmount(String p) {
        while(true) try {
            BigDecimal n=new BigDecimal(readText(p));
            if(n.signum()>=0) return n;
            System.out.println("Amount cannot be negative.");
        } catch(NumberFormatException e) { System.out.println("Enter a valid amount."); }
    }
    private static void sqlError(SQLException e) {
        System.out.println("Error Code: "+e.getErrorCode());
        System.out.println("SQL State : "+e.getSQLState());
        System.out.println("Message   : "+e.getMessage());
        for(SQLException n=e.getNextException();n!=null;n=n.getNextException())
            System.out.println("Next error: "+n.getMessage());
    }
}
