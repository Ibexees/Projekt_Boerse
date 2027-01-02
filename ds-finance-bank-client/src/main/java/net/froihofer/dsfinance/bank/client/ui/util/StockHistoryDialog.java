package net.froihofer.dsfinance.bank.client.ui.util;

import javax.swing.*;
import java.awt.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import common.service.StockDTO;

/**
 * Non-modal window showing the historical prices of one stock,
 * newest entries first. The main window stays usable while it is open,
 * so several histories can be compared side by side.
 */
public class StockHistoryDialog extends JDialog {

    // ISO-like format: sorts correctly as text when the user clicks the column header
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(ZoneId.systemDefault());

    public StockHistoryDialog(Window owner, String symbol, List<StockDTO> history) {
        super(owner, createTitle(symbol, history), ModalityType.MODELESS);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTable table = UiFactory.createTable("Date / Time", "Price", "Exchange");
        table.setAutoCreateRowSorter(true);

        UiFactory.replaceRows(table, history.stream()
                .sorted(Comparator.comparingLong(StockDTO::getLastTradeTime).reversed())
                .map(entry -> new Object[]{
                        formatTime(entry.getLastTradeTime()),
                        entry.getLastTradePrice(),
                        entry.getStockExchange()})
                .toList());

        JPanel content = new JPanel(new BorderLayout(5, 5));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(createFooter(history.size()), BorderLayout.SOUTH);
        setContentPane(content);

        setSize(500, 400);
        setLocationRelativeTo(owner);
    }

    private JPanel createFooter(int entries) {
        JPanel footer = new JPanel(new BorderLayout());

        footer.add(new JLabel(entries == 0
                ? "No historical data available."
                : entries + " entries"), BorderLayout.WEST);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        footer.add(closeButton, BorderLayout.EAST);

        return footer;
    }

    private static String createTitle(String symbol, List<StockDTO> history) {
        String companyName = history.isEmpty()
                ? null
                : history.get(0).getCompanyName();

        return companyName == null || companyName.isBlank()
                ? "History - " + symbol
                : "History - " + companyName + " (" + symbol + ")";
    }

    // lastTradeTime is epoch milliseconds; 0 means unknown
    private static String formatTime(long epochMillis) {
        return epochMillis <= 0
                ? "-"
                : TIME_FORMAT.format(Instant.ofEpochMilli(epochMillis));
    }
}
