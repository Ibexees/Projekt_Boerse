package net.froihofer.dsfinance.bank.client.ui.employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EmployeePanel extends JPanel {

    private final JTable customerTable;
    private final JTable stockTable;
    private final JTable portfolioTable;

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
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder("Create Customer"));

        panel.add(new JLabel("First Name:"));
        panel.add(new JTextField());

        panel.add(new JLabel("Last Name:"));
        panel.add(new JTextField());

        panel.add(new JLabel("Address:"));
        panel.add(new JTextField());

        panel.add(new JLabel());
        panel.add(new JButton("Create Customer"));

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
}