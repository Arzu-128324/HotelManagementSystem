package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.model.Guest;
import bg.hotel.hotelmanagementsystem.repository.GuestRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class GuestPanel extends JPanel {

    
    private static final Color NAVY = new Color(0x1F3A5F);
    private static final Color GOLD = new Color(0xC9A227);
    private static final Color BEIGE = new Color(0xF5F0E8);
    private static final Color GRID = new Color(0xE0D8C8);

    private final GuestRepository repository = new GuestRepository();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField firstNameField = new JTextField(10);
    private final JTextField lastNameField = new JTextField(10);
    private final JTextField phoneField = new JTextField(10);
    private final JTextField emailField = new JTextField(15);
    private final JTextField searchField = new JTextField(15);

    private int selectedId = -1;

    public GuestPanel() {
        setLayout(new BorderLayout());
        setBackground(BEIGE);

       
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        searchPanel.setBackground(NAVY);
        searchPanel.add(whiteLabel("Име на гост:"));
        searchPanel.add(searchField);

        JButton searchButton = goldButton("Търси");
        searchButton.addActionListener(e ->
                showGuests(repository.findByName(searchField.getText().trim())));
        searchPanel.add(searchButton);

        JButton showAllButton = goldButton("Покажи всички");
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadGuests();
        });
        searchPanel.add(showAllButton);
        add(searchPanel, BorderLayout.NORTH);

  
        String[] columns = {"ID", "Име", "Фамилия", "Телефон", "Имейл"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable();
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(BEIGE);
        add(scroll, BorderLayout.CENTER);

 
        JPanel fieldsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        fieldsRow.setBackground(BEIGE);
        fieldsRow.add(darkLabel("Име:"));
        fieldsRow.add(firstNameField);
        fieldsRow.add(darkLabel("Фамилия:"));
        fieldsRow.add(lastNameField);
        fieldsRow.add(darkLabel("Телефон:"));
        fieldsRow.add(phoneField);
        fieldsRow.add(darkLabel("Имейл:"));
        fieldsRow.add(emailField);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        buttonsRow.setBackground(BEIGE);

        JButton addButton = navyButton("Добави");
        addButton.addActionListener(e -> addGuest());
        buttonsRow.add(addButton);

        JButton editButton = navyButton("Редактирай");
        editButton.addActionListener(e -> updateGuest());
        buttonsRow.add(editButton);

        JButton deleteButton = navyButton("Изтрий");
        deleteButton.addActionListener(e -> deleteGuest());
        buttonsRow.add(deleteButton);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.setBackground(BEIGE);
        bottom.add(fieldsRow);
        bottom.add(buttonsRow);
        add(bottom, BorderLayout.SOUTH);

        loadGuests();
    }



    private void styleTable() {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setGridColor(GRID);
        table.setSelectionBackground(new Color(0xD9E2F0));
        table.setSelectionForeground(Color.BLACK);

        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.WHITE));
        table.getTableHeader().setDefaultRenderer(header);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 36));
    }

    private JLabel whiteLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        return l;
    }

    private JLabel darkLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(NAVY);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        return b;
    }

    private JButton goldButton(String text) {
        return styledButton(text, GOLD, Color.BLACK);
    }

    private JButton navyButton(String text) {
        return styledButton(text, NAVY, Color.WHITE);
    }

    

    private void loadGuests() {
        showGuests(repository.getAll());
    }

    private void showGuests(List<Guest> guests) {
        tableModel.setRowCount(0);
        for (Guest g : guests) {
            tableModel.addRow(new Object[]{
                g.getId(), g.getFirstName(), g.getLastName(), g.getPhone(), g.getEmail()
            });
        }
        selectedId = -1;
    }

    private boolean isInputValid() {
        if (firstNameField.getText().trim().isEmpty()
                || lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Името и фамилията са задължителни.");
            return false;
        }
        return true;
    }

    private void clearForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        selectedId = -1;
    }

    private Guest guestFromForm(int id) {
        return new Guest(id,
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim());
    }

    private String text(int row, int col) {
        Object value = tableModel.getValueAt(row, col);
        return value == null ? "" : value.toString();
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = (int) tableModel.getValueAt(row, 0);
        firstNameField.setText(text(row, 1));
        lastNameField.setText(text(row, 2));
        phoneField.setText(text(row, 3));
        emailField.setText(text(row, 4));
    }

    private void addGuest() {
        if (!isInputValid()) {
            return;
        }
        if (repository.insert(guestFromForm(0))) {
            clearForm();
            loadGuests();
        } else {
            JOptionPane.showMessageDialog(this, "Грешка при добавяне.");
        }
    }

    private void updateGuest() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Първо изберете гост от таблицата.");
            return;
        }
        if (!isInputValid()) {
            return;
        }
        if (repository.update(guestFromForm(selectedId))) {
            clearForm();
            loadGuests();
        } else {
            JOptionPane.showMessageDialog(this, "Грешка при промяна.");
        }
    }

    private void deleteGuest() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Първо изберете гост от таблицата.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Сигурни ли сте, че искате да изтриете госта?",
                "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        if (repository.delete(selectedId)) {
            clearForm();
            loadGuests();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Гостът не може да бъде изтрит (може да има резервация).");
        }
    }
}