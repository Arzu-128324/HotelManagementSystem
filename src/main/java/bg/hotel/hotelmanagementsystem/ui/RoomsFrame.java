package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.db.DatabaseInit;
import bg.hotel.hotelmanagementsystem.model.Room;
import bg.hotel.hotelmanagementsystem.repository.RoomRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public class RoomsFrame extends JFrame {

    private static final Color NAVY = new Color(31, 58, 95);
    private static final Color GOLD = new Color(201, 162, 39);
    private static final Color BACKGROUND = new Color(245, 242, 235);

    private final RoomRepository repository = new RoomRepository();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Номер", "Тип", "Цена", "Капацитет"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(15);
    private final DefaultListModel<String> guestsModel = new DefaultListModel<>();
    private final JList<String> guestsList = new JList<>(guestsModel);
    private final JLabel guestsLabel = new JLabel();

    public RoomsFrame() {
        setTitle("Стаи");
        setSize(800, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        top.setBackground(NAVY);
        JLabel searchLabel = new JLabel("Тип стая:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(Color.WHITE);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JButton searchButton = createButton("Търси", GOLD);
        JButton showAllButton = createButton("Покажи всички", GOLD);
        top.add(searchLabel);
        top.add(searchField);
        top.add(searchButton);
        top.add(showAllButton);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        bottom.setBackground(BACKGROUND);
        JButton addButton = createButton("Добави", NAVY);
        JButton editButton = createButton("Редактирай", NAVY);
        JButton deleteButton = createButton("Изтрий", NAVY);
        bottom.add(addButton);
        bottom.add(editButton);
        bottom.add(deleteButton);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(new Color(220, 215, 200));
        table.setSelectionBackground(GOLD);
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        tableScroll.setBackground(BACKGROUND);
        tableScroll.getViewport().setBackground(Color.WHITE);

        guestsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        guestsLabel.setForeground(NAVY);
        guestsLabel.setText("Изберете стая, за да видите настанените гости");
        guestsList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane guestsScroll = new JScrollPane(guestsList);
        guestsScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 215, 200)));

        JPanel guestsPanel = new JPanel(new BorderLayout(0, 6));
        guestsPanel.setBackground(BACKGROUND);
        guestsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        guestsPanel.setPreferredSize(new Dimension(100, 170));
        guestsPanel.add(guestsLabel, BorderLayout.NORTH);
        guestsPanel.add(guestsScroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BACKGROUND);
        center.add(tableScroll, BorderLayout.CENTER);
        center.add(guestsPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    showGuests();
                }
            }
        });

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                search();
            }
        });

        showAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                loadAll();
            }
        });

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addRoom();
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editRoom();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRoom();
            }
        });

        loadAll();
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(color == GOLD ? Color.BLACK : Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadAll() {
        try {
            fillTable(repository.findAll());
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void search() {
        String type = searchField.getText().trim();
        if (type.isEmpty()) {
            loadAll();
            return;
        }
        try {
            fillTable(repository.findByType(type));
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showGuests() {
        guestsModel.clear();
        int row = table.getSelectedRow();
        if (row == -1) {
            guestsLabel.setText("Изберете стая, за да видите настанените гости");
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        String number = (String) tableModel.getValueAt(row, 1);
        int capacity = (Integer) tableModel.getValueAt(row, 4);
        String today = LocalDate.now().toString();
        try {
            for (String guest : repository.findGuestsInRoom(id, today)) {
                guestsModel.addElement(guest);
            }
            int current = repository.countCurrentGuests(id, today);
            guestsLabel.setText("Стая " + number + ": в момента настанени "
                    + current + " от " + capacity + " места");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void addRoom() {
        JTextField numberField = new JTextField();
        JTextField typeField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField capacityField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Номер:"));
        form.add(numberField);
        form.add(new JLabel("Тип:"));
        form.add(typeField);
        form.add(new JLabel("Цена:"));
        form.add(priceField);
        form.add(new JLabel("Капацитет:"));
        form.add(capacityField);

        int choice = JOptionPane.showConfirmDialog(this, form, "Нова стая",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String number = numberField.getText().trim();
        String type = typeField.getText().trim();
        if (number.isEmpty() || type.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Попълнете номер и тип.");
            return;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            if (price <= 0 || capacity <= 0) {
                JOptionPane.showMessageDialog(this, "Цената и капацитетът трябва да са положителни.");
                return;
            }
            repository.insert(new Room(0, number, type, price, capacity));
            loadAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Цената и капацитетът трябва да са числа.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void editRoom() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Първо изберете стая от таблицата.");
            return;
        }

        int id = (Integer) tableModel.getValueAt(row, 0);
        JTextField numberField = new JTextField((String) tableModel.getValueAt(row, 1));
        JTextField typeField = new JTextField((String) tableModel.getValueAt(row, 2));
        JTextField priceField = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)));
        JTextField capacityField = new JTextField(String.valueOf(tableModel.getValueAt(row, 4)));

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Номер:"));
        form.add(numberField);
        form.add(new JLabel("Тип:"));
        form.add(typeField);
        form.add(new JLabel("Цена:"));
        form.add(priceField);
        form.add(new JLabel("Капацитет:"));
        form.add(capacityField);

        int choice = JOptionPane.showConfirmDialog(this, form, "Редактиране на стая",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String number = numberField.getText().trim();
        String type = typeField.getText().trim();
        if (number.isEmpty() || type.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Попълнете номер и тип.");
            return;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            if (price <= 0 || capacity <= 0) {
                JOptionPane.showMessageDialog(this, "Цената и капацитетът трябва да са положителни.");
                return;
            }
            repository.update(new Room(id, number, type, price, capacity));
            loadAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Цената и капацитетът трябва да са числа.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteRoom() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Първо изберете стая от таблицата.");
            return;
        }

        int id = (Integer) tableModel.getValueAt(row, 0);
        String number = (String) tableModel.getValueAt(row, 1);

        try {
            if (repository.hasReservations(id)) {
                JOptionPane.showMessageDialog(this,
                        "Стая " + number + " има резервации и не може да бъде изтрита.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Да изтрия ли стая " + number + "?",
                    "Потвърждение", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            repository.delete(id);
            loadAll();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void fillTable(List<Room> rooms) {
        tableModel.setRowCount(0);
        for (Room room : rooms) {
            tableModel.addRow(new Object[]{
                room.getId(),
                room.getNumber(),
                room.getType(),
                room.getPrice(),
                room.getCapacity()
            });
        }
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Грешка с базата: " + ex.getMessage(),
                "Грешка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        DatabaseInit.init();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new RoomsFrame().setVisible(true);
            }
        });
    }
}