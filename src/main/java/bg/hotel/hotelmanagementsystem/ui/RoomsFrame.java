package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.db.DatabaseInit;
import bg.hotel.hotelmanagementsystem.model.Room;
import bg.hotel.hotelmanagementsystem.repository.RoomRepository;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.GridLayout;

public class RoomsFrame extends JFrame {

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

    public RoomsFrame() {
        setTitle("Стаи");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Търси");
        JButton showAllButton = new JButton("Покажи всички");
        top.add(new JLabel("Тип стая:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(showAllButton);
        JButton addButton = new JButton("Добави");
        top.add(addButton);
        JButton deleteButton = new JButton("Изтрий");
        top.add(deleteButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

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
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRoom();
            }
        });
        loadAll();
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

    private void deleteRoom() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Първо изберете стая от таблицата.");
            return;
        }

        int id = (Integer) tableModel.getValueAt(row, 0);
        String number = (String) tableModel.getValueAt(row, 1);

        int choice = JOptionPane.showConfirmDialog(this,
                "Да изтрия ли стая " + number + "?",
                "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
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
