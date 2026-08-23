package dto;

public class Account {
    private String accountId;
    private String owner;
    private long balance;
    private String status;
    private String createDate;

    public Account(String accountId, String owner, long balance, String status, String createDate) {
        this.accountId = accountId;
        this.owner = owner;
        this.balance = balance;
        this.status = status;
        this.createDate = createDate;
    }

    public String getAccountId() { 
        return accountId; 
    }
    
    public String getOwner() { 
        return owner; 
    }
    
    public long getBalance() { 
        return balance; 
    }
    
    public void setBalance(long balance) { 
        this.balance = balance; 
    }
    
    public String getStatus() { 
        return status; 
    }
    
    public String getCreateDate() { 
        return createDate; 
    }
}