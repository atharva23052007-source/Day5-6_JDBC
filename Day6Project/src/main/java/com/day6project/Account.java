package com.day6project;
import java.math.BigDecimal;
import java.sql.Date;
public class Account {
    private final int id;
    private final String holder,email,type;
    private final BigDecimal balance;
    private final Date createdDate;
    public Account(int id,String holder,String email,BigDecimal balance,String type,Date date) {
        this.id=id; this.holder=holder; this.email=email; this.balance=balance; this.type=type; this.createdDate=date;
    }
    public int getId(){return id;}
    public String getHolder(){return holder;}
    public String getEmail(){return email;}
    public BigDecimal getBalance(){return balance;}
    public String getType(){return type;}
    public Date getCreatedDate(){return createdDate;}
}
