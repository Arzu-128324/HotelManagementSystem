package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.model.Reservation;
import bg.hotel.hotelmanagementsystem.repository.ReservationRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;


public class ReservationPanel extends JPanel {

    private static final Color NAVY = new Color(31, 58, 95);
    private static final Color GOLD = new Color(201, 162, 39);
    private static final Color BACKGROUND = new Color(245, 242, 235);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu", Locale.forLanguageTag("bg"))
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter DATABASE_FORMAT =
            DateTimeFormatter.ISO_LOCAL_DATE;

    private JTable table;
    private DefaultTableModel tableModel;

    private final ReservationRepository repository =
            new ReservationRepository();

    public ReservationPanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND);

        JLabel title = new JLabel("Управление на резервации");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setOpaque(true);
        title.setBackground(NAVY);
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{
                    "ID",
                    "ID на стая",
                    "ID на гост",
                    "Настаняване",
                    "Напускане"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(new Color(210, 210, 210));
        table.setSelectionBackground(new Color(225, 210, 160));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(100, 30));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );
        buttons.setBackground(BACKGROUND);

        JButton addButton = new JButton("Добави");
        JButton editButton = new JButton("Редактирай");
        JButton deleteButton = new JButton("Изтрий");

        styleButton(addButton);
        styleButton(editButton);
        styleButton(deleteButton);

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addReservation());
        editButton.addActionListener(e -> editReservation());
        deleteButton.addActionListener(e -> deleteReservation());

        loadReservations();
    }

    private void styleButton(JButton button) {
        button.setBackground(NAVY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setOpaque(true);
    }

    private void loadReservations() {

        try {
            tableModel.setRowCount(0);

            for (Reservation reservation : repository.getAllReservations()) {

                LocalDate checkIn = LocalDate.parse(
                        reservation.getCheckIn(), DATABASE_FORMAT
                );

                LocalDate checkOut = LocalDate.parse(
                        reservation.getCheckOut(), DATABASE_FORMAT
                );

                tableModel.addRow(new Object[]{
                    reservation.getId(),
                    reservation.getRoomId(),
                    reservation.getGuestId(),
                    checkIn.format(DATE_FORMAT),
                    checkOut.format(DATE_FORMAT)
                });
            }

        } catch (SQLException | DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Грешка при зареждане на резервациите: "
                    + e.getMessage(),
                    "Грешка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addReservation() {

        Reservation reservation = showReservationDialog(null);

        if (reservation == null) {
            return;
        }

        try {
            repository.addReservation(reservation);
            loadReservations();

            JOptionPane.showMessageDialog(
                    this,
                    "Резервацията е добавена успешно!"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void editReservation() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Моля, избери резервация от таблицата!"
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        Reservation reservation = new Reservation();

        reservation.setId((int) tableModel.getValueAt(modelRow, 0));
        reservation.setRoomId((int) tableModel.getValueAt(modelRow, 1));
        reservation.setGuestId((int) tableModel.getValueAt(modelRow, 2));

        reservation.setCheckIn(
                LocalDate.parse(
                        tableModel.getValueAt(modelRow, 3).toString(),
                        DATE_FORMAT
                ).format(DATABASE_FORMAT)
        );

        reservation.setCheckOut(
                LocalDate.parse(
                        tableModel.getValueAt(modelRow, 4).toString(),
                        DATE_FORMAT
                ).format(DATABASE_FORMAT)
        );

        Reservation updatedReservation =
                showReservationDialog(reservation);

        if (updatedReservation == null) {
            return;
        }

        try {
            repository.updateReservation(updatedReservation);
            loadReservations();

            JOptionPane.showMessageDialog(
                    this,
                    "Резервацията е редактирана успешно!"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void deleteReservation() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Моля, избери резервация от таблицата!"
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Сигурен ли си, че искаш да изтриеш резервация №" + id + "?",
                "Потвърждение",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            repository.deleteReservation(id);
            loadReservations();

            JOptionPane.showMessageDialog(
                    this,
                    "Резервацията е изтрита успешно!"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private Reservation showReservationDialog(Reservation existing) {

        JTextField roomField = new JTextField();
        JTextField guestField = new JTextField();
        JTextField checkInField = new JTextField();
        JTextField checkOutField = new JTextField();

        if (existing != null) {
            roomField.setText(String.valueOf(existing.getRoomId()));
            guestField.setText(String.valueOf(existing.getGuestId()));

            checkInField.setText(
                    LocalDate.parse(
                            existing.getCheckIn(), DATABASE_FORMAT
                    ).format(DATE_FORMAT)
            );

            checkOutField.setText(
                    LocalDate.parse(
                            existing.getCheckOut(), DATABASE_FORMAT
                    ).format(DATE_FORMAT)
            );
        }

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));

        panel.add(new JLabel("ID на стая:"));
        panel.add(roomField);

        panel.add(new JLabel("ID на гост:"));
        panel.add(guestField);

        panel.add(new JLabel("Настаняване (ДД-ММ-ГГГГ):"));
        panel.add(checkInField);

        panel.add(new JLabel("Напускане (ДД-ММ-ГГГГ):"));
        panel.add(checkOutField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                existing == null ? "Добавяне на резервация"
                                 : "Редактиране на резервация",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        try {
            int roomId = Integer.parseInt(roomField.getText().trim());
            int guestId = Integer.parseInt(guestField.getText().trim());

            if (roomId <= 0 || guestId <= 0) {
                throw new NumberFormatException();
            }

            LocalDate startDate = LocalDate.parse(
                    checkInField.getText().trim(), DATE_FORMAT
            );

            LocalDate endDate = LocalDate.parse(
                    checkOutField.getText().trim(), DATE_FORMAT
            );

            if (!endDate.isAfter(startDate)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Датата на напускане трябва да е след датата на настаняване!"
                );
                return null;
            }

            Reservation reservation = new Reservation();

            if (existing != null) {
                reservation.setId(existing.getId());
            }

            reservation.setRoomId(roomId);
            reservation.setGuestId(guestId);

            reservation.setCheckIn(startDate.format(DATABASE_FORMAT));
            reservation.setCheckOut(endDate.format(DATABASE_FORMAT));

            return reservation;

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "ID на стая и ID на гост трябва да са положителни числа!"
            );

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Невалидна дата! Използвай формат ДД-ММ-ГГГГ, например 20-12-2026."
            );
        }

        return null;
    }

    private void showError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Грешка при работа с базата данни:\n" + e.getMessage(),
                "Грешка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
