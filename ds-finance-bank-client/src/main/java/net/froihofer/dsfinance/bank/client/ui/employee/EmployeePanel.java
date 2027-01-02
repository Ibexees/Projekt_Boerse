package net.froihofer.dsfinance.bank.client.ui.employee;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

import common.service.CountryCode;
import common.service.CustomerDTO;
import common.service.NewCustomerDTO;
import net.froihofer.dsfinance.bank.client.service.CustomerSoapClient;
import net.froihofer.dsfinance.bank.client.ui.util.StockSearchPanel;
import net.froihofer.dsfinance.bank.client.ui.util.UiFactory;

/**
 * Employee view: customer registration, customer search,
 * stock trading on behalf of a customer and the customer's portfolio.
 *
 * Layout:
 *   NORTH  - [Create Customer form] | [Search Customer: search bar + table]
 *   CENTER - [Available Stocks: StockSearchPanel]
 *            [Customer Portfolio: table]
 *   SOUTH  - summary labels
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
            UiFactory.createTable("Customer ID", "First Name", "Last Name");

    // ==================== Stocks ====================

    private final JButton buyButton = new JButton("Buy for Customer");
    private final JButton sellButton = new JButton("Sell for Customer");
    private final JButton historyButton = new JButton("History");
    private final StockSearchPanel stockSearch = new StockSearchPanel(
            "Available Stocks", buyButton, sellButton, historyButton);

    // ==================== Portfolio & summary ====================

    private final JTable portfolioTable = UiFactory.createTable(
            "Company", "Shares", "Invested Value", "Current Value");
    private final JLabel totalPortfolioValueLabel =
            new JLabel("Total Portfolio Value: 0.00");
    private final JLabel bankVolumeLabel = new JLabel("Bank Volume: 0.00");

    private final CustomerSoapClient customerSoapClient = new CustomerSoapClient();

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

        JPanel customerSearch = UiFactory.createTableSection(
                "Search Customer",
                customerTable,
                UiFactory.createSearchBar("Customer ID / Name:",
                        customerSearchField, customerSearchButton),
                null);
        customerSearch.setPreferredSize(new Dimension(400, 100));
        section.add(customerSearch);

        return section;
    }

    private JPanel createTradingSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));

        section.add(stockSearch);
        section.add(UiFactory.createTableSection(
                "Customer Portfolio", portfolioTable, null, null));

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

    private static void addFormRow(JPanel form, String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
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
        return stockSearch.getSearchButton();
    }

    public JButton getHistoryButton() {return historyButton;}

    public StockSearchPanel getStockSearch() {
        return stockSearch;
    }

    // ==================== Actions ====================

    public void searchStocks(String username, String password) {
        stockSearch.searchStocks(username, password);
    }

    public void showHistory(String username, String password) {
        stockSearch.showHistory(username, password);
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
                return customerSoapClient.createCustomer(data, username, password);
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
                    UiFactory.showError(EmployeePanel.this,
                            "Customer creation failed.", e);

                } finally {
                    data.setPassword(null);
                    passwordField.setText("");
                    createCustomerButton.setEnabled(true);
                }
            }
        }.execute();
    }

    public void findCustomer(String username, String password) {

        // Read input on the UI thread
        String searchText = getCustomerSearchQuery();
        if (searchText.isEmpty()) {
            return;
        }

        customerSearchButton.setEnabled(false);

        // Execute the SOAP request outside the UI thread
        new SwingWorker<List<CustomerDTO>, Void>() {

            @Override
            protected List<CustomerDTO> doInBackground() {
                Long customerId = parseId(searchText);

                if (customerId != null) {
                    CustomerDTO customer = customerSoapClient
                            .findCustomerById(customerId, username, password);
                    return customer == null ? List.of() : List.of(customer);
                }

                return customerSoapClient
                        .findCustomerName(searchText, username, password);
            }

            @Override
            protected void done() {
                try {
                    showCustomers(get());

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {
                    UiFactory.showError(EmployeePanel.this,
                            "Customer search failed.", e);

                } finally {
                    customerSearchButton.setEnabled(true);
                }
            }
        }.execute();
    }

    public void showCustomers(List<CustomerDTO> customers) {
        UiFactory.replaceRows(customerTable, customers.stream()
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
