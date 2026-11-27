
import java.sql.*;

public class BankService {

    private Connection con;

    public BankService(Connection con) {
        this.con = con;
    }
    //1 create Customer
    public void createCustomer(Customer customer) {

        String sql = "INSERT INTO Customer (customer_id, name, phone, email) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customer.getCustomerId());
            ps.setString(2, customer.getName());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getEmail());

            ps.executeUpdate();

            System.out.println("Customer created successfully.");

        } catch (SQLException e) {

            System.out.println("Error creating customer: " + e.getMessage());
        }
    }




    // 2. Create Account
    public void createAccount(Account account) {

        String sql = "INSERT INTO account " +
                "(customer_id, account_type, balance) " +
                "VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS)) {


            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountType());
            ps.setDouble(3, account.getBalance());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    int accountNo = rs.getInt(1);
                    System.out.println("Account created successfully.");
                    System.out.println("Your Account Number is: " + accountNo);
                }
            }

        }
           catch (SQLException e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
    }


    // 3. Deposit
    public void deposit(String accountNumber, double amount) {

        String sql =
                "UPDATE account " +
                        "SET balance = balance + ? " +
                        "WHERE account_number = ?";

        try {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setDouble(1, amount);
            ps.setString(2, accountNumber);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                // Record transaction
                String transactionSQL =
                        "INSERT INTO Transactions " +
                                "(account_number, transaction_type, amount) " +
                                "VALUES (?, ?, ?)";

                PreparedStatement ps2 =
                        con.prepareStatement(transactionSQL);

                ps2.setString(1, accountNumber);
                ps2.setString(2, "DEPOSIT");
                ps2.setDouble(3, amount);

                ps2.executeUpdate();

                System.out.println("Deposit successful.");

            } else {
                System.out.println("Account not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error during deposit: "
                    + e.getMessage());
        }
    }


    // 4. Withdraw
    public void withdraw(String accountNumber, double amount) {

        String checkSQL =
                "SELECT balance FROM account " +
                        "WHERE account_number = ?";

        try {

            PreparedStatement check =
                    con.prepareStatement(checkSQL);

            check.setString(1, accountNumber);

            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                System.out.println("Account not found.");
                return;
            }

            double balance = rs.getDouble("balance");

            if (balance < amount) {
                System.out.println("Insufficient balance.");
                return;
            }

            String updateSQL =
                    "UPDATE account " +
                            "SET balance = balance - ? " +
                            "WHERE account_number = ?";

            PreparedStatement ps =
                    con.prepareStatement(updateSQL);

            ps.setDouble(1, amount);
            ps.setString(2, accountNumber);

            ps.executeUpdate();


            // Record transaction
            String transactionSQL =
                    "INSERT INTO Transactions " +
                            "(account_number, transaction_type, amount) " +
                            "VALUES (?, ?, ?)";

            PreparedStatement ps2 =
                    con.prepareStatement(transactionSQL);

            ps2.setString(1, accountNumber);
            ps2.setString(2, "WITHDRAW");
            ps2.setDouble(3, amount);

            ps2.executeUpdate();

            System.out.println("Withdrawal successful.");

        } catch (SQLException e) {
            System.out.println("Error during withdrawal: "
                    + e.getMessage());
        }
    }


    // 5. Check Balance
    public void checkBalance(String accountNumber) {

        String sql =
                "SELECT balance FROM account " +
                        "WHERE account_number = ?";

        try {

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, accountNumber);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                double balance =
                        rs.getDouble("balance");

                System.out.println(
                        "Balance: " + balance
                );

            } else {
                System.out.println("Account not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error checking balance: "
                    + e.getMessage());
        }
    }


    // 6. Transaction History
    public void getTransactionHistory(String accountNumber) {

        String sql =
                "SELECT transaction_type, amount " +
                        "FROM Transactions " +
                        "WHERE account_number = ?";

        try {

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, accountNumber);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                String type =
                        rs.getString("transaction_type");

                double amount =
                        rs.getDouble("amount");

                System.out.println(
                        type + " : " + amount
                );
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error fetching transaction history: "
                            + e.getMessage()
            );
        }
    }


    //7. transfer money A -> B
    public void transferMoney(int senderAccount, int receiverAccount, double amount) {

        if (senderAccount == receiverAccount) {
            System.out.println("Sender and receiver accounts cannot be the same.");
            return;
        }

        if (amount <= 0) {
            System.out.println("Transfer amount must be greater than 0.");
            return;
        }

        String checkSql = "SELECT balance FROM Account WHERE account_number = ?";

        String deductSql = "UPDATE Account " +
                "SET balance = balance - ? " +
                "WHERE account_number = ? AND balance >= ?";

        String addSql = "UPDATE Account " +
                "SET balance = balance + ? " +
                "WHERE account_number = ?";

        String transactionSql = "INSERT INTO Transactions " +
                "(account_number, transaction_type, amount) " +
                "VALUES (?, ?, ?)";

        try {
            con.setAutoCommit(false);

            // Check sender and receiver exist
            PreparedStatement check = con.prepareStatement(checkSql);

            check.setInt(1, senderAccount);
            ResultSet senderRs = check.executeQuery();

            if (!senderRs.next()) { // whether sender;s acc exists or not
                System.out.println("Sender account does not exist.");
                con.rollback();
                return;
            }

            double senderBalance = senderRs.getDouble("balance");
            //give the value in balance col as double

            check.setInt(1, receiverAccount);// execute check query again for receiver's account
            ResultSet receiverRs = check.executeQuery();

            if (!receiverRs.next()) { //  if receivers acc does not exist
                System.out.println("Receiver account does not exist.");
                con.rollback(); // not necessary
                return;
            }

            // Check sufficient balance
            if (senderBalance < amount) {
                System.out.println("Insufficient balance.");
                con.rollback();
                return;
            }

            // Deduct from sender
            PreparedStatement deduct = con.prepareStatement(deductSql);
            deduct.setDouble(1, amount);
            deduct.setInt(2, senderAccount);
            deduct.setDouble(3, amount);

            int rowsUpdated = deduct.executeUpdate();

            if (rowsUpdated != 1) {
                con.rollback();
                System.out.println("Transfer failed.");
                return;
            }

            // Add to receiver
            PreparedStatement add = con.prepareStatement(addSql);
            add.setDouble(1, amount);
            add.setInt(2, receiverAccount);

            rowsUpdated = add.executeUpdate();// returns int --> no. of rows affected

            if (rowsUpdated != 1) {
                con.rollback();
                System.out.println("Transfer failed.");
                return;
            }

            // Record sender transaction
            PreparedStatement transaction = con.prepareStatement(transactionSql);

            transaction.setInt(1, senderAccount);
            transaction.setString(2, "TRANSFER_SENT");
            transaction.setDouble(3, amount);
            transaction.executeUpdate();

            // Record receiver transaction
            transaction.setInt(1, receiverAccount);
            transaction.setString(2, "TRANSFER_RECEIVED");
            transaction.setDouble(3, amount);
            transaction.executeUpdate();

            // Everything succeeded
            con.commit();

            System.out.println("Money transferred successfully.");
            System.out.println("Amount: " + amount);
            System.out.println("From Account: " + senderAccount);
            System.out.println("To Account: " + receiverAccount);

        } catch (SQLException e) {

            try {
                con.rollback();
            } catch (SQLException rollbackError) {
                System.out.println("Rollback failed: " + rollbackError.getMessage());
            }

            System.out.println("Transfer failed: " + e.getMessage());

        } finally {

            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Could not reset auto-commit: " + e.getMessage());
            }
        }
    }
}