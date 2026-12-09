package net.froihofer.dsfinance.bank.client.ui.customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.concurrent.ExecutionException;

import common.service.DepotStatusDTO;
import net.froihofer.dsfinance.bank.client.service.DepotSoapClient;


public class CustomerPanel extends JPanel {

    private final JTextField searchField;
    private final JTable stockTable;
    private final JTable portfolioTable;
    private final JLabel totalValueLabel;

    private final DepotSoapClient depotSoapClient = new DepotSoapClient();
    private final JLabel depotStatusLabel = new JLabel("Depot not loaded");

    public CustomerPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Stock search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(
                BorderFactory.createTitledBorder("Stock Search"));

        searchField = new JTextField(25);

        searchPanel.add(new JLabel("Stock Symbol:"));
        searchPanel.add(searchField);
        searchPanel.add(new JButton("Search"));

        add(searchPanel);

        // Available stocks
        stockTable = createTable(
                "Company", "Symbol", "Price", "Market Cap");

        JPanel stocksPanel = new JPanel(new BorderLayout());
        stocksPanel.setBorder(
                BorderFactory.createTitledBorder("Available Stocks"));

        stocksPanel.add(new JScrollPane(stockTable), BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel();

        actionsPanel.add(new JButton("Buy Stock"));
        actionsPanel.add(new JButton("Sell Stock"));
        actionsPanel.add(new JButton("History"));

        stocksPanel.add(actionsPanel, BorderLayout.SOUTH);

        add(stocksPanel);

        // Portfolio holdings
        portfolioTable = createTable(
                "Company", "Shares", "Invested Value", "Current Value");

        JPanel portfolioPanel = new JPanel(new BorderLayout());
        portfolioPanel.setBorder(
                BorderFactory.createTitledBorder("Portfolio Holdings"));

        portfolioPanel.add(new JScrollPane(portfolioTable));
        portfolioPanel.add(depotStatusLabel, BorderLayout.SOUTH);

        add(portfolioPanel);

        // Total portfolio value
        JPanel totalPanel = new JPanel(new BorderLayout());

        totalValueLabel = new JLabel("0.00");

        totalPanel.add(new JLabel("Total Portfolio Value:"),
                BorderLayout.WEST);

        totalPanel.add(totalValueLabel, BorderLayout.EAST);

        add(totalPanel);
    }

    private JTable createTable(String... columns) {
        return new JTable(new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    public void loadDepot(String username, String password) {

        depotStatusLabel.setText("Loading depot...");

        new SwingWorker<DepotStatusDTO, Void>() {

            @Override
            protected DepotStatusDTO doInBackground() {
                return depotSoapClient.getDepotStatus(username, password);
            }

            @Override
            protected void done() {
                try {
                    DepotStatusDTO status = get();

                    depotStatusLabel.setText(
                            "Customer ID: " + status.getCustomerId());

                    totalValueLabel.setText(
                            status.getTotalCurrent().toPlainString());

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    depotStatusLabel.setText("Request interrupted");

                } catch (ExecutionException e) {
                    depotStatusLabel.setText("SOAP request failed");
                }
            }
        }.execute();
    }
}