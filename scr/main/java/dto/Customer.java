package dto;

public class Customer {
    private String customerId;
    private String name;
    private String contact;
    private String regDate;

    public Customer(String customerId, String name, String contact, String regDate) {
        this.customerId = customerId;
        this.name = name;
        this.contact = contact;
        this.regDate = regDate;
    }

    public String getCustomerId() { 
        return customerId; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public String getContact() { 
        return contact; 
    }
    
    public String getRegDate() { 
        return regDate; 
    }
}