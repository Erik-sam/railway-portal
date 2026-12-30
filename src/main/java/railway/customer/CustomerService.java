package railway.customer;

import railway.model.Customer;
import railway.model.PassengerType;
import railway.model.RailCard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Add, edit and view customer profiles (FR12). Wrong input is rejected with a clear message. */
public class CustomerService {

    private final Map<String, Customer> customers = new LinkedHashMap<>();

    public Customer addCustomer(String name, String email, int age, PassengerType type, RailCard card) {
        validate(name, email, age);
        String id = "C-" + (customers.size() + 1);
        Customer customer = new Customer(id, name, email, age, type, card);
        customers.put(id, customer);
        return customer;
    }

    public Customer editCustomer(String id, String name, String email, int age, PassengerType type, RailCard card) {
        getCustomer(id);
        validate(name, email, age);
        Customer edited = new Customer(id, name, email, age, type, card);
        customers.put(id, edited);
        return edited;
    }

    public Customer getCustomer(String id) {
        Customer customer = customers.get(id);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found: " + id);
        }
        return customer;
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    private void validate(String name, String email, int age) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        if (age < 0) {
            throw new IllegalArgumentException("Invalid age: " + age);
        }
    }
}
