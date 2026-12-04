package com.day6project;
import java.math.BigDecimal;
import java.sql.*;

public class TransactionDAO {
    // Uses the caller's connection so logs participate in the same transaction.
    public void add(Connection c,int accountId,String type,BigDecimal amount,String description) throws SQLException {
        String sql="INSERT INTO transactions(account_id,txn_type,amount,description) VALUES(?,?,?,?)";
        try(PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1,accountId); ps.setString(2,type); ps.setBigDecimal(3,amount);
            ps.setString(4,description); ps.executeUpdate();
        }
    }

    public void miniStatement(int accountId) throws SQLException {
        String sql="SELECT txn_id,txn_type,amount,txn_date,description FROM transactions "
                +"WHERE account_id=? ORDER BY txn_date DESC LIMIT 5";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1,accountId);
            try(ResultSet rs=ps.executeQuery()) {
                System.out.printf("%-8s %-10s %-12s %-22s %s%n","Txn ID","Type","Amount","Date","Description");
                while(rs.next()) System.out.printf("%-8d %-10s %-12s %-22s %s%n",
                        rs.getInt("txn_id"),rs.getString("txn_type"),rs.getBigDecimal("amount"),
                        rs.getTimestamp("txn_date"),rs.getString("description"));
            }
        }
    }
}
