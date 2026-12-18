
package bg.hotel.hotelmanagementsystem.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class MainFrame extends JFrame {

    private static final Color NAVY = new Color(31, 58, 95);
    private static final Color GOLD = new Color(201, 162, 39);
    private static final Color BACKGROUND = new Color(245, 242, 235);

    public MainFrame() {
        setTitle("Хотелска система");
        setSize(1200, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        final JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Начало", createHomePanel());
        tabs.addTab("Гости", new GuestPanel());
        tabs.addTab("Стаи", new JPanel());
        tabs.addTab("Резервации", new ReservationPanel());
        tabs.addTab("Плащания", new PaymentPanel());
        
        tabs.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (tabs.getSelectedIndex() == 2) {
                    new RoomsFrame().setVisible(true);
                    tabs.setSelectedIndex(0);
                }
            }
        });

        add(tabs);
    }

    private JPanel createHomePanel() {
        JPanel home = new JPanel(new BorderLayout());
        home.setBackground(BACKGROUND);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel title = new JLabel(
                "Добре дошли в хотелската система",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Georgia", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Управление на стаи, гости и резервации",
                SwingConstants.CENTER
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(GOLD);

        header.add(title);
        header.add(subtitle);

        JLabel photoLabel = new JLabel(loadImage("/team.jpeg", 400, 300));
        photoLabel.setBorder(BorderFactory.createLineBorder(NAVY, 4));

        JPanel photoPanel = new JPanel(new GridBagLayout());
        photoPanel.setBackground(BACKGROUND);
        photoPanel.add(photoLabel);

        home.add(header, BorderLayout.NORTH);
        home.add(photoPanel, BorderLayout.CENTER);

        return home;
    }

    private ImageIcon loadImage(String path, int width, int height) {
        try {
            java.net.URL imgUrl = getClass().getResource(path);
            if (imgUrl == null) {
                return new ImageIcon();
            }

            BufferedImage image = ImageIO.read(imgUrl);

            while (image.getWidth() > width * 2) {
                image = resize(
                        image,
                        image.getWidth() / 2,
                        image.getHeight() / 2
                );
            }

            return new ImageIcon(resize(image, width, height));

        } catch (IOException ex) {
            return new ImageIcon();
        }
    }

    private BufferedImage resize(
            BufferedImage source,
            int width,
            int height) {

        BufferedImage result = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = result.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        g.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        g.drawImage(source, 0, 0, width, height, null);
        g.dispose();

        return result;
    }
}
