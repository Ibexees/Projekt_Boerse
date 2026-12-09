package net.froihofer.dsfinance.bank.client.ui;

import javax.swing.*;
import java.awt.*;
import net.froihofer.dsfinance.bank.client.ui.login.LoginPanel;
import net.froihofer.dsfinance.bank.client.ui.customer.CustomerPanel;
import net.froihofer.dsfinance.bank.client.ui.employee.EmployeePanel;


public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    private final LoginPanel loginPanel = new LoginPanel();
    private final CustomerPanel customerPanel = new CustomerPanel();

    public MainFrame() {
        setTitle("Bank Application");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        setContentPane(contentPanel);

        contentPanel.add(loginPanel, "LOGIN");
        contentPanel.add(customerPanel, "CUSTOMER");
        contentPanel.add(new EmployeePanel(), "EMPLOYEE");

        loginPanel.getSignInButton().addActionListener(e -> {
            showCustomer();

            customerPanel.loadDepot(
                    loginPanel.getUsername(),
                    loginPanel.getPassword()
            );
        });

        showLogin();

        // cardLayout.show(contentPanel, "LOGIN");
        //cardLayout.show(contentPanel, "CUSTOMER");
        //  cardLayout.show(contentPanel, "EMPLOYEE");
    }

    public void showLogin() {
        cardLayout.show(contentPanel, "LOGIN");
    }

    public void showCustomer() {
        cardLayout.show(contentPanel, "CUSTOMER");
    }

    public void showEmployee() {
        cardLayout.show(contentPanel, "EMPLOYEE");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }


}