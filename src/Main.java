import java.sql.Connection;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            // Create database connection
            Connection con = DBConnection.getConnection();

            // Create BankService object
            BankService bank = new BankService(con);

            System.out.println("1. Create Customer");
            System.out.println("2. Create Account");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Check Balance");
            System.out.println("6. Transaction History");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            if (choice == 1) {

                System.out.print("Customer ID: ");
                int customerId = sc.nextInt();

                System.out.print("Name: ");
                String name = sc.next();

                System.out.print("Phone: ");
                String phone = sc.next();

                System.out.print("Email: ");
                String email = sc.next();

                Customer customer = new Customer(
                        customerId,
                        name,
                        phone,
                        email
                );

                bank.createCustomer(customer);
            }

            else if (choice == 2) {

                System.out.print("Customer ID: ");
                int customerId = sc.nextInt();

                System.out.print("Account Number: ");
                String accountNumber = sc.next();

                System.out.print("Account Type: ");
                String accountType = sc.next();

                System.out.print("Initial Balance: ");
                double balance = sc.nextDouble();

                Account account = new Account(
                        customerId,
                        accountNumber,
                        accountType,
                        balance
                );

                bank.createAccount(account);
            }

            else if (choice == 3) {

                System.out.print("Account Number: ");
                String accountNumber = sc.next();

                System.out.print("Amount: ");
                double amount = sc.nextDouble();

                bank.deposit(accountNumber, amount);
            }

            else if (choice == 4) {

                System.out.print("Account Number: ");
                String accountNumber = sc.next();

                System.out.print("Amount: ");
                double amount = sc.nextDouble();

                bank.withdraw(accountNumber, amount);
            }

            else if (choice == 5) {

                System.out.print("Account Number: ");
                String accountNumber = sc.next();

                bank.checkBalance(accountNumber);
            }

            else if (choice == 6) {

                System.out.print("Account Number: ");
                String accountNumber = sc.next();

                bank.getTransactionHistory(accountNumber);
            }

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }

        sc.close();
    }
}