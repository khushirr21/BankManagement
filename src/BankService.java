
import java.sql.*;

public class BankService {

    private Connection con;

    public BankService(Connection con) {
        this.con = con;
    }
    //0 create Customer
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




    // 1. Create Account
    public void createAccount(Account account) {

        String sql = "INSERT INTO account " +
                "(customer_id, account_number, account_type, balance) " +
                "VALUES (?, ?, ?, ?)";

        try {
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountNumber());
            ps.setString(3, account.getAccountType());
            ps.setDouble(4, account.getBalance());

            ps.executeUpdate();

            System.out.println("Account created successfully.");

        } catch (SQLException e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
    }


    // 2. Deposit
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


    // 3. Withdraw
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


    // 4. Check Balance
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


    // 5. Transaction History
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
}