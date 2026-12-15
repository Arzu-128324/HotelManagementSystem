package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.model.Guest;
import bg.hotel.hotelmanagementsystem.repository.GuestRepository;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class GuestPanel extends JPanel {

    private final GuestRepository repository = new GuestRepository();
    private final DefaultTableModel tableModel;
    private final JTable table;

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

        add(new JScrollPane(table), BorderLayout.CENTER);

        loadGuests();
    }

    private void loadGuests() {
        tableModel.setRowCount(0);
        List<Guest> guests = repository.getAll();
        for (Guest g : guests) {
            tableModel.addRow(new Object[]{
                g.getId(),
                g.getFirstName(),
                g.getLastName(),
                g.getPhone(),
                g.getEmail()
            });
        }
    }
}