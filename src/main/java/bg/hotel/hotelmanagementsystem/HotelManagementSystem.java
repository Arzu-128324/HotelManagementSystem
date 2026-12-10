package bg.hotel.hotelmanagementsystem;

import bg.hotel.hotelmanagementsystem.db.DatabaseInit;
import bg.hotel.hotelmanagementsystem.ui.MainFrame;
import javax.swing.SwingUtilities;

public class HotelManagementSystem {

    public static void main(String[] args) {
        DatabaseInit.init();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}