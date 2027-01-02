package net.froihofer.dsfinance.bank.client.ui.customer;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

import common.service.DepotStatusDTO;
import net.froihofer.dsfinance.bank.client.service.DepotSoapClient;
import net.froihofer.dsfinance.bank.client.ui.util.StockSearchPanel;
import net.froihofer.dsfinance.bank.client.ui.util.UiFactory;

/**
 * Customer view: stock search and trading, own portfolio and total value.
 */
public class CustomerPanel extends JPanel {

    // ==================== Stocks ====================

    private final JButton buyButton = new JButton("Buy Stock");
    private final JButton sellButton = new JButton("Sell Stock");
    private final JButton historyButton = new JButton("History");
    private final StockSearchPanel stockSearch = new StockSearchPanel(
            "Available Stocks", buyButton, sellButton, historyButton);

    // ==================== Portfolio ====================

    private final JTable portfolioTable = UiFactory.createTable(
            "Company", "Shares", "Invested Value", "Current Value");
    private final JLabel depotStatusLabel = new JLabel("Depot not loaded");
    private final JLabel totalValueLabel = new JLabel("0.00");

    private final DepotSoapClient depotSoapClient = new DepotSoapClient();

    public CustomerPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(stockSearch);
        add(UiFactory.createTableSection(
                "Portfolio Holdings", portfolioTable, null, depotStatusLabel));
        add(createTotalSection());
    }

    private JPanel createTotalSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.add(new JLabel("Total Portfolio Value:"), BorderLayout.WEST);
        section.add(totalValueLabel, BorderLayout.EAST);
        return section;
    }

    // ==================== Accessors for MainFrame wiring ====================

    public JButton getSearchButton() {
        return stockSearch.getSearchButton();
    }
    public JButton getHistoryButton() { return historyButton; }

    public StockSearchPanel getStockSearch() {
        return stockSearch;
    }

    // ==================== Actions ====================

    public void searchStocks(String username, String password) {
        stockSearch.searchStocks(username, password);
    }

    public void showHistory(String username, String password){
        stockSearch.showHistory(username, password);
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
