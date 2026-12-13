package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.db.DatabaseInit;
import bg.hotel.hotelmanagementsystem.model.Room;
import bg.hotel.hotelmanagementsystem.repository.RoomRepository;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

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

    public RoomsFrame() {
        setTitle("Стаи");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new JScrollPane(table), BorderLayout.CENTER);

        loadAll();
    }

    private void loadAll() {
        try {
            fillTable(repository.findAll());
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
        SwingUtilities.invokeLater(() -> new RoomsFrame().setVisible(true));
    }
}