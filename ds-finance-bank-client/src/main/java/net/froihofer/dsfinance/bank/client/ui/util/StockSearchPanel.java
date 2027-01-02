package net.froihofer.dsfinance.bank.client.ui.util;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

import common.service.StockDTO;
import net.froihofer.dsfinance.bank.client.service.StockSoapClient;

/**
 * Reusable stock search block: search bar, result table and
 * role-specific action buttons (e.g. "Buy Stock" or "Buy for Customer").
 * Used by both the customer and the employee view.
 */
public class StockSearchPanel extends JPanel {

    private final JTextField searchField = new JTextField(25);
    private final JButton searchButton = new JButton("Search");
    private final JButton historyButton = new JButton("History");
    private final JTable stockTable = UiFactory.createTable(
            "Company", "Symbol", "Price", "Market Cap");
    private final StockSoapClient stockSoapClient = new StockSoapClient();

    public StockSearchPanel(String title, JButton... actions) {
        super(new BorderLayout());

        add(UiFactory.createTableSection(
                        title,
                        stockTable,
                        UiFactory.createSearchBar("Company Name:",
                                searchField, searchButton),
                        UiFactory.createButtonBar(actions)),
                BorderLayout.CENTER);
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JButton getHistoryButton() {
        return historyButton;
    }


    /**
     * Symbol of the selected stock, or null if no row is selected.
     */
    public String getSelectedSymbol() {
        int row = stockTable.getSelectedRow();
        return row < 0 ? null : (String) stockTable.getValueAt(row, 1);
    }

    public void searchStocks(String username, String password) {

        // Read input on the UI thread
        String companyName = searchField.getText().trim();
        if (companyName.isEmpty()) {
            return;
        }

        searchButton.setEnabled(false);

        // Execute the SOAP request outside the UI thread
        new SwingWorker<List<StockDTO>, Void>() {

            @Override
            protected List<StockDTO> doInBackground() {
                return stockSoapClient.searchStocks(
                        companyName, username, password);
            }

            @Override
            protected void done() {
                try {
                    UiFactory.replaceRows(stockTable, get().stream()
                            .map(stock -> new Object[]{
                                    stock.getCompanyName(),
                                    stock.getSymbol(),
                                    stock.getLastTradePrice(),
                                    stock.getMarketCapitalization()})
                            .toList());

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {
                    UiFactory.showError(StockSearchPanel.this,
                            "Stock search failed.", e);

                } finally {
                    searchButton.setEnabled(true);
                }
            }
        }.execute();
    }

    public void showHistory(String username, String password) {
        String symbol = getSelectedSymbol();
        if (symbol == null) {
            JOptionPane.showMessageDialog(this, "Please select a stock first.");
            return;
        }
        historyButton.setEnabled(false);

        new SwingWorker<List<StockDTO>, Void>() {
            @Override
            protected List<StockDTO> doInBackground() {
                return stockSoapClient.showHistory(symbol, username, password);
            }

            @Override
            protected void done() {
                try {
                    new StockHistoryDialog(
                            SwingUtilities.getWindowAncestor(StockSearchPanel.this),
                            symbol, get()).setVisible(true);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    UiFactory.showError(StockSearchPanel.this, "Loading history failed.", e);
                } finally {
                    historyButton.setEnabled(true);
                }
            }
        }.execute();
    }
}