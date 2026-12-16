package bg.hotel.hotelmanagementsystem.ui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Хотелска система");
        setSize(1200, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Начало", new JLabel("Добре дошли в хотелската система", SwingConstants.CENTER));
        tabs.addTab("Гости", new GuestPanel());

        add(tabs);
    }
}