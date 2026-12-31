package net.froihofer.dsfinance.bank.client.ui.employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import common.service.CountryCode;
import common.service.CustomerDTO;
import common.service.NewCustomerDTO;
import common.service.StockDTO;
import net.froihofer.dsfinance.bank.client.service.CustomerSoapClient;
import net.froihofer.dsfinance.bank.client.service.StockSoapClient;
import net.froihofer.dsfinance.bank.client.ui.customer.CustomerPanel;

/**
 * Employee view: customer registration, customer search,
 * stock trading on behalf of a customer and the customer's portfolio.
 *
 * Layout:
 *   NORTH  - [Create Customer form] | [Search Customer: search bar + table]
 *   CENTER - [Available Stocks: search bar + table + actions]
 *            [Customer Portfolio: table]
 *   SOUTH  - summary labels
 *
 * Every "search + table (+ actions)" block is built with the same helpers
 * (createSearchBar, createButtonBar, createTableSection), so all of them
 * look and behave the same way.
 */
public class EmployeePanel extends JPanel {

    // ==================== Create customer ====================

    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JComboBox<String> countryCodeField =
            new JComboBox<>(new String[]{"AT", "DE", "CH"});
    private final JTextField cityField = new JTextField();
    private final JTextField streetField = new JTextField();
    private final JTextField numberField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton createCustomerButton = new JButton("Create Customer");

    // ==================== Search customer ====================

    private final JTextField customerSearchField = new JTextField(15);
    private final JButton customerSearchButton = new JButton("Search");
    private final JTable customerTable =
            createTable("Customer ID", "First Name", "Last Name");

    // ==================== Stocks ====================

    private final JTextField stockSearchField = new JTextField(25);
    private final JButton stockSearchButton = new JButton("Search");
    private final JTable stockTable =
            createTable("Company", "Symbol", "Price", "Market Cap");
    private final JButton buyButton = new JButton("Buy for Customer");
    private final JButton sellButton = new JButton("Sell for Customer");
    private final JButton historyButton = new JButton("History");

    // ==================== Portfolio & summary ====================

    private final JTable portfolioTable =
            createTable("Company", "Shares", "Invested Value", "Current Value");
    private final JLabel totalPortfolioValueLabel =
            new JLabel("Total Portfolio Value: 0.00");
    private final JLabel bankVolumeLabel = new JLabel("Bank Volume: 0.00");

    public EmployeePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createCustomerSection(), BorderLayout.NORTH);
        add(createTradingSection(), BorderLayout.CENTER);
        add(createSummarySection(), BorderLayout.SOUTH);
    }

    // ==================== Sections ====================

    private JPanel createCustomerSection() {
        JPanel section = new JPanel(new GridLayout(1, 2, 10, 0));

        section.add(createCustomerForm());

        JPanel customerSearch = createTableSection(
                "Search Customer",
                customerTable,
                createSearchBar("Customer ID / Name:",
                        customerSearchField, customerSearchButton),
                null);
        customerSearch.setPreferredSize(new Dimension(400, 100));
        section.add(customerSearch);

        return section;
    }

    private JPanel createTradingSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));

        section.add(createTableSection(
                "Available Stocks",
                stockTable,
                createSearchBar("Company Name:",
                        stockSearchField, stockSearchButton),
                createButtonBar(buyButton, sellButton, historyButton)));

        section.add(createTableSection(
                "Customer Portfolio",
                portfolioTable,
                null,
                null));

        return section;
    }

    private JPanel createSummarySection() {
        JPanel section = new JPanel(new GridLayout(1, 2));
        section.add(totalPortfolioValueLabel);
        section.add(bankVolumeLabel);
        return section;
    }

    private JPanel createCustomerForm() {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Create Customer"));

        addFormRow(form, "First Name:", firstNameField);
        addFormRow(form, "Last Name:", lastNameField);
        addFormRow(form, "Country:", countryCodeField);
        addFormRow(form, "City:", cityField);
        addFormRow(form, "Street:", streetField);
        addFormRow(form, "House Number:", numberField);
        addFormRow(form, "Username:", usernameField);
        addFormRow(form, "Password:", passwordField);
        addFormRow(form, "", createCustomerButton);

        return form;
    }

    // ==================== Reusable UI building blocks ====================

    /** Titled box: optional bar on top, scrollable table, optional bar below. */
    private static JPanel createTableSection(String title, JTable table,
                                             JComponent top, JComponent bottom) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));

        if (top != null) {
            panel.add(top, BorderLayout.NORTH);
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        if (bottom != null) {
            panel.add(bottom, BorderLayout.SOUTH);
        }
        return panel;
    }

    /** Label + text field + button; Enter in the field triggers the button. */
    private static JPanel createSearchBar(String label, JTextField field,
                                          JButton button) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel(label));
        bar.add(field);
        bar.add(button);
        field.addActionListener(e -> button.doClick());
        return bar;
    }

    private static JPanel createButtonBar(JButton... buttons) {
        JPanel bar = new JPanel();
        for (JButton button : buttons) {
            bar.add(button);
        }
        return bar;
    }

    private static void addFormRow(JPanel form, String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    private static JTable createTable(String... columns) {
        return new JTable(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    private static void replaceRows(JTable table, List<Object[]> rows) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        rows.forEach(model::addRow);
    }

    private void showError(String message, ExecutionException e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        JOptionPane.showMessageDialog(
                this,
                message + "\n" + cause.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    // ==================== Accessors for MainFrame wiring ====================

    public JButton getCreateCustomerButton() {
        return createCustomerButton;
    }

    public JButton getCustomerSearchButton() {
        return customerSearchButton;
    }

    public String getCustomerSearchQuery() {
        return customerSearchField.getText().trim();
    }

    public JButton getStockSearchButton() {
        return stockSearchButton;
    }

    // ==================== Actions ====================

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
                            "Customer created. ID: " + customer.getCustomerId());
                    clearCustomerForm();

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {
                    showError("Customer creation failed.", e);

                } finally {
                    data.setPassword(null);
                    passwordField.setText("");
                    createCustomerButton.setEnabled(true);
                }
            }
        }.execute();
    }

    /**
     * Fills the customer search table. Call this from the SwingWorker of the
     * customer search once the SOAP operation exists.
     */

    public void findCustomer(String username, String password)
    {
        getCustomerSearchButton().setEnabled(false);

        // Execute the SOAP request outside the UI thread
        new SwingWorker<List<CustomerDTO>, Void>() {
            String searchText = customerSearchField.getText().trim();
            CustomerSoapClient customerSoapClient = new CustomerSoapClient();


                @Override
                protected List<CustomerDTO> doInBackground () {
                Long customerId = parseId(searchText);
                if(customerId != null)
                {
                    CustomerDTO customer = customerSoapClient.findCustomerById(customerId, username, password);
                    return List.of(customer);
                }


                return customerSoapClient.findCustomerName(searchText, username, password);

                }


            @Override
            protected void done() {
                try {
                    List<CustomerDTO> customerDTOList = get();
                    showCustomers(customerDTOList);



                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {
                    showError("Customer search failed.", e);

                } finally {
                    getCustomerSearchButton().setEnabled(true);
                }
            }
        }.execute();


    }

    public void searchStocks(String username, String password) {

        String companyName = stockSearchField.getText().trim();

        if (companyName.isEmpty()) {
            return;
        }

        stockSearchButton.setEnabled(false);
        StockSoapClient stockSoapClient = new StockSoapClient();


        new SwingWorker<List<StockDTO>, Void>() {

            @Override
            protected List<StockDTO> doInBackground() {
                return stockSoapClient.searchStocks(companyName, username, password);
            }

            @Override
            protected void done() {
                try {
                    List<StockDTO> stocks = get();

                    DefaultTableModel model =
                            (DefaultTableModel) stockTable.getModel();

                    model.setRowCount(0);

                    for (StockDTO stock : stocks) {
                        model.addRow(new Object[]{
                                stock.getCompanyName(),
                                stock.getSymbol(),
                                stock.getLastTradePrice(),
                                stock.getMarketCapitalization()
                        });
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            EmployeePanel.this,
                            "Stock search failed",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    stockSearchButton.setEnabled(true);
                }
            }
        }.execute();
    }

    public void showCustomers(List<CustomerDTO> customers) {
        replaceRows(customerTable, customers.stream()
                .map(c -> new Object[]{
                        c.getCustomerId(),
                        c.getFirstName(),
                        c.getLastName()})
                .toList());
    }

    private void clearCustomerForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        countryCodeField.setSelectedIndex(0);
        cityField.setText("");
        streetField.setText("");
        numberField.setText("");
        usernameField.setText("");
        passwordField.setText("");
    }

    // Returns the customer ID if the input is a whole number, otherwise null
    private static Long parseId(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}