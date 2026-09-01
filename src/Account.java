public class Account {

    private int customerId;
    private String accountNumber;
    private String accountType;
    private double balance;

    // Constructor
    public Account(int customerId, String accountNumber,
                   String accountType, double balance) {

        this.customerId = customerId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
    }

    // Getters
    public int getCustomerId() {
        return customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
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