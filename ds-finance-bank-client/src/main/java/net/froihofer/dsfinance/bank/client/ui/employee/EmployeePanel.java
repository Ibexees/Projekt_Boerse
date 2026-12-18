package net.froihofer.dsfinance.bank.client.ui.employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import common.service.CountryCode;
import common.service.NewCustomerDTO;
import common.service.CustomerDTO;
import net.froihofer.dsfinance.bank.client.service.CustomerSoapClient;

public class EmployeePanel extends JPanel {

    private final JTable customerTable;
    private final JTable stockTable;
    private final JTable portfolioTable;

    // Customer registration fields
    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JComboBox<String> countryCodeField =
            new JComboBox<>(new String[]{"AT", "DE", "CH"});
    private final JTextField cityField = new JTextField();
    private final JTextField streetField = new JTextField();
    private final JTextField numberField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton createCustomerButton =
            new JButton("Create Customer");

    public EmployeePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Customer management
        JPanel customerManagement = new JPanel(new GridLayout(1, 2, 10, 0));

        customerManagement.add(createCustomerPanel());

        customerTable = createTable("Customer ID", "First Name", "Last Name");
        customerManagement.add(createCustomerSearchPanel());

        add(customerManagement, BorderLayout.NORTH);

        // Stock trading and portfolio
        JPanel tradingPanel = new JPanel();
        tradingPanel.setLayout(new BoxLayout(tradingPanel, BoxLayout.Y_AXIS));

        // Stock search
        JPanel stockSearch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        stockSearch.setBorder(
                BorderFactory.createTitledBorder("Stock Search"));

        stockSearch.add(new JLabel("Stock Symbol:"));
        stockSearch.add(new JTextField(25));
        stockSearch.add(new JButton("Search"));

        tradingPanel.add(stockSearch);

        // Available stocks
        stockTable = createTable(
                "Company", "Symbol", "Price", "Market Cap");

        JPanel stocksPanel = new JPanel(new BorderLayout());
        stocksPanel.setBorder(
                BorderFactory.createTitledBorder("Available Stocks"));

        stocksPanel.add(new JScrollPane(stockTable), BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel();

        actionsPanel.add(new JButton("Buy for Customer"));
        actionsPanel.add(new JButton("Sell for Customer"));
        actionsPanel.add(new JButton("History"));

        stocksPanel.add(actionsPanel, BorderLayout.SOUTH);

        tradingPanel.add(stocksPanel);

        // Customer portfolio
        portfolioTable = createTable(
                "Company", "Shares", "Invested Value", "Current Value");

        JPanel portfolioPanel = new JPanel(new BorderLayout());
        portfolioPanel.setBorder(
                BorderFactory.createTitledBorder("Customer Portfolio"));

        portfolioPanel.add(new JScrollPane(portfolioTable));

        tradingPanel.add(portfolioPanel);

        add(tradingPanel, BorderLayout.CENTER);

        // Financial summary
        JPanel summaryPanel = new JPanel(new GridLayout(1, 2));

        summaryPanel.add(new JLabel("Total Portfolio Value: 0.00"));
        summaryPanel.add(new JLabel("Bank Volume: 0.00"));

        add(summaryPanel, BorderLayout.SOUTH);
    }

    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new GridLayout(9, 2, 5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder("Create Customer"));

        panel.add(new JLabel("First Name:"));
        panel.add(firstNameField);

        panel.add(new JLabel("Last Name:"));
        panel.add(lastNameField);

        panel.add(new JLabel("Country:"));
        panel.add(countryCodeField);

        panel.add(new JLabel("City:"));
        panel.add(cityField);

        panel.add(new JLabel("Street:"));
        panel.add(streetField);

        panel.add(new JLabel("House Number:"));
        panel.add(numberField);

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel());
        panel.add(createCustomerButton);

        return panel;
    }

    private JPanel createCustomerSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        panel.setBorder(
                BorderFactory.createTitledBorder("Search Customer"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Customer ID / Name:"));
        searchPanel.add(new JTextField(15));
        searchPanel.add(new JButton("Search"));

        panel.add(searchPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setPreferredSize(new Dimension(400, 100));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JTable createTable(String... columns) {
        return new JTable(new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    public JButton getCreateCustomerButton() {
        return createCustomerButton;
    }

    public void createCustomer(String username, String password) {

        // Map form fields to the SOAP request DTO
        NewCustomerDTO data = new NewCustomerDTO();

        data.setFirstName(firstNameField.getText().trim());
        data.setLastName(lastNameField.getText().trim());
        data.setCountryCode(CountryCode.valueOf(
                (String) countryCodeField.getSelectedItem()));
        data.setCity(cityField.getText().trim());
        data.setStreet(streetField.getText().trim());
        data.setNumber(numberField.getText().trim());
        data.setUsername(usernameField.getText().trim());
        data.setPassword(new String(passwordField.getPassword()));

        // Prevent duplicate submissions
        createCustomerButton.setEnabled(false);

        // Execute the SOAP request outside the UI thread
        new SwingWorker<CustomerDTO, Void>() {

            @Override
            protected CustomerDTO doInBackground() {
                return new CustomerSoapClient()
                        .createCustomer(data, username, password);
            }

            @Override
            protected void done() {
                try {
                    CustomerDTO customer = get();

                    JOptionPane.showMessageDialog(
                            EmployeePanel.this,
                            "Customer created. ID: "
                                    + customer.getCustomerId());
                    // Clear the form after successful customer creation
                    firstNameField.setText("");
                    lastNameField.setText("");
                    countryCodeField.setSelectedIndex(0);
                    cityField.setText("");
                    streetField.setText("");
                    numberField.setText("");
                    usernameField.setText("");
                    passwordField.setText("");

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            EmployeePanel.this,
                            "Customer creation failed.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    data.setPassword(null);
                    passwordField.setText("");
                    createCustomerButton.setEnabled(true);
                }
            }
        }.execute();
    }
}