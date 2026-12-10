package bg.hotel.hotelmanagementsystem.ui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Хотелска система");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel label = new JLabel("Добре дошли в хотелската система", SwingConstants.CENTER);
        add(label);
    }
}