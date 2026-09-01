public class Transaction {

    private int transactionId;
    private String accountNumber;
    private String transactionType;
    private double amount;

    // Constructor
    public Transaction(int transactionId,
                       String accountNumber,
                       String transactionType,
                       double amount) {

        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
    }

    // Getters
    public int getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }
}