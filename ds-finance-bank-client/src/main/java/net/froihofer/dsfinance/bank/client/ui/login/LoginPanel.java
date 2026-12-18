package net.froihofer.dsfinance.bank.client.ui.login;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    private final JTextField loginField;
    private final JPasswordField passwordField;
    private final JButton signInButton;

    public LoginPanel() {
        setLayout(new GridBagLayout());

        JLabel titleLabel = new JLabel("Bank Application");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel loginLabel = new JLabel("Login");
        JLabel passwordLabel = new JLabel("Password");

        loginField = new JTextField(20);
        passwordField = new JPasswordField(20);
        signInButton = new JButton("Sign In");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        add(titleLabel, gbc);

        gbc.gridy++;
        add(loginLabel, gbc);

        gbc.gridy++;
        add(loginField, gbc);

        gbc.gridy++;
        add(passwordLabel, gbc);

        gbc.gridy++;
        add(passwordField, gbc);

        gbc.gridy++;
        add(signInButton, gbc);
    }

    public String getUsername() {
        return loginField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public JButton getSignInButton() {
        return signInButton;
    }
}