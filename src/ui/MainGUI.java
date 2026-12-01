package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.AbstractTableModel;

import car.Car;
import car.CarInfoManager;
import car.Make;
import car.VehicleStatus;
import customer.Customer;
import customer.PurchaseType;
import payments.PaymentInfo;

/**
 * Main window for the dealership app.
 *
 * Layout:
 *   top row    : [Add] [Remove] [Customer] [Transactions]
 *   left panel : filters (type, year, status, mileage slider)
 *   center     : car table  MAKE | TYPE | YEAR | MILEAGE | STATUS
 *   bottom     : message bar (success / error feedback)
 *
 * Requirements covered: FR-1 add car, FR-2 remove car, FR-3 sell/rent/lease, FR-4 view details, FR-5 update car, FR-6 filter,
 * FR-7 update payment info, FR-8 estimate monthly payment, FR-9 transaction transcript, FR-10 add customer, FR-11 remove customer.
 * All data handling lives in CarInfoManager; this class only gathers input and shows results.
 */
public class MainGUI extends JFrame {
    private static final int MAX_MILEAGE = 200_000;
    private static final String ANY = "Any";

    private final CarInfoManager cm;

    private final CarTableModel tableModel = new CarTableModel();
    private final JTable carTable = new JTable(tableModel);

    private final JComboBox<Object> typeFilter = new JComboBox<>();
    private final JComboBox<Object> yearFilter = new JComboBox<>();
    private final JComboBox<Object> statusFilter = new JComboBox<>();
    private final JSlider mileageSlider = new JSlider(0, MAX_MILEAGE, MAX_MILEAGE);
    private final JLabel mileageLabel = new JLabel();

    private final JLabel messageBar = new JLabel(" ");

    public MainGUI(CarInfoManager cm) {
        super("Car Dealership Manager");
        this.cm = cm;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildTopButtons(), BorderLayout.NORTH);
        add(buildFilterPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildMessageBar(), BorderLayout.SOUTH);

        refreshYearChoices();
        applyFilters();

        setSize(950, 580);
        setLocationRelativeTo(null);
    }

    // ---------------- layout ----------------

    private JPanel buildTopButtons() {
        JButton addButton = new JButton("Add");
        JButton removeButton = new JButton("Remove");
        JButton customerButton = new JButton("Customer");
        JButton transactionsButton = new JButton("Transactions");

        addButton.addActionListener(e -> openAddCarForm());
        removeButton.addActionListener(e -> confirmRemoveCar());
        customerButton.addActionListener(e -> openCustomerWindow());
        transactionsButton.addActionListener(e -> openTransactionsWindow());

        JPanel panel = new JPanel(new GridLayout(1, 4, 16, 0));
        for (JButton b : new JButton[] {addButton, removeButton, customerButton, transactionsButton}) {
            b.setFont(b.getFont().deriveFont(Font.BOLD, 15f));
            b.setPreferredSize(new Dimension(160, 48));
            panel.add(b);
        }
        return panel;
    }

    private JPanel buildFilterPanel() {
        typeFilter.addItem(ANY);
        for (car.Type t : car.Type.values()) {
            typeFilter.addItem(t);
        }
        statusFilter.addItem(ANY);
        for (VehicleStatus s : VehicleStatus.values()) {
            statusFilter.addItem(s);
        }

        mileageSlider.setMajorTickSpacing(50_000);
        mileageSlider.setPaintTicks(true);
        updateMileageLabel();

        typeFilter.addActionListener(e -> applyFilters());
        yearFilter.addActionListener(e -> applyFilters());
        statusFilter.addActionListener(e -> applyFilters());
        mileageSlider.addChangeListener(e -> {
            updateMileageLabel();
            applyFilters();
        });

        JButton resetButton = new JButton("Reset filters");
        resetButton.addActionListener(e -> resetFilters());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY, 2), "Filter",
                TitledBorder.CENTER, TitledBorder.TOP));
        panel.setPreferredSize(new Dimension(190, 0));

        addLabeled(panel, "Type", typeFilter);
        addLabeled(panel, "Year", yearFilter);
        addLabeled(panel, "Sold / Rent", statusFilter);
        addLabeled(panel, "Mileage", mileageSlider);
        mileageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(mileageLabel);
        panel.add(Box.createVerticalStrut(12));
        resetButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(resetButton);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void addLabeled(JPanel panel, String text, JComponent field) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));
        panel.add(label);
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    private JComponent buildTablePanel() {
        carTable.setRowHeight(24);
        carTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        carTable.setAutoCreateRowSorter(true);
        carTable.getTableHeader().setFont(carTable.getTableHeader().getFont().deriveFont(Font.BOLD));
        carTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showCarDetails(getSelectedCar());
                }
            }
        });
        JScrollPane scroll = new JScrollPane(carTable);
        scroll.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        return scroll;
    }

    private JComponent buildMessageBar() {
        messageBar.setBorder(new EmptyBorder(6, 4, 6, 4));
        return messageBar;
    }

    // ---------------- filters (FR-6) ----------------

    private void applyFilters() {
        Object t = typeFilter.getSelectedItem();
        Object y = yearFilter.getSelectedItem();
        Object s = statusFilter.getSelectedItem();
        car.Type type = (t instanceof car.Type) ? (car.Type) t : null;
        int year = (y instanceof Integer) ? (Integer) y : -1;
        VehicleStatus status = (s instanceof VehicleStatus) ? (VehicleStatus) s : null;

        int maxMileage = mileageSlider.getValue() >= MAX_MILEAGE ? -1 : mileageSlider.getValue();

        // The backend does the filtering; the GUI only collects the choices and shows the results.
        displayCarResults(cm.filterCar(null, type, status, -1, year, maxMileage));
    }

    private void resetFilters() {
        typeFilter.setSelectedItem(ANY);
        yearFilter.setSelectedItem(ANY);
        statusFilter.setSelectedItem(ANY);
        mileageSlider.setValue(MAX_MILEAGE);
        applyFilters();
    }

    /** Rebuilds the year dropdown from the years of the cars in the fleet. */
    private void refreshYearChoices() {
        Object current = yearFilter.getSelectedItem();
        TreeSet<Integer> years = new TreeSet<>();
        for (Car c : cm.getCars()) {
            years.add(c.getYear());
        }
        yearFilter.removeAllItems();
        yearFilter.addItem(ANY);
        for (Integer yr : years.descendingSet()) {
            yearFilter.addItem(yr);
        }
        yearFilter.setSelectedItem(current instanceof Integer && years.contains(current) ? current : ANY);
    }

    private void updateMileageLabel() {
        int v = mileageSlider.getValue();
        mileageLabel.setText(v >= MAX_MILEAGE ? "Any mileage" : String.format("Up to %,d mi", v));
    }

    private void displayCarResults(List<Car> cars) {
        tableModel.setCars(cars);
        messageBar.setForeground(Color.DARK_GRAY);
        messageBar.setText(cars.size() + " of " + cm.getCars().size() + " cars shown");
    }

    private Car getSelectedCar() {
        int viewRow = carTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getCarAt(carTable.convertRowIndexToModel(viewRow));
    }

    private void refreshFleet() {
        refreshYearChoices();
        applyFilters();
    }

    // ---------------- car actions (FR-1, FR-2, FR-4, FR-5) ----------------

    /** Shows the car form. Returns a new Car, or null if cancelled or invalid. */
    private Car showCarForm(String title, Car existing) {
        JComboBox<Make> makeBox = new JComboBox<>(Make.values());
        JComboBox<car.Type> typeBox = new JComboBox<>(car.Type.values());
        JTextField yearField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField mileageField = new JTextField();
        JComboBox<VehicleStatus> statusBox = new JComboBox<>();
        // Make certain only valid status changes are allowed.
        for (VehicleStatus s : VehicleStatus.values()) {
                if (existing == null
                    || CarInfoManager.isAllowedStatusChange(existing.getStatus(), s)) {
                statusBox.addItem(s);
            }
        }

        if (existing != null) {
            makeBox.setSelectedItem(existing.getMake());
            typeBox.setSelectedItem(existing.getType());
            yearField.setText(String.valueOf(existing.getYear()));
            priceField.setText(String.valueOf(existing.getPrice()));
            mileageField.setText(String.valueOf(existing.getMileage()));
            statusBox.setSelectedItem(existing.getStatus());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Make"));
        form.add(makeBox);
        form.add(new JLabel("Type"));
        form.add(typeBox);
        form.add(new JLabel("Year"));
        form.add(yearField);
        form.add(new JLabel("Price ($)"));
        form.add(priceField);
        form.add(new JLabel("Mileage"));
        form.add(mileageField);
        if (existing != null) {
            form.add(new JLabel("Status"));
            form.add(statusBox);
        }

        int result = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        try {
            int year = Integer.parseInt(yearField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            int mileage = Integer.parseInt(mileageField.getText().trim());
            VehicleStatus status = existing == null
                    ? VehicleStatus.AVAILABLE : (VehicleStatus) statusBox.getSelectedItem();
            return new Car((Make) makeBox.getSelectedItem(), (car.Type) typeBox.getSelectedItem(),
                    year, price, mileage, status);
        } 
        catch (NumberFormatException ex) {
            showError("Year, price and mileage must be numbers.");
            return null;
        } 
        catch (IllegalArgumentException ex) {
            showError(ex.getMessage()); // Car validates its own fields
            return null;
        }
    }

    private void openAddCarForm() {
        Car car = showCarForm("Add Car", null);
        if (car != null) {
            cm.addCar(car);
            refreshFleet();
            showSuccess("Added " + car.getYear() + " " + car.getMake() + " " + car.getType() + ".");
        }
    }

    private void confirmRemoveCar() {
        Car car = getSelectedCar();
        if (car == null) {
            showError("Select a car in the list first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Remove " + car + "?",
                "Remove Car", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            cm.removeCar(car);
            refreshFleet();
            showSuccess("Removed " + car.getYear() + " " + car.getMake() + " " + car.getType() + ".");
        }
    }

    private void showCarDetails(Car car) {
    	if (car == null) {
            return;
        }
        String details = cm.viewCarInfo(car);
        // Sold cars are locked, so they only get a Close button
        boolean editable = car.getStatus() != VehicleStatus.SOLD;
        Object[] options = editable ? new Object[] {"Edit", "Close"} : new Object[] {"Close"};
        int choice = JOptionPane.showOptionDialog(this, details, "Car Details",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options,
                options[options.length - 1]);
        if (editable && choice == 0) {
            Car updated = showCarForm("Edit Car", car);
            try {
                if (updated != null && cm.updateCar(car, updated)) {
                    refreshFleet();
                    showSuccess("Updated " + updated.getYear() + " " + updated.getMake()
                            + " " + updated.getType() + ".");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    // ---------------- customers (FR-3, FR-10, FR-11) ----------------

    private void openCustomerWindow() {
    	JDialog dialog = new JDialog(this, "Customers", true);
        DefaultListModel<Customer> listModel = new DefaultListModel<>();
        for (Customer c : cm.getCustomers()) {
            listModel.addElement(c);
        }
        JList<Customer> list = new JList<>(listModel);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                    boolean selected, boolean focus) {
                String text = (value instanceof Customer) ? ((Customer) value).getName() : String.valueOf(value);
                return super.getListCellRendererComponent(l, text, index, selected, focus);
            }
        });

        JTextArea infoArea = new JTextArea(6, 28);
        infoArea.setEditable(false);
        list.addListSelectionListener(e -> {
            Customer c = list.getSelectedValue();
            infoArea.setText(c == null ? "" : c.toString());
        });

        JButton addBtn = new JButton("Add Customer");
        JButton removeBtn = new JButton("Remove Customer");
        JButton transactionBtn = new JButton("Sell / Rent / Lease Selected Car");

        addBtn.addActionListener(e -> {
            Customer c = showCustomerForm(dialog);
            if (c != null) {
                if (cm.addCustomer(c)) {
                    listModel.addElement(c);
                    showSuccess("Added customer " + c.getName() + ".");
                } else {
                    showError(dialog,
                        "A customer with that phone number or email already exists.");
                }
            }
        });

        removeBtn.addActionListener(e -> {
            Customer c = list.getSelectedValue();
            if (c == null) {
                showError(dialog, "Select a customer first.");
                return;
            }
            if (JOptionPane.showConfirmDialog(dialog, "Remove " + c.getName() + "?", "Remove Customer",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION && cm.removeCustomer(c)) {
                listModel.removeElement(c);
                showSuccess("Removed customer " + c.getName() + ".");
            }
        });

        transactionBtn.addActionListener(e -> recordTransaction(dialog, list.getSelectedValue()));

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addBtn);
        buttons.add(removeBtn);
        buttons.add(transactionBtn);

        JPanel center = new JPanel(new GridLayout(1, 2, 10, 0));
        center.add(new JScrollPane(list));
        center.add(new JScrollPane(infoArea));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(720, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private Customer showCustomerForm(Component parent) {
    	JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField email = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Phone (10 digits)"));
        form.add(phone);
        form.add(new JLabel("Email"));
        form.add(email);
        if (JOptionPane.showConfirmDialog(parent, form, "Add Customer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return null;
        }
        try {
            return new Customer(name.getText(), phone.getText(), email.getText());
        } catch (IllegalArgumentException ex) {
            showError(parent, ex.getMessage()); // Customer validates its own fields
            return null;
        }
    }

    /** FR-3: marks the selected car sold/rented/leased for the selected customer. */
    private void recordTransaction(Component parent, Customer customer) {
    	Car car = getSelectedCar();
        if (customer == null || car == null) {
            showError(parent, "Pick a customer here and a car in the main list first.");
            return;
        }
        JComboBox<PurchaseType> typeBox = new JComboBox<>(PurchaseType.values());
        JTextField amountField = new JTextField(String.valueOf(car.getPrice()));
        JSpinner termSpinner = new JSpinner(new SpinnerNumberModel(12, PaymentInfo.MIN_TERM,
                PaymentInfo.MAX_TERM, 1));
        JSpinner dueSpinner = new JSpinner(new SpinnerNumberModel(1, PaymentInfo.MIN_DUE_DATE,
                PaymentInfo.MAX_DUE_DATE, 1));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Car"));
        form.add(new JLabel(car.getYear() + " " + car.getMake() + " " + car.getType()));
        form.add(new JLabel("Customer"));
        form.add(new JLabel(customer.getName()));
        form.add(new JLabel("Sale, rental or lease"));
        form.add(typeBox);
        form.add(new JLabel("Total amount ($)"));
        form.add(amountField);
        form.add(new JLabel("Term (months)"));
        form.add(termSpinner);
        form.add(new JLabel("Due day of month"));
        form.add(dueSpinner);
        if (JOptionPane.showConfirmDialog(parent, form, "Record Transaction",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            PaymentInfo payment = cm.recordTransaction(car, customer, (PurchaseType) typeBox.getSelectedItem(),
                    Double.parseDouble(amountField.getText().trim()),
                    (Integer) termSpinner.getValue(), (Integer) dueSpinner.getValue());
            applyFilters();
            showSuccess("Recorded: " + payment);
        } catch (NumberFormatException ex) {
            showError(parent, "Amount must be a number.");
        } catch (IllegalArgumentException ex) {
            showError(parent, ex.getMessage());
        }
    }
    
    // ---------- transactions and payments (FR-7, FR-8, FR-9)
    private void openTransactionsWindow() {
        JDialog dialog = new JDialog(this, "Transactions", true);
        DefaultListModel<PaymentInfo> listModel = new DefaultListModel<>();
        for (PaymentInfo p : cm.getTransactions()) {
            listModel.addElement(p);
        }
        JList<PaymentInfo> list = new JList<>(listModel);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTextArea transcriptArea = new JTextArea(14, 34);
        transcriptArea.setEditable(false);
        transcriptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        // FR-9: selecting a transaction shows its transcript
        list.addListSelectionListener(e -> {
            PaymentInfo p = list.getSelectedValue();
            transcriptArea.setText(p == null ? "" : cm.generateTranscript(p));
        });

        JButton editBtn = new JButton("Edit Payment Terms");
        JButton estimateBtn = new JButton("Estimate Monthly Payment");
        JButton closeBtn = new JButton("Close");
        editBtn.addActionListener(e -> {
            PaymentInfo p = list.getSelectedValue();
            if (p == null) {
                showError(dialog, "Select a transaction first.");
                return;
            }
            editPaymentTerms(dialog, p);
            int selected = list.getSelectedIndex();
            list.clearSelection();           // forces the transcript to reload
            list.setSelectedIndex(selected);
            list.repaint();
        });
        estimateBtn.addActionListener(e -> estimateMonthlyPayment(dialog));
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(editBtn);
        buttons.add(estimateBtn);
        buttons.add(closeBtn);

        JPanel center = new JPanel(new GridLayout(1, 2, 10, 0));
        center.add(new JScrollPane(list));
        center.add(new JScrollPane(transcriptArea));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(860, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    // FR-7
    private void editPaymentTerms(Component parent, PaymentInfo payment) {
        JTextField amountField = new JTextField(String.valueOf(payment.getAmount()));
        JTextField termField = new JTextField(String.valueOf(payment.getTermMonths()));
        JTextField dueField = new JTextField(String.valueOf(payment.getDueDate()));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Total amount ($)"));
        form.add(amountField);
        form.add(new JLabel("Term (months, " + PaymentInfo.MIN_TERM
            + "-" + PaymentInfo.MAX_TERM + ")"));
        form.add(termField);
        form.add(new JLabel("Due day of month (1-" + PaymentInfo.MAX_DUE_DATE + ")"));
        form.add(dueField);
        if (JOptionPane.showConfirmDialog(parent, form, "Edit Payment Terms",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            cm.updatePayment(payment, Double.parseDouble(amountField.getText().trim()),
                    Integer.parseInt(termField.getText().trim()), Integer.parseInt(dueField.getText().trim()));
            showSuccess("Updated payment terms: " + payment);
        } catch (NumberFormatException ex) {
            showError(parent, "Amount, term and due day must be numbers.");
        } catch (IllegalArgumentException ex) {
            showError(parent, ex.getMessage());
        }
    }
    
    // FR-8
    private void estimateMonthlyPayment(Component parent) {
        JTextField amountField = new JTextField();
        JTextField termField = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Amount ($)"));
        form.add(amountField);
        form.add(new JLabel("Term (months)"));
        form.add(termField);
        if (JOptionPane.showConfirmDialog(parent, form, "Estimate Monthly Payment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double monthly = cm.estimateMonthlyPayment(Double.parseDouble(amountField.getText().trim()),
                    Integer.parseInt(termField.getText().trim()));
            JOptionPane.showMessageDialog(parent, String.format("Estimated monthly payment: $%,.2f", monthly),
                    "Estimate", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            showError(parent, "Amount and term must be numbers.");
        } catch (IllegalArgumentException ex) {
            showError(parent, ex.getMessage());
        }
    }

    // ---------------- feedback ----------------

    private void showError(String message) {
        showError(this, message);
    }
    private void showError(Component parent, String message) {
        messageBar.setForeground(new Color(180, 30, 30));
        messageBar.setText(message);
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        messageBar.setForeground(new Color(20, 120, 40));
        messageBar.setText(message);
    }

    // ---------------- table model ----------------

    private static class CarTableModel extends AbstractTableModel {
        private final String[] columns = {"Make", "Type", "Year", "Mileage", "Sold"};
        private List<Car> cars = new ArrayList<>();

        void setCars(List<Car> cars) {
            this.cars = new ArrayList<>(cars);
            fireTableDataChanged();
        }

        Car getCarAt(int row) {
            return cars.get(row);
        }

        @Override
        public int getRowCount() {
            return cars.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }
        

        @Override
        public String getColumnName(int col) {
            return columns[col];
        }

        @Override
        public Class<?> getColumnClass(int col) {
            return (col == 2 || col == 3) ? Integer.class : String.class;
        }

        @Override
        public Object getValueAt(int row, int col) {
            Car c = cars.get(row);
            switch (col) {
                case 0:
                    return c.getMake().toString();
                case 1:
                    return c.getType().toString();
                case 2:
                    return c.getYear();
                case 3:
                    return c.getMileage();
                default:
                    return c.getStatus().toString();
            }
        }
    }

    // ---------------- entry point ----------------

    public static void main(String[] args) {
        CarInfoManager cm = new CarInfoManager();
        // Sample cars for testing. Remove once real data loading exists.
        cm.addCar(new Car(Make.TOYOTA, car.Type.SEDAN, 2021, 24500, 32000, VehicleStatus.AVAILABLE));
        cm.addCar(new Car(Make.FORD, car.Type.TRUCK, 2019, 31000, 58000, VehicleStatus.AVAILABLE));
        cm.addCar(new Car(Make.HONDA, car.Type.SUV, 2022, 28900, 15000, VehicleStatus.AVAILABLE));
        cm.addCar(new Car(Make.CHEVROLET, car.Type.COUPE, 2018, 22000, 47000, VehicleStatus.SOLD));
        cm.addCar(new Car(Make.HONDA, car.Type.MINIVAN, 2020, 26500, 41000, VehicleStatus.RENTED));

        SwingUtilities.invokeLater(() -> new MainGUI(cm).setVisible(true));
    }
}