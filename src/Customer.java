public class Customer {

    private int customerId;
    private String name;
    private String phone;
    private String email;

    // Constructor
    public Customer(int customerId, String name,
                    String phone, String email) {

        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Getters
    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}