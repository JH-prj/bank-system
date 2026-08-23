package dto;

public class Transaction {
    private String transactionId;
    private String targetAccount;
    private String type; 
    private long amount;
    private String counterpartyAccount;
    private String time;

    public Transaction(String transactionId, String targetAccount, String type, long amount, String counterpartyAccount, String time) {
        this.transactionId = transactionId;
        this.targetAccount = targetAccount;
        this.type = type;
        this.amount = amount;
        this.counterpartyAccount = counterpartyAccount;
        this.time = time;
    }

    public String getTransactionId() { 
        return transactionId; 
    }
    
    public String getTargetAccount() { 
        return targetAccount; 
    }
    
    public String getType() { 
        return type; 
    }
    
    public long getAmount() { 
        return amount; 
    }
    
    public String getCounterpartyAccount() { 
        return counterpartyAccount; 
    }
    
    public String getTime() { 
        return time; 
    }
}