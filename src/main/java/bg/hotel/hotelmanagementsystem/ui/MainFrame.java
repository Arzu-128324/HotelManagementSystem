package bg.hotel.hotelmanagementsystem.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {

    private static final Color NAVY = new Color(31, 58, 95);
    private static final Color GOLD = new Color(201, 162, 39);
    private static final Color BACKGROUND = new Color(245, 242, 235);

    public MainFrame() {
        setTitle("Хотелска система");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel title = new JLabel("Добре дошли в хотелската система", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Управление на стаи, гости и резервации", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(GOLD);

        header.add(title);
        header.add(subtitle);

        ImageIcon icon = new ImageIcon(getClass().getResource("/team.jpeg"));
        Image scaled = icon.getImage().getScaledInstance(400, 300, Image.SCALE_SMOOTH);
        JLabel photoLabel = new JLabel(new ImageIcon(scaled));
        photoLabel.setBorder(BorderFactory.createLineBorder(NAVY, 4));

        JPanel photoPanel = new JPanel(new GridBagLayout());
        photoPanel.setBackground(BACKGROUND);
        photoPanel.add(photoLabel);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttons.setBackground(BACKGROUND);
        JButton roomsButton = createButton("Стаи");
        buttons.add(roomsButton);

        add(header, BorderLayout.NORTH);
        add(photoPanel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        roomsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new RoomsFrame().setVisible(true);
            }
        });
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(NAVY);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}