public class Account {

    private int customerId;
    private String accountType;
    private double balance;

    // Constructor
    public Account(int customerId,
                   String accountType, double balance) {

        this.customerId = customerId;

        this.accountType = accountType;
        this.balance = balance;
    }

    // Getters
    public int getCustomerId() {
        return customerId;
    }

    public String getAccountType() {
        return accountType;
    }

    public double getBalance() {
        return balance;
    }

    // Setter for balance
    public void setBalance(double balance) {
        this.balance = balance;
    }
}