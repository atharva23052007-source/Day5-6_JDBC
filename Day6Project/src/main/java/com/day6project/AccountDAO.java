package com.day6project;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class AccountDAO {
    private final TransactionDAO transactions=new TransactionDAO();

    public int create(String holder,String email,String type,BigDecimal opening) throws SQLException {
        String sql="INSERT INTO accounts(account_holder,email,balance,account_type,created_date) VALUES(?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection();
            PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,holder);
            if(email.isBlank()) ps.setNull(2,Types.VARCHAR); else ps.setString(2,email);
            ps.setBigDecimal(3,opening); ps.setString(4,type); ps.setDate(5,Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
            try(ResultSet keys=ps.getGeneratedKeys()) {
                if(keys.next()) {
                    int id=keys.getInt(1);
                    if(opening.signum()>0) transactions.add(c,id,"CREDIT",opening,"Opening balance");
                    return id;
                }
            }
        }
        throw new SQLException("Account was not created.");
    }

    public void deposit(int id,BigDecimal amount) throws SQLException,BankingException {
        changeBalance(id,amount,true);
    }
    public void withdraw(int id,BigDecimal amount) throws SQLException,BankingException {
        changeBalance(id,amount,false);
    }

    private void changeBalance(int id,BigDecimal amount,boolean credit) throws SQLException,BankingException {
        validateAmount(amount);
        String sql=credit ? "UPDATE accounts SET balance=balance+? WHERE account_id=?"
                : "UPDATE accounts SET balance=balance-? WHERE account_id=? AND balance>=?";
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement ps=c.prepareStatement(sql)) {
                    ps.setBigDecimal(1,amount); ps.setInt(2,id);
                    if(!credit) ps.setBigDecimal(3,amount);
                    if(ps.executeUpdate()!=1) {
                        if(exists(c,id)) throw new BankingException("Insufficient balance.");
                        throw new BankingException("Account not found.");
                    }
                }
                transactions.add(c,id,credit?"CREDIT":"DEBIT",amount,credit?"Deposit":"Withdrawal");
                c.commit();
            } catch(SQLException|BankingException e) { c.rollback(); throw e; }
            finally { c.setAutoCommit(true); }
        }
    }

    // Debit, credit and both transaction records commit or roll back together.
    public void transfer(int from,int to,BigDecimal amount) throws SQLException,BankingException {
        validateAmount(amount);
        if(from==to) throw new BankingException("Use two different account IDs.");
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement ps=c.prepareStatement(
                        "UPDATE accounts SET balance=balance-? WHERE account_id=? AND balance>=?")) {
                    ps.setBigDecimal(1,amount); ps.setInt(2,from); ps.setBigDecimal(3,amount);
                    if(ps.executeUpdate()!=1) {
                        if(exists(c,from)) throw new BankingException("Insufficient balance.");
                        throw new BankingException("Source account not found.");
                    }
                }
                try(PreparedStatement ps=c.prepareStatement(
                        "UPDATE accounts SET balance=balance+? WHERE account_id=?")) {
                    ps.setBigDecimal(1,amount); ps.setInt(2,to);
                    if(ps.executeUpdate()!=1) throw new BankingException("Destination account not found.");
                }
                transactions.add(c,from,"DEBIT",amount,"Transfer to account "+to);
                transactions.add(c,to,"CREDIT",amount,"Transfer from account "+from);
                c.commit();
                System.out.println("Transfer successful.");
            } catch(SQLException|BankingException e) { c.rollback(); throw e; }
            finally { c.setAutoCommit(true); }
        }
    }

    public void showAccount(int id) throws SQLException {
        try(Connection c=DBConnection.getConnection();
            PreparedStatement ps=c.prepareStatement("SELECT * FROM accounts WHERE account_id=?")) {
            ps.setInt(1,id);
            try(ResultSet rs=ps.executeQuery()) {
                if(!rs.next()) { System.out.println("Account not found."); return; }
                System.out.println("Account ID   : "+rs.getInt("account_id"));
                System.out.println("Holder       : "+rs.getString("account_holder"));
                System.out.println("Email        : "+rs.getString("email"));
                System.out.println("Balance      : "+rs.getBigDecimal("balance"));
                System.out.println("Account Type : "+rs.getString("account_type"));
                System.out.println("Created Date : "+rs.getDate("created_date"));
            }
        }
    }

    public void showAll() throws SQLException {
        try(Connection c=DBConnection.getConnection();
            PreparedStatement ps=c.prepareStatement("SELECT * FROM accounts");
            ResultSet rs=ps.executeQuery()) {
            ResultSetMetaData md=rs.getMetaData();
            for(int i=1;i<=md.getColumnCount();i++) System.out.printf("%-20s",md.getColumnLabel(i));
            System.out.println();
            while(rs.next()) {
                for(int i=1;i<=md.getColumnCount();i++) {
                    String v=rs.getString(i); System.out.printf("%-20s",v==null?"NULL":v);
                }
                System.out.println();
            }
        }
    }

    public void batchCreate(List<Account> accounts) throws SQLException {
        String sql="INSERT INTO accounts(account_holder,email,balance,account_type,created_date) VALUES(?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            c.setAutoCommit(false);
            try {
                for(Account a:accounts) {
                    ps.setString(1,a.getHolder());
                    if(a.getEmail().isBlank()) ps.setNull(2,Types.VARCHAR); else ps.setString(2,a.getEmail());
                    ps.setBigDecimal(3,a.getBalance()); ps.setString(4,a.getType());
                    ps.setDate(5,a.getCreatedDate()); ps.addBatch();
                }
                ps.executeBatch(); c.commit();
            } catch(SQLException e) { c.rollback(); throw e; }
            finally { c.setAutoCommit(true); }
        }
    }

    // Bonus feature from the brief: direct update through an updatable ResultSet.
    public void updateWithResultSet(int id,BigDecimal balance) throws SQLException,BankingException {
        if(balance.signum()<0) throw new BankingException("Balance cannot be negative.");
        String sql="SELECT account_id,balance FROM accounts WHERE account_id=?";
        try(Connection c=DBConnection.getConnection();
            PreparedStatement ps=c.prepareStatement(sql,ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_UPDATABLE)) {
            ps.setInt(1,id);
            try(ResultSet rs=ps.executeQuery()) {
                if(!rs.next()) throw new BankingException("Account not found.");
                rs.updateBigDecimal("balance",balance); rs.updateRow();
            }
        }
    }

    private boolean exists(Connection c,int id) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("SELECT account_id FROM accounts WHERE account_id=?")) {
            ps.setInt(1,id);
            try(ResultSet rs=ps.executeQuery()) { return rs.next(); }
        }
    }
    private void validateAmount(BigDecimal amount) throws BankingException {
        if(amount==null||amount.signum()<=0) throw new BankingException("Amount must be greater than zero.");
    }
}
