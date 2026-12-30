package railway.gui;

import railway.booking.BookingService;
import railway.customer.CustomerService;
import railway.model.Booking;
import railway.model.Customer;
import railway.model.PassengerType;
import railway.model.RailCard;
import railway.model.Train;
import railway.model.TripType;
import railway.pricing.CouponService;
import railway.pricing.PriceCalculator;
import railway.search.TrainSearch;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Swing GUI of the portal with three tabs: search and book, my reservations, customer profile.
 * It only reads the input and calls the services; all rules are in the service classes.
 * Run {@link #main} to start the application.
 */
public class RailwayApp extends JFrame {

    static final List<Train> TRAINS = List.of(
            new Train("T101", "Plovdiv", 715, 12),
            new Train("T103", "Plovdiv", 1140, 12),
            new Train("T105", "Plovdiv", 1720, 12),
            new Train("T201", "Varna", 650, 30),
            new Train("T203", "Varna", 1310, 30),
            new Train("T205", "Varna", 2145, 30),
            new Train("T301", "Burgas", 830, 28),
            new Train("T303", "Burgas", 1555, 28));

    private final CustomerService customerService = new CustomerService();
    private final CouponService couponService = new CouponService();
    private final PriceCalculator priceCalculator = new PriceCalculator();
    private final BookingService bookingService =
            new BookingService(customerService, couponService, priceCalculator);
    private final TrainSearch trainSearch = new TrainSearch();

    private final JComboBox<Customer> customerBox = new JComboBox<>();
    private final JLabel message = new JLabel(" ");

    private final JComboBox<String> destinationBox = new JComboBox<>(new String[]{"Plovdiv", "Varna", "Burgas"});
    private final JTextField timeField = new JTextField("08:00", 5);
    private final DefaultListModel<Train> trainModel = new DefaultListModel<>();
    private final JList<Train> trainList = new JList<>(trainModel);
    private final JComboBox<TripType> tripBox = new JComboBox<>(TripType.values());
    private final JTextField couponField = new JTextField(8);

    private final DefaultListModel<Booking> bookingModel = new DefaultListModel<>();
    private final JList<Booking> bookingList = new JList<>(bookingModel);

    private final JTextField nameField = new JTextField(12);
    private final JTextField emailField = new JTextField(14);
    private final JTextField ageField = new JTextField(4);
    private final JComboBox<PassengerType> typeBox = new JComboBox<>(PassengerType.values());
    private final JComboBox<RailCard> cardBox = new JComboBox<>(RailCard.values());

    public RailwayApp() {
        super("Railway Ticketing Portal");
        addDemoData();

        customerBox.setRenderer(textRenderer(c -> c.id() + " " + c.name() + " (" + c.age() + ", "
                + c.passengerType() + ", " + c.railCard() + ")"));
        trainList.setCellRenderer(textRenderer(t -> String.format("%s  Sofia -> %s  %02d:%02d  %.2f EUR",
                t.id(), t.destination(), t.departure() / 100, t.departure() % 100, t.baseFare())));
        customerBox.addActionListener(e -> { refreshBookings(); fillCustomerForm(); });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Customer:"));
        top.add(customerBox);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Search and book", bookPanel());
        tabs.add("My reservations", reservationsPanel());
        tabs.add("Customer profile", customerPanel());

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        setSize(720, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        fillCustomerForm();
    }

    private JPanel bookPanel() {
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Destination:"));
        search.add(destinationBox);
        search.add(new JLabel("Departure after (HH:MM):"));
        search.add(timeField);
        search.add(button("Search", this::search));

        JPanel book = new JPanel(new FlowLayout(FlowLayout.LEFT));
        book.add(new JLabel("Trip:"));
        book.add(tripBox);
        book.add(new JLabel("Coupon:"));
        book.add(couponField);
        book.add(button("Book", this::book));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(search, BorderLayout.NORTH);
        panel.add(new JScrollPane(trainList), BorderLayout.CENTER);
        panel.add(book, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel reservationsPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(button("Modify (selected train and trip from the first tab)", this::modify));
        buttons.add(button("Cancel", this::cancel));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(bookingList), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel customerPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Name:"));          form.add(nameField);
        form.add(new JLabel("Email:"));         form.add(emailField);
        form.add(new JLabel("Age:"));           form.add(ageField);
        form.add(new JLabel("Passenger type:")); form.add(typeBox);
        form.add(new JLabel("Rail card:"));     form.add(cardBox);
        form.add(button("Add new customer", this::addCustomer));
        form.add(button("Save changes", this::editCustomer));

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(form);
        return panel;
    }

    // ---------- button actions: read the input, call a service, show the result ----------

    private void search() {
        int time = Integer.parseInt(timeField.getText().trim().replace(":", ""));
        List<Train> found = trainSearch.search(TRAINS, (String) destinationBox.getSelectedItem(), time);
        trainModel.clear();
        found.forEach(trainModel::addElement);
        ok(found.isEmpty() ? "No trains found." : found.size() + " train(s) found.");
    }

    private void book() {
        Booking booking = bookingService.book(selectedCustomer().id(), trainList.getSelectedValue(),
                (TripType) tripBox.getSelectedItem(), couponField.getText());
        refreshBookings();
        ok("Booked: " + booking);
    }

    private void modify() {
        Booking booking = bookingService.modify(selectedBookingNumber(), trainList.getSelectedValue(),
                (TripType) tripBox.getSelectedItem());
        refreshBookings();
        ok("Modified: " + booking);
    }

    private void cancel() {
        Booking booking = bookingService.cancel(selectedBookingNumber());
        refreshBookings();
        ok("Cancelled: " + booking);
    }

    private void addCustomer() {
        Customer customer = customerService.addCustomer(nameField.getText(), emailField.getText(),
                Integer.parseInt(ageField.getText().trim()), (PassengerType) typeBox.getSelectedItem(),
                (RailCard) cardBox.getSelectedItem());
        customerBox.addItem(customer);
        customerBox.setSelectedItem(customer);
        ok("Customer added: " + customer.id());
    }

    private void editCustomer() {
        Customer edited = customerService.editCustomer(selectedCustomer().id(), nameField.getText(),
                emailField.getText(), Integer.parseInt(ageField.getText().trim()),
                (PassengerType) typeBox.getSelectedItem(), (RailCard) cardBox.getSelectedItem());
        int index = customerBox.getSelectedIndex();
        customerBox.removeItemAt(index);
        customerBox.insertItemAt(edited, index);
        customerBox.setSelectedIndex(index);
        ok("Customer saved: " + edited.id());
    }

    // ---------- helpers ----------

    /** The same start data as in the test plan (Lab 7, section 3.1). */
    private void addDemoData() {
        customerBox.addItem(customerService.addCustomer("Ivan", "ivan@mail.bg", 30, PassengerType.ADULT, RailCard.NONE));
        customerBox.addItem(customerService.addCustomer("Maria", "maria@mail.bg", 20, PassengerType.STUDENT, RailCard.NONE));
        customerBox.addItem(customerService.addCustomer("Petar", "petar@mail.bg", 70, PassengerType.ADULT, RailCard.OVER_60));
        customerBox.addItem(customerService.addCustomer("Ani", "ani@mail.bg", 10, PassengerType.ADULT, RailCard.FAMILY));
        couponService.addCoupon("SUMMER10", 0.10);
    }

    private Customer selectedCustomer() {
        return (Customer) customerBox.getSelectedItem();
    }

    private String selectedBookingNumber() {
        Booking booking = bookingList.getSelectedValue();
        if (booking == null) {
            throw new IllegalArgumentException("Please select a reservation");
        }
        return booking.getNumber();
    }

    private void refreshBookings() {
        bookingModel.clear();
        bookingService.getBookings(selectedCustomer().id()).forEach(bookingModel::addElement);
    }

    private void fillCustomerForm() {
        Customer c = selectedCustomer();
        nameField.setText(c.name());
        emailField.setText(c.email());
        ageField.setText(String.valueOf(c.age()));
        typeBox.setSelectedItem(c.passengerType());
        cardBox.setSelectedItem(c.railCard());
    }

    /** Every button shows the error message in red instead of crashing. */
    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try {
                action.run();
            } catch (NumberFormatException ex) {
                error("Please enter a number (time HH:MM, age).");
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        return button;
    }

    private void ok(String text) {
        message.setForeground(new Color(0, 120, 0));
        message.setText(text);
    }

    private void error(String text) {
        message.setForeground(Color.RED);
        message.setText("Error: " + text);
    }

    private static <T> ListCellRenderer<T> textRenderer(java.util.function.Function<T, String> toText) {
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        return (list, value, index, selected, focus) -> renderer.getListCellRendererComponent(
                list, value == null ? "" : toText.apply(value), index, selected, focus);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RailwayApp().setVisible(true));
    }
}
