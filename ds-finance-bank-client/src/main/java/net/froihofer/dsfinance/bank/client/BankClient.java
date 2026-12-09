package net.froihofer.dsfinance.bank.client;

import javax.swing.SwingUtilities;
import net.froihofer.dsfinance.bank.client.ui.MainFrame;

/**
 * Main class for starting the bank client.
 */
public class BankClient {

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      MainFrame frame = new MainFrame();
      frame.setVisible(true);
    });
  }
}