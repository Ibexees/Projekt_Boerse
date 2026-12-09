package net.froihofer.dsfinance.bank.client.ui;

import javax.swing.*;
import java.awt.*;

import net.froihofer.dsfinance.bank.client.ui.login.LoginPanel;
import net.froihofer.dsfinance.bank.client.ui.customer.CustomerPanel;
import net.froihofer.dsfinance.bank.client.ui.employee.EmployeePanel;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JPanel navigationPanel;

    private final LoginPanel loginPanel = new LoginPanel();
    private final CustomerPanel customerPanel = new CustomerPanel();
    private final EmployeePanel employeePanel = new EmployeePanel();

    public MainFrame() {
        setTitle("Bank Application");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Navigation
        navigationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton customerButton = new JButton("Customer");
        JButton employeeButton = new JButton("Employee");
        JButton logoutButton = new JButton("Logout");

        navigationPanel.add(customerButton);
        navigationPanel.add(employeeButton);
        navigationPanel.add(logoutButton);

        add(navigationPanel, BorderLayout.NORTH);

        // Application views
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(loginPanel, "LOGIN");
        contentPanel.add(customerPanel, "CUSTOMER");
        contentPanel.add(employeePanel, "EMPLOYEE");

        add(contentPanel, BorderLayout.CENTER);

        // Navigation actions
        customerButton.addActionListener(e -> showCustomer());
        employeeButton.addActionListener(e -> showEmployee());
        logoutButton.addActionListener(e -> showLogin());

        // Login action
        loginPanel.getSignInButton().addActionListener(e -> {
            showCustomer();

            customerPanel.loadDepot(
                    loginPanel.getUsername(),
                    loginPanel.getPassword()
            );
        });

        // Stock search action
        customerPanel.getSearchButton().addActionListener(e -> {
            customerPanel.searchStocks(
                    loginPanel.getUsername(),
                    loginPanel.getPassword()
            );
        });

        showLogin();
    }

    public void showLogin() {
        navigationPanel.setVisible(false);
        cardLayout.show(contentPanel, "LOGIN");
    }

    public void showCustomer() {
        navigationPanel.setVisible(true);
        cardLayout.show(contentPanel, "CUSTOMER");
    }

    public void showEmployee() {
        navigationPanel.setVisible(true);
        cardLayout.show(contentPanel, "EMPLOYEE");
    }
}