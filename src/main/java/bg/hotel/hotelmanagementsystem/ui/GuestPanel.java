package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.model.Guest;
import bg.hotel.hotelmanagementsystem.repository.GuestRepository;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class GuestPanel extends JPanel {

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

   
        String[] columns = {"ID", "Име", "Фамилия", "Телефон", "Имейл"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);


        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Име:"));
        form.add(firstNameField);
        form.add(new JLabel("Фамилия:"));
        form.add(lastNameField);
        form.add(new JLabel("Телефон:"));
        form.add(phoneField);
        form.add(new JLabel("Имейл:"));
        form.add(emailField);

        JButton addButton = new JButton("Добави");
        addButton.addActionListener(e -> addGuest());
        form.add(addButton);

        JButton saveButton = new JButton("Запази промяна");
        saveButton.addActionListener(e -> updateGuest());
        form.add(saveButton);

        JButton deleteButton = new JButton("Изтрий");
        deleteButton.addActionListener(e -> deleteGuest());
        form.add(deleteButton);

        add(form, BorderLayout.NORTH);


        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Търсене по име:"));
        searchPanel.add(searchField);

        JButton searchButton = new JButton("Търси");
        searchButton.addActionListener(e ->
                showGuests(repository.findByName(searchField.getText().trim())));
        searchPanel.add(searchButton);

        JButton showAllButton = new JButton("Покажи всички");
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadGuests();
        });
        searchPanel.add(showAllButton);

        add(searchPanel, BorderLayout.SOUTH);

        loadGuests();
    }


    private void loadGuests() {
        showGuests(repository.getAll());
    }

 
    private void showGuests(List<Guest> guests) {
        tableModel.setRowCount(0);
        for (Guest g : guests) {
            tableModel.addRow(new Object[]{
                g.getId(),
                g.getFirstName(),
                g.getLastName(),
                g.getPhone(),
                g.getEmail()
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